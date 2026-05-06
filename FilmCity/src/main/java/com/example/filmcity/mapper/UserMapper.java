package com.example.filmcity.mapper;

import com.example.filmcity.entity.User;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update; // 新增注解


import java.util.List;

public interface UserMapper {

    int insert(User user);

    void updateById(User user);

    void deleteById(Integer id);

    @Select("select * from `user` where id = #{id}")
    User selectById(Integer id);

    @Select("select * from `user` where username = #{username}")
    User selectByUsername(String username);

    List<User> selectAll(User user);



}
