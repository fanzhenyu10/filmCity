package com.example.filmcity;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
//确保你的 Mapper 接口在这个包下 @MapperScan("com.example.mapper")
@MapperScan("com.example.filmcity.mapper")
public class FilmCityApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmCityApplication.class, args);
    }

}
