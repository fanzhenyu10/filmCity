package com.example.filmcity.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.filmcity.common.Constants;
import com.example.filmcity.common.enums.ResultCodeEnum;
import com.example.filmcity.common.enums.RoleEnum;
import com.example.filmcity.entity.Account;
import com.example.filmcity.entity.User;
import com.example.filmcity.exception.CustomException;
import com.example.filmcity.mapper.UserMapper;
import com.example.filmcity.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 用户信息业务层方法
 */
@Service
public class UserService {

    @Resource
    private UserMapper userMapper;


    public void add(User user) {
        User dbUser = userMapper.selectByUsername(user.getUsername());
        if (ObjectUtil.isNotNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        if (ObjectUtil.isEmpty(user.getPassword())) {
            user.setPassword(Constants.USER_DEFAULT_PASSWORD);
        }
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(user.getUsername());
        }
        user.setRole(RoleEnum.USER.name());
        userMapper.insert(user);
    }

    public void updateById(User user) {
        userMapper.updateById(user);
    }

    public void deleteById(Integer id) {
        userMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            userMapper.deleteById(id);
        }
    }

//    public User selectById(Integer id) {
//        return userMapper.selectById(id);
//    }
    public User selectById(Integer id) {
    User dbUser = userMapper.selectById(id);
    // 生成token
    String token = TokenUtils.createToken(dbUser.getId() + "-" + dbUser.getRole(), dbUser.getPassword());
    dbUser.setToken(token);
    return dbUser;
}

    public List<User> selectAll(User user) {
        return userMapper.selectAll(user);
    }

    public PageInfo<User> selectPage(User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectAll(user);
        return PageInfo.of(list);
    }

    /**
     * 登录
     */
    public User login(Account account) {
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!dbUser.getPassword().equals(account.getPassword())) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String token = TokenUtils.createToken(dbUser.getId() + "-" + dbUser.getRole(), dbUser.getPassword());
        dbUser.setToken(token);
        return dbUser;
    }

    /**
     * 修改密码
     */
    public void updatePassword(Account account) {
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!account.getPassword().equals(dbUser.getPassword())) {
            throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
        }
        dbUser.setPassword(account.getNewPassword());
        userMapper.updateById(dbUser);
    }

    public void register(Account account) {
        User user = new User();
        BeanUtils.copyProperties(account, user);
        add(user);
    }

//    public User recharge(User user) {
//        Double rechargeNum = user.getAccount();
//        User dbUser = userMapper.selectById(user.getId());
//        dbUser.setAccount(dbUser.getAccount() + rechargeNum);
//        userMapper.updateById(dbUser);
//        // 生成token
//        String token = TokenUtils.createToken(dbUser.getId() + "-" + dbUser.getRole(), dbUser.getPassword());
//        dbUser.setToken(token);
//        return dbUser;
//    }

    public User recharge(Integer userId, Double rechargeAmount) {
        System.out.println("开始充值 - 用户ID: " + userId + ", 充值金额: " + rechargeAmount);
        // 2. 查询用户
        User dbUser = userMapper.selectById(userId);
        // 3. 记录原余额
        Double oldBalance = dbUser.getAccount();
        System.out.println("用户原余额: " + oldBalance);
        // 4. 计算新余额
        Double newBalance = oldBalance + rechargeAmount;
        dbUser.setAccount(newBalance);
        // 5. 更新数据库
        userMapper.updateById(dbUser);
        System.out.println("充值成功 - 新余额: " + newBalance);
        // 6. 生成token
        String token = TokenUtils.createToken(
                dbUser.getId() + "-" + dbUser.getRole(),
                dbUser.getPassword()
        );
        dbUser.setToken(token);
        return dbUser;
    }



}
