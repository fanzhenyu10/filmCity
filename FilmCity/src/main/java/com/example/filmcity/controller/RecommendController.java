package com.example.filmcity.controller;

import com.example.filmcity.common.Result;
import com.example.filmcity.entity.Film;
import com.example.filmcity.service.RecommendService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 电影推荐接口
 */
@RestController
@RequestMapping("/recommend")
public class RecommendController {

    @Resource
    private RecommendService recommendService;

    /**
     * 基于协同过滤的用户个性化推荐Top10
     * @param userId 用户ID
     * @return 推荐电影列表
     */
    @GetMapping("/collaborative")
    public Result getCollaborativeRecommend(@RequestParam Integer userId) {
        List<Film> list = recommendService.getCollaborativeRecommend(userId);
        return Result.success(list);
    }
}