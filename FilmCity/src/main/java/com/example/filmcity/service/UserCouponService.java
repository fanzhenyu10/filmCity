package com.example.filmcity.service;

import cn.hutool.core.date.DateUtil;
import com.example.filmcity.exception.CustomException;
import com.example.filmcity.entity.UserCoupon;
import com.example.filmcity.entity.User;
import com.example.filmcity.entity.Coupon;
import com.example.filmcity.mapper.UserCouponMapper;
import com.example.filmcity.mapper.CouponMapper;
import com.example.filmcity.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户优惠卷业务层方法
 */
@Service
public class UserCouponService {

    @Resource
    private UserCouponMapper userCouponMapper;

    @Resource
    private CouponMapper couponMapper;

    @Resource
    private UserMapper userMapper;

    @Transactional
    public void add(Integer userId, Integer couponId) {
       // 1. 获取当前用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("500", "用户不存在");
        }

        // 2. 查询优惠券信息
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new CustomException("500", "优惠券不存在");
        }

        // 3. 检查用户积分是否足够
        if (user.getPoint() < coupon.getPoints()) {
            throw new CustomException("500", "积分不足");
        }
        user.setPoint(user.getPoint() - coupon.getPoints());
        userMapper.updateById(user);


        // 5. 创建用户优惠券记录
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);

        // 设置获取时间（当前时间）
        userCoupon.setGetTime(DateUtil.now());

        // 设置失效时间（当前时间 + 有效期天数）
        String expireTime = DateUtil.offsetDay(DateUtil.date(), coupon.getExpireDays())
                .toString("yyyy-MM-dd HH:mm:ss");
        userCoupon.setExpireTime(expireTime);

        userCouponMapper.insert(userCoupon);
    }

    public List<UserCoupon> selectAll(UserCoupon userCoupon) {
        return userCouponMapper.selectAll(userCoupon);
    }

    public void deleteById(Integer id) {
        userCouponMapper.deleteById(id);
    }
}
