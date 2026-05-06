package com.example.filmcity.mapper;

import com.example.filmcity.entity.Area;
import com.example.filmcity.entity.Type;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AreaMapper {

    int insert(Area area);

    void updateById(Area area);

    void deleteById(Integer id);

    @Select("select * from `area` where id = #{id}")
    Area selectById(Integer id);

    @Select("select * from `area` where title = #{title}")
    Area selectByTitle(String title);

    List<Area> selectAll(Area area);

}
