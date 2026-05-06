package com.example.filmcity.service;


import cn.hutool.core.date.DateUtil;
import com.example.filmcity.entity.Coupon;
import com.example.filmcity.mapper.CouponMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务层方法
 */
@Service
public class CouponService {

    @Resource
    private CouponMapper couponMapper;

    public void add(Coupon coupon) {
        couponMapper.insert(coupon);
    }

    public void updateById(Coupon coupon) {
        couponMapper.updateById(coupon);
    }

    public void deleteById(Integer id) {
        couponMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            couponMapper.deleteById(id);
        }
    }

    public Coupon selectById(Integer id) {
        return couponMapper.selectById(id);
    }

    public List<Coupon> selectAll(Coupon coupon) {
        return couponMapper.selectAll(coupon);
    }

    public PageInfo<Coupon> selectPage(Coupon coupon, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Coupon> list = couponMapper.selectAll(coupon);
        return PageInfo.of(list);
    }

}