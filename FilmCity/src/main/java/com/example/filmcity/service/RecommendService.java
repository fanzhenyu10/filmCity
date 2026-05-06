package com.example.filmcity.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.example.filmcity.entity.Film;
import com.example.filmcity.entity.Orders;
import com.example.filmcity.entity.Type;
import com.example.filmcity.mapper.FilmMapper;
import com.example.filmcity.mapper.OrdersMapper;
import com.example.filmcity.mapper.TypeMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendService {

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private FilmMapper filmMapper;

    @Resource
    private TypeMapper typeMapper;

    /**
     * 协同过滤推荐（基于用户订单）
     */
    public List<Film> getCollaborativeRecommend(Integer userId) {
        // 1. 获取用户订单（看过的电影）
        Orders queryOrder = new Orders();
        queryOrder.setUserId(userId);
        List<Orders> userOrders = ordersMapper.selectAll(queryOrder);
        // 2. 冷启动：如果用户没有订单，返回票房Top10
        if (userOrders == null || userOrders.isEmpty()) {
            return filmMapper.selectTotalTop10();
        }
        // 3. 获取用户看过的电影ID列表
        List<Integer> watchedFilmIds = userOrders.stream()
                .map(Orders::getFilmId)
                .distinct()
                .collect(Collectors.toList());
        // 4. 获取所有用户的订单
        List<Orders> allOrders = ordersMapper.selectAll(new Orders());
        // 5. 按用户分组订单
        Map<Integer, List<Integer>> userFilmMap = new HashMap<>();
        for (Orders order : allOrders) {
            if (!order.getUserId().equals(userId)) { // 排除当前用户
                userFilmMap.computeIfAbsent(order.getUserId(), k -> new ArrayList<>())
                        .add(order.getFilmId());
            }
        }
        // 6. 计算相似用户（Jaccard相似度）
        List<Map.Entry<Integer, Double>> similarUsers = new ArrayList<>();
        for (Map.Entry<Integer, List<Integer>> entry : userFilmMap.entrySet()) {
            List<Integer> otherWatched = entry.getValue();
            // 计算交集
            long intersection = watchedFilmIds.stream()
                    .filter(otherWatched::contains)
                    .count();
            // 计算并集
            Set<Integer> union = new HashSet<>(watchedFilmIds);
            union.addAll(otherWatched);
            // Jaccard相似度
            double similarity = union.size() == 0 ? 0 : (double) intersection / union.size();
            if (similarity > 0) {
                similarUsers.add(new AbstractMap.SimpleEntry<>(entry.getKey(), similarity));
            }
        }
        // 7. 按相似度排序，取前5个最相似用户
        similarUsers.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<Integer> topSimilarUsers = similarUsers.stream()
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        // 8. 如果没有相似用户，返回基于类型的推荐
        if (topSimilarUsers.isEmpty()) {
            return getRecommendByType(watchedFilmIds);
        }
        // 9. 获取相似用户看过的电影（当前用户没看过的）
        Map<Integer, Double> recommendScores = new HashMap<>();
        for (Integer similarUserId : topSimilarUsers) {
            List<Integer> similarUserFilms = userFilmMap.get(similarUserId);
            double similarity = similarUsers.stream()
                    .filter(e -> e.getKey().equals(similarUserId))
                    .findFirst()
                    .map(Map.Entry::getValue)
                    .orElse(0.0);
            for (Integer filmId : similarUserFilms) {
                if (!watchedFilmIds.contains(filmId)) {
                    recommendScores.merge(filmId, similarity, Double::sum);
                }
            }
        }
        // 10. 按推荐分数排序
        List<Integer> recommendFilmIds = recommendScores.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        // 11. 如果推荐不足10个，补充票房Top10中未看过的电影
        if (recommendFilmIds.size() < 10) {
            List<Film> topFilms = filmMapper.selectTotalTop10();
            for (Film film : topFilms) {
                if (!watchedFilmIds.contains(film.getId()) && !recommendFilmIds.contains(film.getId())) {
                    recommendFilmIds.add(film.getId());
                    if (recommendFilmIds.size() >= 10) break;
                }
            }
        }
        // 12. 获取推荐电影的详细信息（复用你现有的解析逻辑）
        List<Film> recommendFilms = new ArrayList<>();
        for (Integer filmId : recommendFilmIds) {
            Film film = filmMapper.selectById(filmId);
            if (film != null) {
                // 解析类型
                if (film.getTypeIds() != null) {
                    List<Integer> ids = JSONUtil.toList(film.getTypeIds().replaceAll("&", ""), Integer.class);
                    film.setIds(ids);
                    List<String> tmpList = new ArrayList<>();
                    for (Integer typeId : ids) {
                        Type type = typeMapper.selectById(typeId);
                        if (ObjectUtil.isNotEmpty(type)) {
                            tmpList.add(type.getTitle());
                        }
                    }
                    film.setTypes(tmpList);
                }
                recommendFilms.add(film);
            }
        }

        return recommendFilms;
    }

    /**
     * 基于用户已看电影的类型进行推荐（统计所有类型）
     */
    private List<Film> getRecommendByType(List<Integer> watchedFilmIds) {
        try {
            // 统计用户所有购买电影的类型
            Map<Integer, Integer> typeCountMap = new HashMap<>();

            for (Integer filmId : watchedFilmIds) {
                Film film = filmMapper.selectById(filmId);
                if (film != null && film.getTypeIds() != null) {
                    // 解析类型ID
                    List<Integer> typeIds = JSONUtil.toList(film.getTypeIds().replaceAll("&", ""), Integer.class);
                    for (Integer typeId : typeIds) {
                        typeCountMap.put(typeId, typeCountMap.getOrDefault(typeId, 0) + 1);
                    }
                }
            }

            System.out.println("用户所有电影类型统计: " + typeCountMap);

            if (typeCountMap.isEmpty()) {
                return filmMapper.selectTotalTop10();
            }

            // 按出现次数排序，取前3个最喜欢的类型
            List<Map.Entry<Integer, Integer>> sortedTypes = new ArrayList<>(typeCountMap.entrySet());
            sortedTypes.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            List<Integer> favoriteTypeIds = sortedTypes.stream()
                    .limit(3)  // 取前3个最喜欢的类型
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            System.out.println("用户最喜欢的类型ID: " + favoriteTypeIds);

            // 用于存放推荐结果
            List<Film> allRecommendFilms = new ArrayList<>();
            Set<Integer> addedFilmIds = new HashSet<>();  // 防止重复添加

            // 为每个喜欢的类型推荐电影
            for (Integer typeId : favoriteTypeIds) {
                // 使用现有的 selectAll 方法查询同类型电影
                Film queryFilm = new Film();
                queryFilm.setTypeId("&" + typeId + "&");
                queryFilm.setStatus("已上映");

                List<Film> sameTypeFilms = filmMapper.selectAll(queryFilm);
                System.out.println("类型ID " + typeId + " 查询到电影数量: " + sameTypeFilms.size());

                // 过滤掉已看过的和已经添加的
                for (Film film : sameTypeFilms) {
                    if (!watchedFilmIds.contains(film.getId()) && !addedFilmIds.contains(film.getId())) {
                        // 解析类型信息
                        if (film.getTypeIds() != null) {
                            List<Integer> ids = JSONUtil.toList(film.getTypeIds().replaceAll("&", ""), Integer.class);
                            film.setIds(ids);
                            List<String> tmpList = new ArrayList<>();
                            for (Integer tid : ids) {
                                Type type = typeMapper.selectById(tid);
                                if (ObjectUtil.isNotEmpty(type)) {
                                    tmpList.add(type.getTitle());
                                }
                            }
                            film.setTypes(tmpList);
                        }
                        allRecommendFilms.add(film);
                        addedFilmIds.add(film.getId());
                        if (allRecommendFilms.size() >= 10) break;
                    }
                }

                if (allRecommendFilms.size() >= 10) break;
            }

            System.out.println("基于类型推荐电影数量: " + allRecommendFilms.size());

            // 如果推荐不足10个，补充票房Top10
            if (allRecommendFilms.size() < 10) {
                List<Film> topFilms = filmMapper.selectTotalTop10();
                for (Film film : topFilms) {
                    if (!watchedFilmIds.contains(film.getId()) && !addedFilmIds.contains(film.getId())) {
                        // 解析类型信息
                        if (film.getTypeIds() != null) {
                            List<Integer> ids = JSONUtil.toList(film.getTypeIds().replaceAll("&", ""), Integer.class);
                            film.setIds(ids);
                            List<String> tmpList = new ArrayList<>();
                            for (Integer tid : ids) {
                                Type type = typeMapper.selectById(tid);
                                if (ObjectUtil.isNotEmpty(type)) {
                                    tmpList.add(type.getTitle());
                                }
                            }
                            film.setTypes(tmpList);
                        }
                        allRecommendFilms.add(film);
                        if (allRecommendFilms.size() >= 10) break;
                    }
                }
            }

            return allRecommendFilms;

        } catch (Exception e) {
            System.err.println("基于类型的推荐失败: " + e.getMessage());
            e.printStackTrace();
            return filmMapper.selectTotalTop10();
        }
    }
}