package com.example.filmcity.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.concurrent.TimeUnit;
import com.example.filmcity.entity.Film;
import java.util.List;
@RestController
public class TestController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/testRedis")
    public String testRedis() {
        try {
            // 存数据
            redisTemplate.opsForValue().set("name", "张三",10, TimeUnit.SECONDS);
            // 取数据
            String name = (String) redisTemplate.opsForValue().get("name");
            return "Redis连接成功！获取到的值：" + name;
        } catch (Exception e) {
            return "Redis连接失败：" + e.getMessage();
        }
    }
    // 新增：查看电影缓存数据
    @GetMapping("/viewFilmCache")
    public String viewFilmCache() {
        try {
            List<Film> films = (List<Film>) redisTemplate.opsForValue().get("film:all");
            if (films == null || films.isEmpty()) {
                return "缓存中没有电影数据";
            }
            StringBuilder result = new StringBuilder();
            result.append("缓存中有数据，总共：").append(films.size()).append("部电影\n");
            result.append("=" .repeat(50)).append("\n\n");
            for (int i = 0; i < films.size(); i++) {
                Film film = films.get(i);
                result.append("【第").append(i + 1).append("部】\n");
                result.append("ID: ").append(film.getId()).append("\n");
                result.append("标题: ").append(film.getTitle()).append("\n");
                result.append("状态: ").append(film.getStatus()).append("\n");
                result.append("票房: ").append(film.getTotal()).append("\n");
                result.append("评分: ").append(film.getScore()).append("\n");
                result.append("地区: ").append(film.getAreaName()).append("\n");
                result.append("类型: ").append(film.getTypeIds()).append("\n");
                result.append("-".repeat(50)).append("\n\n");
            }
            return result.toString();
        } catch (Exception e) {
            return "查看缓存失败：" + e.getMessage();
        }
    }
}