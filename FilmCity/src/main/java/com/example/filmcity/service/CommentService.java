package com.example.filmcity.service;
import cn.hutool.core.date.DateUtil;
import com.example.filmcity.common.enums.ResultCodeEnum;
import com.example.filmcity.entity.Account;
import com.example.filmcity.exception.CustomException;
import com.example.filmcity.mapper.CommentMapper;
import com.example.filmcity.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.example.filmcity.entity.Comment;
import com.example.filmcity.entity.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.github.houbb.sensitive.word.core.SensitiveWordHelper;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Service
//评论业务层方法
public class CommentService {

    @Resource
    private CommentMapper commentMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String COMMENT_CACHE_KEY = "film:comments:";

    public void add(Comment comment) {
        comment.setCreateTime(DateUtil.now());
        String content = comment.getContent();
        // 白名单列表
        List<String> whiteList = Arrays.asList(
                "电影", "电视", "电视剧", "电视机",
                "影院", "影视", "影片", "电影院",
                "电报", "电话", "电脑", "电子",
                "电动", "电器", "电灯", "电池"
        );
        // 从内容中移除白名单词语，然后再检测
        String checkContent = content;
        for (String whiteWord : whiteList) {
            checkContent = checkContent.replace(whiteWord, "");
        }

        System.out.println("原始内容: " + content);
        System.out.println("移除白名单后: " + checkContent);

        // 如果移除白名单后内容为空，说明只有白名单词语
        if (checkContent.trim().isEmpty()) {
            commentMapper.insert(comment);
            return;
        }
        // 检测移除白名单后的内容
        List<String> sensitiveWords = SensitiveWordHelper.findAll(checkContent);
        if (!sensitiveWords.isEmpty()) {
            String wordsStr = String.join("、", sensitiveWords);
            throw new CustomException("5008", "评论包含敏感词: " + wordsStr);
        }
        commentMapper.insert(comment);
        // 清除该电影的评论缓存
        String cacheKey = COMMENT_CACHE_KEY + comment.getFilmId();
        redisTemplate.delete(cacheKey);
    }

//    public List<Comment> list(Integer filmId) {
//        return commentmapper.selectByFilmId(filmId);
//    }
//     public Comment selectByFilmId(Integer filmId) {
//      return commentMapper.selectByFilmId(filmId);
//}
// 查询电影的所有评论
//public List<Map<String, Object>> getCommentsByFilmId(Integer filmId) {
//    return commentMapper.selectCommentsWithUser(filmId);
//}
//查询电影的所有评论
//    public List<Comment> getCommentsByFilmId(Integer filmId) {  // 改这里
//        return commentMapper.selectCommentsWithUser(filmId);
//}

// 查询电影的所有评论（带缓存）
public List<Comment> getCommentsByFilmId(Integer filmId) {
    String cacheKey = COMMENT_CACHE_KEY + filmId;
    // 从Redis获取缓存
    List<Comment> comments = (List<Comment>) redisTemplate.opsForValue().get(cacheKey);
    if (comments == null) {
        // 缓存不存在，查数据库
        System.out.println("缓存不存在，查询数据库，filmId：" + filmId);
        comments = commentMapper.selectCommentsWithUser(filmId);
        // 存入Redis，10分钟过期
        if (comments != null && !comments.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, comments, 10, TimeUnit.MINUTES);
            System.out.println("缓存评论数据到Redis，数量：" + comments.size());
        } else {
            // 空结果也缓存2分钟，防止缓存穿透
            redisTemplate.opsForValue().set(cacheKey, new ArrayList<>(), 2, TimeUnit.MINUTES);
            System.out.println("缓存空结果，filmId：" + filmId);
        }
    } else {
        System.out.println("从Redis获取缓存数据，数量：" + comments.size());
    }
    return comments;
}

    // 新增：获取热评（按点赞数排序，取前三）
    public List<Comment> getHotCommentsByFilmId(Integer filmId) {
        return commentMapper.selectHotComments(filmId);
    }


    public void deleteById(Integer id,Integer filmId) {
        commentMapper.deleteById(id);
        // 删除完后，清除该电影的评论缓存
        String cacheKey = COMMENT_CACHE_KEY + filmId;
        redisTemplate.delete(cacheKey);
    }
}
