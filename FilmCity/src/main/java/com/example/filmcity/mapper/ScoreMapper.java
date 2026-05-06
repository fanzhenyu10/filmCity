package com.example.filmcity.mapper;

import com.example.filmcity.entity.Score;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ScoreMapper {

    int insert(Score score);

    void deleteById(Integer id);

    @Select("select * from `score` where id = #{id}")
    Score selectById(Integer id);

    List<Score> selectAll(Score score);

    @Select("select * from score where film_id = #{filmId}")
    List<Score> selectByFilmId(Integer filmId);
}
