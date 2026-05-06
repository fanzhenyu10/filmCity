package com.example.filmcity.controller;

import com.example.filmcity.common.Result;
import com.example.filmcity.entity.Comment;
import com.example.filmcity.entity.Film;
import com.example.filmcity.entity.User;
import com.example.filmcity.service.CommentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.filmcity.common.Result;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Resource
    private CommentService commentService;

    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        commentService.add(comment);
        return Result.success();
    }

//    @GetMapping("/selectByFilmId/{filmId}")
//    public Result selectByFilmId(@PathVariable Integer filmId) {
//        Comment comment = commentservice.selectByFilmId(filmId);
//        return Result.success(comment);
//    }
//@GetMapping("/list")
//public Map<String, Object> list(@RequestParam Integer filmId) {
//    List<Comment> comments = commentservice.list(filmId);
//    Map<String, Object> result = new HashMap<>();
//    result.put("code", 200);
//    result.put("data", comments);
//    return result;
//}
//@GetMapping("/list")
//public Result selectById(@PathVariable Integer FilmId) {
//    Comment comment = commentService.selectByFilmId(FilmId);
//    return Result.success(comment);
//}
// 查询电影的所有评论
//@GetMapping("/film/{filmId}")
//public Result getCommentsByFilmId(@PathVariable Integer filmId) {
//    List<Map<String, Object>> comments = commentService.getCommentsByFilmId(filmId);
//    return Result.success(comments);
//}

//    单个电影查询接口
@GetMapping("/selectByFilmId/{filmId}")
public Result getCommentsByFilmId(@PathVariable Integer filmId) {
    // 类型从 Map 改为 CommentVO
    List<Comment> comments = commentService.getCommentsByFilmId(filmId);  // 改这里
    return Result.success(comments);
  }


  //新增：获取热评
    @GetMapping("/selectHotByFilmId/{filmId}")
    public Result getHotComments(@PathVariable Integer filmId) {
        List<Comment> hotComments = commentService.getHotCommentsByFilmId(filmId);
        return Result.success(hotComments);
    }

//用户自己的评论删除
    @DeleteMapping("/delete/{id}/{filmId}")
    public Result delete(@PathVariable Integer id,@PathVariable Integer filmId) {
        commentService.deleteById(id,filmId);
        return Result.success();
    }
}
