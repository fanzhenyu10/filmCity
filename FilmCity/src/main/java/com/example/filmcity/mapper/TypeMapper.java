package com.example.filmcity.mapper;

import com.example.filmcity.entity.Type;
import com.example.filmcity.entity.User;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface TypeMapper {

    int insert(Type type);

    void updateById(Type type);

    void deleteById(Integer id);

    @Select("select * from `type` where id = #{id}")
    Type selectById(Integer id);

    @Select("select * from `type` where title = #{title}")
    Type selectByTitle(String title);

    List<Type> selectAll(Type type);

}
