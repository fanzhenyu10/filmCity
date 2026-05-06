package com.example.filmcity.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface CommentLikeMapper {

    // 检查用户是否已点赞
    @Select("SELECT COUNT(*) FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    int exists(@Param("commentId") Integer commentId, @Param("userId") Integer userId);

    // 添加点赞记录
    @Insert("INSERT INTO comment_like(comment_id, user_id) VALUES(#{commentId}, #{userId})")
    void insert(@Param("commentId") Integer commentId, @Param("userId") Integer userId);

    // 删除点赞记录
    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    void delete(@Param("commentId") Integer commentId, @Param("userId") Integer userId);

    // 点赞+1
    @Update("UPDATE comment SET likes = likes + 1 WHERE id = #{id}")
    void addLike(Integer id);

    // 点赞-1
    @Update("UPDATE comment SET likes = likes - 1 WHERE id = #{id}")
    void cancelLike(Integer id);
}