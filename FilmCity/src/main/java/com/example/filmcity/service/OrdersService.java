package com.example.filmcity.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
//import com.example.filmcity.common.config.RabbitMQConfig;
import com.example.filmcity.common.enums.RoleEnum;
import com.example.filmcity.entity.*;
import com.example.filmcity.exception.CustomException;
import com.example.filmcity.mapper.FilmMapper;
import com.example.filmcity.mapper.FilmShowMapper;
import com.example.filmcity.mapper.OrdersMapper;
import com.example.filmcity.mapper.UserMapper;
import com.example.filmcity.mapper.UserCouponMapper;
import com.example.filmcity.mapper.CouponMapper;
import com.example.filmcity.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.redisson.api.RedissonClient;
import org.redisson.api.RLock;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
/**
 * 订单信息业务层方法
 */
@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private FilmShowMapper filmShowMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private FilmMapper filmMapper;
    @Resource
    private UserCouponMapper userCouponMapper;
    @Resource
    private CouponMapper couponMapper;
   //@Autowired
   //private RedisTemplate<String, Object> redisTemplate;
    // 2. 使用 Redisson 锁
    @Autowired
    private RedissonClient redissonClient;
//    @Autowired
//    private RabbitTemplate rabbitTemplate;
    @Transactional
    public void add(Orders orders) {
        Account currentUser = TokenUtils.getCurrentUser();
        orders.setUserId(currentUser.getId());
        orders.setOrderNo(DateUtil.format(new Date(), "yyyyMMddHHmmss"));
        orders.setCreateTime(DateUtil.now());
        orders.setStatus("待付款");
        // 获取座位列表
        List<Seat> seatList = orders.getSeatList();  // 定义 seatList
        // 定义 lockKeys 列表
        List<RLock> locks  = new ArrayList<>();  // 添加这行
        try {
            // 1. 为每个座位加 Redis 锁（这就是关键！）
            for (Seat seat : seatList) {
                // 用 showId 作为锁的key的一部分
                String lockKey = "seat:lock:" + orders.getShowId() + ":" +
                        seat.getRow() + ":" + seat.getCol();
                RLock lock = redissonClient.getLock(lockKey);
                locks.add(lock);
                boolean locked = lock.tryLock(5, 30,TimeUnit.SECONDS);
                if (!locked) {
                    throw new CustomException("500", "座位 " + seat.getRow() + "排" + seat.getCol() + "座 已被其他人选中");
                }
                System.out.println("获取锁成功: " + lockKey);  // 添加这行
            }

        FilmShow filmShow = filmShowMapper.selectById(orders.getShowId());
        double pricePerSeat = filmShow.getPrice();
        // 计算原价（座位数量 × 单价）
        int seatCount = orders.getSeatList().size();
        double totalPrice = pricePerSeat * seatCount;
        double finalPrice = totalPrice; // 最终支付价格
        double couponDiscount = 0; // 优惠金额
        // 如果有用户优惠券ID，处理优惠券逻辑
        if (orders.getUserCouponId() != null) {
            // 获取用户优惠券信息
            UserCoupon userCoupon = userCouponMapper.selectById(orders.getUserCouponId());
            if (userCoupon != null) {
                // 获取优惠券详情
                Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
                if (coupon != null) {
                    // 将字符串转换为数字
                    double minAmount = Double.parseDouble(coupon.getMinAmount());
                    double discountAmount = Double.parseDouble(coupon.getDiscountAmount());

                    // 检查是否满足最低消费条件
                    if (totalPrice >= minAmount) {
                        couponDiscount = discountAmount;
                        finalPrice = totalPrice - couponDiscount;
                        if (finalPrice < 0) {
                            finalPrice = 0;
                        }
                        // 删除已使用的优惠券
                        userCouponMapper.deleteById(orders.getUserCouponId());
                    } else {
                        throw new CustomException("500", "优惠券需消费满" + minAmount + "元才可使用");
                    }
                }
            }
        }
        // 设置最终价格
        orders.setPrice(finalPrice);
        // 转换一下座位信息
        orders.setSeat(JSONUtil.toJsonStr(orders.getSeatList()));
        // 判断用户钱够不够
        ordersMapper.insert(orders);
//            // 发送延迟消息，1分钟后检查订单状态
//            sendOrderDelayMessage(orders.getId());
        // 更新一下电影的票房
        Film film = filmMapper.selectById(orders.getFilmId());
        film.setTotal(film.getTotal() + orders.getPrice());
        filmMapper.updateById(film);
    }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException("500", "系统繁忙，请稍后重试");
        }finally {
            for (RLock lock : locks) {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                    // Redis 中的 key 被删除了
                    // 但 lock 对象还在内存中！name 属性还在！
                    System.out.println("释放锁: " + lock.getName());
                }
            }
        }
    }
