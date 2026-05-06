package com.example.filmcity.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.example.filmcity.entity.Actor;
import com.example.filmcity.entity.Area;
import com.example.filmcity.entity.Film;
import com.example.filmcity.entity.Type;
import com.example.filmcity.mapper.ActorMapper;
import com.example.filmcity.mapper.AreaMapper;
import com.example.filmcity.mapper.FilmMapper;
import com.example.filmcity.mapper.TypeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.TimeUnit;
/**
 * 电影信息业务层方法
 */
@Service
public class FilmService {

    @Resource
    private FilmMapper filmMapper;
    @Resource
    private TypeMapper typeMapper;
    @Resource
    private AreaMapper areaMapper;
    @Resource
    private ActorMapper actorMapper;
    // 添加Redis
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 缓存key
    private static final String FILM_CACHE_KEY = "film:all";

    public void add(Film film) {
        List<String> typeIds = new ArrayList<>();
        List<Integer> ids = film.getIds();
        for (Integer typeId : ids) {
            typeIds.add("&" + typeId + "&");
        }
        film.setTypeIds(JSONUtil.toJsonStr(typeIds));
        filmMapper.insert(film);
        // 添加后清除缓存
        redisTemplate.delete(FILM_CACHE_KEY);
    }

    public void updateById(Film film) {
        List<String> typeIds = new ArrayList<>();
        List<Integer> ids = film.getIds();
        for (Integer typeId : ids) {
            typeIds.add("&" + typeId + "&");
        }
        film.setTypeIds(JSONUtil.toJsonStr(typeIds));
        filmMapper.updateById(film);
        // 更新后清除缓存
        redisTemplate.delete(FILM_CACHE_KEY);
    }

    public void deleteById(Integer id) {
        filmMapper.deleteById(id);
        // 删除后清除缓存
        redisTemplate.delete(FILM_CACHE_KEY);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            filmMapper.deleteById(id);
        }
        // 批量删除后清除缓存
        redisTemplate.delete(FILM_CACHE_KEY);
    }

    public Film selectById(Integer id) {
        Film film = filmMapper.selectById(id);
        List<Integer> ids = JSONUtil.toList(film.getTypeIds().replaceAll("&", ""), Integer.class);
        List<String> tmpList = new ArrayList<>();
        for (Integer typeId : ids) {
            Type type = typeMapper.selectById(typeId);
            if (ObjectUtil.isNotEmpty(type)) {
                tmpList.add(type.getTitle());
            }
        }
        Area area = areaMapper.selectById(film.getAreaId());
        if (ObjectUtil.isNotEmpty(area)) {
            film.setAreaName(area.getTitle());
        }
        film.setTypes(tmpList);
        return film;
    }

//    public List<Film> selectAll(Film film) {
//        return filmMapper.selectAll(film);
//    }

