package com.example.filmcity.mapper;
import org.apache.ibatis.annotations.*;
import com.example.filmcity.entity.Comment;
import java.util.List;
import java.util.Map;


public interface CommentMapper {
//    @Select("SELECT c.*, u.name as user_name, u.avatar as user_avatar " +
//            "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
//            "WHERE c.film_id = #{filmId} ORDER BY c.create_time DESC")
//    List<Comment> selectByFilmId(Integer filmId);
   @Select("select * from `comment` where id = #{id}")
   Comment selectById(Integer id);

    void deleteById(Integer id);

    // 添加评论
    @Insert("INSERT INTO comment(film_id, user_id, content,create_time) VALUES(#{filmId}, #{userId}, #{content},#{createTime})")
    void insert(Comment comment);

//@Select("select * from `user` where username = #{username}")
//    Comment selectByUsername(String username);
//   @Select("select * from `comment` where filmId = #{filmId}")
//    Comment selectByFilmId(Integer filmId);
// 查询电影的所有评论（包含用户信息） - 返回 Map 最简单
//@Select("""
//        SELECT
//            c.id,
//            c.content,
//            c.create_time as createTime,
//            u.name as userName,
//            u.avatar as userAvatar
//        FROM comment c
//        LEFT JOIN user u ON c.user_id = u.id
//        WHERE c.film_id = #{filmId}
//        ORDER BY c.create_time DESC
//    """)
//List<Map<String, Object>> selectCommentsWithUser(Integer filmId);


//    查询电影的所有评论
@Select("""
    SELECT 
        c.*,
        u.name as userName,
        u.avatar as userAvatar
    FROM comment c
    LEFT JOIN user u ON c.user_id = u.id
    WHERE c.film_id = #{filmId}
    ORDER BY c.create_time DESC
""")
List<Comment> selectCommentsWithUser(Integer filmId);

    // 新增：查询热评（点赞前三）
    @Select("SELECT c.*, u.name as userName, u.avatar as userAvatar " +
            "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.film_id = #{filmId} " +
            "ORDER BY c.likes DESC " +
            "LIMIT 3")
    List<Comment> selectHotComments(Integer filmId);


}

