package com.example.filmcity.service;

import com.example.filmcity.entity.Comment;
import com.example.filmcity.mapper.CommentLikeMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LikeService {

    @Resource
    private CommentLikeMapper commentLikeMapper;

    // 点赞/取消点赞
    public void toggleLike(Integer commentId, Integer userId) {
        boolean alreadyLiked = commentLikeMapper.exists(commentId, userId) > 0;

        if (alreadyLiked) {
            // 取消点赞
            commentLikeMapper.delete(commentId, userId);
            commentLikeMapper.cancelLike(commentId);
        } else {
            // 点赞
            commentLikeMapper.insert(commentId, userId);
            commentLikeMapper.addLike(commentId);
        }
    }

    // 检查用户是否点赞
    public boolean isLiked(Integer commentId, Integer userId) {
        return commentLikeMapper.exists(commentId, userId) > 0;
    }
}
