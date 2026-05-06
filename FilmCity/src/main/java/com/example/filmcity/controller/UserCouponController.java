package com.example.filmcity.controller;

import com.example.filmcity.common.Result;
import com.example.filmcity.entity.UserCoupon;
import com.example.filmcity.service.UserCouponService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/userCoupon")
public class UserCouponController {
    @Resource
    private UserCouponService userCouponService;

    /**
     * 兑换优惠券
     */
    @PostMapping("/exchange")
    public Result exchangeCoupon(@RequestParam Integer userId, @RequestParam Integer couponId) {
        userCouponService.add(userId, couponId);
        return Result.success();
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(UserCoupon userCoupon) {
        List<UserCoupon> list = userCouponService.selectAll(userCoupon);
        return Result.success(list);
    }
    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        userCouponService.deleteById(id);
        return Result.success();
    }
}