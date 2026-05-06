package com.example.filmcity.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.example.filmcity.common.Result;
import com.example.filmcity.common.enums.RoleEnum;
import com.example.filmcity.entity.Account;
import com.example.filmcity.service.AdminService;
import com.example.filmcity.service.CinemaService;
import com.example.filmcity.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
public class WebController {

    @Resource
    private AdminService adminService;
    @Resource
    private CinemaService cinemaService;
    @Resource
    private UserService userService;

    /**
     * 默认请求接口
     */
    @GetMapping("/")
    public Result hello () {
        return Result.success();
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        Account loginAccount = null;
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            loginAccount = adminService.login(account);
        }
        if (RoleEnum.CINEMA.name().equals(account.getRole())) {
            loginAccount = cinemaService.login(account);
        }
        if (RoleEnum.USER.name().equals(account.getRole())) {
            loginAccount = userService.login(account);
        }
        return Result.success(loginAccount);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Account account) {
        if (RoleEnum.CINEMA.name().equals(account.getRole())) {
            cinemaService.register(account);
        }
        if (RoleEnum.USER.name().equals(account.getRole())) {
            userService.register(account);
        }
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            adminService.updatePassword(account);
        }
        if (RoleEnum.CINEMA.name().equals(account.getRole())) {
            cinemaService.updatePassword(account);
        }
        if (RoleEnum.USER.name().equals(account.getRole())) {
            userService.updatePassword(account);
        }
        return Result.success();
    }

    /**
     * 获取最近20年
     */
    @GetMapping("/getYear")
    public Result getYear() {
        Date today = new Date();
        DateTime start = DateUtil.offsetMonth(today, -12 * 19);
        List<Integer> yearList = DateUtil.rangeToList(start, today, DateField.YEAR).stream().map(DateUtil::year).toList();
        return Result.success(yearList.reversed());
    }

}
