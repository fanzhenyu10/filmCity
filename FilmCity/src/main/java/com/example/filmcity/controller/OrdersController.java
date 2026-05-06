package com.example.filmcity.controller;

import com.example.filmcity.common.Result;
import com.example.filmcity.entity.Orders;
import com.example.filmcity.service.OrdersService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单信息前端请求接口
 */
@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Resource
    private OrdersService ordersService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Orders orders) {
        ordersService.add(orders);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Orders orders) {
        ordersService.updateById(orders);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        ordersService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        ordersService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Orders orders = ordersService.selectById(id);
        return Result.success(orders);
    }

    /**
     * 退票
     */
    @GetMapping("/refund/{id}")
    public Result refund(@PathVariable Integer id) {
        ordersService.refund(id);
        return Result.success();
    }
    /**
     * 支付订单
     */
    @GetMapping("/charge/{id}")
    public Result charge(@PathVariable Integer id) {
        ordersService.charge(id);
        return Result.success();
    }
    /**
     * 取消订单
     */
    @GetMapping("/cancelOrder/{id}")
    public Result cancelOrder(@PathVariable Integer id) {
        ordersService.cancelOrder(id);
        return Result.success();
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Orders orders) {
        List<Orders> list = ordersService.selectAll(orders);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Orders> pageInfo = ordersService.selectPage(orders, pageNum, pageSize);
        return Result.success(pageInfo);
    }
    //查询当日的所有电影的总票房
    @GetMapping("/todayTotal")
    public Result todayTotal() {
        Map<String, Object> resultMap = ordersService.todayTotal();
        return Result.success(resultMap);
    }
    //查询指定电影的当日票房
    @GetMapping("/selectTodayPrice/{filmId}")
    public Result selectTodayPrice(@PathVariable Integer filmId) {
        Double price = ordersService.selectTodayPrice(filmId);
        return Result.success(price);
    }

}
