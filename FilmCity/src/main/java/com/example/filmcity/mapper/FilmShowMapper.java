package com.example.filmcity.mapper;

import com.example.filmcity.entity.FilmShow;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

public interface FilmShowMapper {

    int insert(FilmShow filmShow);

    void updateById(FilmShow filmShow);

    void deleteById(Integer id);

    @Select("select * from `film_show` where id = #{id}")
    FilmShow selectById(Integer id);

    List<FilmShow> selectAll(FilmShow filmShow);

    @Update("UPDATE film_show SET status = '停止上映' WHERE time < NOW() AND status != '停止上映'")
    void updateExpiredStatus();
}
