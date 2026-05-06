package com.example.filmcity.mapper;

import com.example.filmcity.entity.Coupon;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update; // 新增注解


import java.util.List;

public interface CouponMapper {

    int insert(Coupon coupon);

    void updateById(Coupon coupon);

    void deleteById(Integer id);

    @Select("select * from `coupon` where id = #{id}")
    Coupon selectById(Integer id);

    List<Coupon> selectAll(Coupon coupon);



}