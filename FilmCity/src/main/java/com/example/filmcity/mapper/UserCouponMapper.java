package com.example.filmcity.mapper;

import com.example.filmcity.entity.UserCoupon;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UserCouponMapper {

    int insert(UserCoupon userCoupon);

    void updateById(UserCoupon userCoupon);

    void deleteById(Integer id);

    @Select("select * from `user_coupon` where id = #{id}")
    UserCoupon selectById(Integer id);

    List<UserCoupon> selectAll(UserCoupon userCoupon);

}