package com.example.filmcity.controller;

import com.example.filmcity.common.Result;
import com.example.filmcity.service.LikeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/like")
public class LikeController {

    @Resource
    private LikeService likeService;

    // 点赞/取消点赞
    @PostMapping("/toggle/{commentId}")
    public Result toggleLike(@PathVariable Integer commentId,
                             @RequestParam Integer userId) {
        likeService.toggleLike(commentId, userId);
        return Result.success();
    }

    // 检查点赞状态
    @GetMapping("/status/{commentId}")
    public Result checkLike(@PathVariable Integer commentId,
                            @RequestParam Integer userId) {
        boolean isLiked = likeService.isLiked(commentId, userId);
        return Result.success(isLiked);
    }
}