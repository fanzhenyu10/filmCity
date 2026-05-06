package com.example.filmcity.controller;

import com.example.filmcity.common.Result;
import com.example.filmcity.entity.Coupon;
import com.example.filmcity.service.CouponService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠卷前端请求接口
 */
@RestController
@RequestMapping("/coupon")
public class CouponController {

    @Resource
    private CouponService couponService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Coupon coupon) {
        couponService.add(coupon);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Coupon coupon) {
        couponService.updateById(coupon);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        couponService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        couponService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Coupon coupon = couponService.selectById(id);
        return Result.success(coupon);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Coupon coupon) {
        List<Coupon> list = couponService.selectAll(coupon);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Coupon coupon,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Coupon> pageInfo = couponService.selectPage(coupon, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}