//// 修改这个方法，加入缓存
//public List<Film> selectAll(Film film) {
//    // 如果有搜索条件（标题、类型、地区、年份），直接查数据库，不使用缓存
//    if (hasSearchCondition(film)) {
//        System.out.println("有搜索条件，直接查询数据库");
//        return filmMapper.selectAll(film);
//    }
//    // 从Redis获取缓存
//    List<Film> films = (List<Film>) redisTemplate.opsForValue().get(FILM_CACHE_KEY);
//    if (films == null) {
//        // 缓存不存在，查数据库
//        films = filmMapper.selectAll(film);
//        // 存入Redis，30分钟过期
//        if (films != null && !films.isEmpty()) {
//            redisTemplate.opsForValue().set(FILM_CACHE_KEY, films, 30, TimeUnit.MINUTES);
//            System.out.println("缓存电影数据到Redis，数量：" + films.size());
//        }
//    } else {
//        System.out.println("从Redis获取缓存数据，数量：" + films.size());
//    }
//    return films;
//}
//    // 判断是否有搜索条件
//    private boolean hasSearchCondition(Film film) {
//        if (film == null) {
//            return false;
//        }
//        return (film.getTitle() != null && !film.getTitle().isEmpty())
//                || (film.getStatus() != null && !film.getStatus().isEmpty())
//                || (film.getAreaId() != null)
//                || (film.getTypeId() != null)
//                || (film.getYear() != null);
//    }

    // 修改这个方法，加入缓存过滤
    //强制转换
    @SuppressWarnings("unchecked")
    public List<Film> selectAll(Film film) {
        // 从Redis获取所有电影缓存
        List<Film> films = (List<Film>) redisTemplate.opsForValue().get(FILM_CACHE_KEY);
        if (films == null) {
            // 缓存不存在，查数据库（查全部，不带条件）
            System.out.println("缓存不存在，查询数据库");
            films = filmMapper.selectAll(new Film()); // 注意：传空对象，查所有电影
            // 存入Redis，30分钟过期
            if (films != null && !films.isEmpty()) {
                redisTemplate.opsForValue().set(FILM_CACHE_KEY, films, 30, TimeUnit.MINUTES);
                System.out.println("缓存电影数据到Redis，数量：" + films.size());
            }
        } else {
            System.out.println("从Redis获取缓存数据，数量：" + films.size());
        }
        // 如果有搜索条件，在内存中过滤
        if (hasSearchCondition(film)) {
            System.out.println("有搜索条件，在缓存中过滤");
            return filterFilmsInMemory(films, film);
        }
        return films;
    }

    // 新增：在内存中过滤电影
    private List<Film> filterFilmsInMemory(List<Film> films, Film condition) {
        if (films == null || films.isEmpty()) {
            return new ArrayList<>();
        }
        return films.stream()
                .filter(film -> {
                    // 1. 标题模糊查询
                    if (condition.getTitle() != null && !condition.getTitle().isEmpty()) {
                        if (!film.getTitle().contains(condition.getTitle())) {
                            return false;
                        }
                    }
                    // 2. 状态精确查询
                    if (condition.getStatus() != null && !condition.getStatus().isEmpty()) {
                        if (!condition.getStatus().equals(film.getStatus())) {
                            return false;
                        }
                    }
                    // 3. 地区精确查询
                    if (condition.getAreaId() != null) {
                        if (!condition.getAreaId().equals(film.getAreaId())) {
                            return false;
                        }
                    }
                    // 4. 类型模糊查询（简化版）
                    if (condition.getTypeId() != null) {
                        String typeIdsStr = film.getTypeIds();
                        if (typeIdsStr == null || typeIdsStr.isEmpty()) {
                            return false;
                        }
                        // 获取要搜索的ID（去掉&符号）
                        String searchId = condition.getTypeId().toString().replaceAll("&", "");
                        // 检查是否包含
                        if (!typeIdsStr.contains("&" + searchId + "&")) {
                            return false;
                        }
                    }
                    // 5. 年份模糊查询
                    if (condition.getYear() != null && !condition.getYear().isEmpty()) {
                        if (film.getStart() == null || !film.getStart().contains(condition.getYear())) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    // 判断是否有搜索条件（保持不变）
    private boolean hasSearchCondition(Film film) {
        if (film == null) {
            return false;
        }
        return (film.getTitle() != null && !film.getTitle().isEmpty())
                || (film.getStatus() != null && !film.getStatus().isEmpty())
                || (film.getAreaId() != null)
                || (film.getTypeId() != null)
                || (film.getYear() != null);
    }


    public PageInfo<Film> selectPage(Film film, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        if (ObjectUtil.isNotEmpty(film.getTypeId())) {
            film.setTypeId("&" + film.getTypeId() + "&");
        }
//        List<Film> list = filmMapper.selectAll(film);
        // 调用有缓存的 selectAll 方法
        List<Film> list = this.selectAll(film);  // 注意是 this.selectAll()
        for (Film dbFilm : list) {
            List<Integer> ids = JSONUtil.toList(dbFilm.getTypeIds().replaceAll("&", ""), Integer.class);
            dbFilm.setIds(ids);
            List<String> tmpList = new ArrayList<>();
            for (Integer typeId : ids) {
                Type type = typeMapper.selectById(typeId);
                if (ObjectUtil.isNotEmpty(type)) {
                    tmpList.add(type.getTitle());
                }
            }
            dbFilm.setTypes(tmpList);
        }
        return PageInfo.of(list);
    }

    public List<Film> selectTotalTop10() {
        List<Film> films = filmMapper.selectTotalTop10();
        for (Film film : films) {
            initActors(film);
        }
        return films;
    }
    public List<Film> selectScoreTop10() {
        List<Film> films = filmMapper.selectScoreTop10();
        for (Film film : films) {
            initActors(film);
        }
        return films;
    }

    private void initActors(Film film) {
        Actor actor = new Actor();
        actor.setFilmId(film.getId());
        List<Actor> actors = actorMapper.selectAll(actor);
        List<String> actorsNameList = actors.stream().map(Actor::getName).collect(Collectors.toList());
        film.setActors(actorsNameList);
    }

    public Integer selectPriceRanking(Integer filmId) {
        List<Film> films = filmMapper.selectAll(new Film());
        // 2. 按票房从高到低排序
        List<Film> rankList = films.stream()
                .sorted(Comparator.comparingDouble(Film::getTotal).reversed())
                .collect(Collectors.toList());
        // 3. 遍历查找目标电影的排名
        for (int i = 0; i < rankList.size(); i++) {
            if (rankList.get(i).getId().equals(filmId)) {
                return i + 1;// 返回排名（从1开始）
            }
        }
        return null;
    }
}