//    // 发送延迟消息
//    private void sendOrderDelayMessage(Integer orderId) {
//        // 设置消息过期时间：1分钟（60000毫秒）
//        rabbitTemplate.convertAndSend(
//                RabbitMQConfig.ORDER_DELAY_EXCHANGE,
//                RabbitMQConfig.ORDER_ROUTING_KEY,
//                orderId,
//                message -> {
//                    message.getMessageProperties().setExpiration("60000"); // 1分钟
//                    return message;
//                }
//        );
//        System.out.println("发送延迟消息，订单ID：" + orderId + "，将在1分钟后检查");
//    }


    public void updateById(Orders orders) {
        User user = userMapper.selectById(orders.getUserId());
        user.setPoint(user.getPoint()+orders.getPrice());
        userMapper.updateById(user);
        ordersMapper.updateById(orders);
    }

    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            ordersMapper.deleteById(id);
        }
    }

    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    public List<Orders> selectAll(Orders orders) {
        List<Orders> dbOrders = ordersMapper.selectAll(orders);
        for (Orders dbOrder : dbOrders) {
            dbOrder.setSeatList(JSONUtil.toList(dbOrder.getSeat(), Seat.class));
        }
        return dbOrders;
    }

    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.USER.name().equals(currentUser.getRole())) {
            orders.setUserId(currentUser.getId());
        }
        if (RoleEnum.CINEMA.name().equals(currentUser.getRole())) {
            orders.setCinemaId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = selectAll(orders);
        return PageInfo.of(list);
    }

    public void refund(Integer id) {
        Orders orders = ordersMapper.selectById(id);
        long time = DateUtil.parse(orders.getTime(), "yyyy-MM-dd HH:mm:ss").getTime();
        long now = DateUtil.parse(DateUtil.now(), "yyyy-MM-dd HH:mm:ss").getTime();
        if (now + 3600 > time) {
            throw new CustomException("500", "您已错过退票时间，无法退票");
        }
        orders.setStatus("已退票");
        ordersMapper.updateById(orders);
        // 返回用户的钱
        User user = userMapper.selectById(orders.getUserId());
        user.setAccount(user.getAccount() + orders.getPrice());
//        //扣除增加的积分
//        user.setPoint(user.getPoint()-orders.getPrice());
        userMapper.updateById(user);
        // 扣除电影的票房
        Film film = filmMapper.selectById(orders.getFilmId());
        if (ObjectUtil.isNotEmpty(film)) {
            film.setTotal(film.getTotal() - orders.getPrice());
            filmMapper.updateById(film);
        }
    }
    public void charge(Integer id){
        Orders orders = ordersMapper.selectById(id);
        User user = userMapper.selectById(orders.getUserId());
        if (user.getAccount() < orders.getPrice()) {
            throw new CustomException("500", "您的账户余额不足，请到个人中心充值");
        }
        user.setAccount(user.getAccount() - orders.getPrice());
        userMapper.updateById(user);
        orders.setStatus("待取票");
        ordersMapper.updateById(orders);
    }
public void cancelOrder(Integer id){
    Orders orders = ordersMapper.selectById(id);
    orders.setStatus("已取消");
    ordersMapper.updateById(orders);
}

    public Map<String, Object> todayTotal() {
//        Orders orders = new Orders();
//        orders.setCreateTime(DateUtil.today());
//        List<Orders> list = ordersMapper.selectAll(orders);
//        double sum = list.stream().mapToDouble(Orders::getPrice).sum();

        // 查询"待取票"的订单
        Orders order1 = new Orders();
        order1.setCreateTime(DateUtil.today());
        order1.setStatus("待取票");
        List<Orders> list1 = ordersMapper.selectAll(order1);
        // 查询"已取票"的订单
        Orders order2 = new Orders();
        order2.setCreateTime(DateUtil.today());
        order2.setStatus("已取票");
        List<Orders> list2 = ordersMapper.selectAll(order2);
        // 合并两个列表
        List<Orders> allList = new ArrayList<>();
        allList.addAll(list1);
        allList.addAll(list2);
        double sum = allList.stream().mapToDouble(Orders::getPrice).sum();

        Map<String, Object> map = new HashMap<>();
        map.put("total", sum);
        map.put("time", DateUtil.now());
        return map;
    }

    public Double selectTodayPrice(Integer filmId) {
        Orders orders = new Orders();
        orders.setFilmId(filmId);
        List<Orders> list = ordersMapper.selectAll(orders);
        // 3. 使用Stream处理数据
        return list.stream()
                // 筛选条件：非退票 + 今天创建的订单
                .filter(x -> !"已退票".equals(x.getStatus()) && x.getCreateTime().contains(DateUtil.today()))
                // 提取订单金额
                .mapToDouble(Orders::getPrice)
                // 求和
                .sum();
    }
}
