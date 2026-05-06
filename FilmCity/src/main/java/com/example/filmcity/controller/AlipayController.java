package com.example.filmcity.controller;

import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.example.filmcity.common.Result;
import com.example.filmcity.entity.User;
import com.example.filmcity.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.Date;
import java.util.Map;


@RestController
@RequestMapping("/alipay")
public class AlipayController {

    @Resource
    private AlipayClient alipayClient;

    @Resource
    private UserService userService;

    @Value("${alipay.notifyUrl}")
    private String notifyUrl;

    @Value("${alipay.returnUrl}")
    private String returnUrl;

    /**
     * 支付宝支付 - GET接口
     */
    @GetMapping("/pay")
    public void pay(@RequestParam Double account,
                    @RequestParam Integer userId,
                    HttpServletResponse response) throws Exception {

        System.out.println("=== 收到支付宝支付请求 ===");
        String outTradeNo = "PAY" + System.currentTimeMillis() + "_" + userId;
        System.out.println("生成的订单号: " + outTradeNo); // 添加日志

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(returnUrl);
        request.setNotifyUrl(notifyUrl);

        String bizContent = String.format(
                "{\"out_trade_no\":\"%s\",\"total_amount\":\"%.2f\",\"subject\":\"账户充值\",\"body\":\"用户%d充值%.2f元\",\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}",
                outTradeNo, account, userId, account
        );

        request.setBizContent(bizContent);

        // 获取支付宝HTML
        String alipayForm = alipayClient.pageExecute(request).getBody();
        System.out.println("支付宝返回HTML长度: " + alipayForm.length());

        // 调试：查看支付宝返回的内容
        System.out.println("=== 支付宝返回内容 ===");
        System.out.println(alipayForm.substring(0, Math.min(500, alipayForm.length())));

        // 最简单的解决方案：直接返回支付宝的HTML，不添加任何额外内容
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(alipayForm);
        response.getWriter().flush();
        response.getWriter().close();
    }

    /**
     * 支付宝异步回调通知
     */
    @PostMapping("/notify")
    @ResponseBody
    public String notify(HttpServletRequest request) {
        try {
            System.out.println("=== 支付宝回调开始 ===");

            String tradeStatus = request.getParameter("trade_status");
            String outTradeNo = request.getParameter("out_trade_no");
            String totalAmount = request.getParameter("total_amount");

            System.out.println("交易状态: " + tradeStatus);
            System.out.println("订单号: " + outTradeNo);
            System.out.println("支付金额: " + totalAmount);

            // 验证支付状态
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 从订单号解析用户ID
                Integer userId = null;
                if (outTradeNo != null && outTradeNo.contains("_"))
                {
                    try {
                        // 订单号格式: PAY时间戳_用户ID
                        String[] parts = outTradeNo.split("_");
                        if (parts.length >= 2) {
                            userId = Integer.parseInt(parts[1]);
                            System.out.println("✅ 解析到用户ID: " + userId);
                        }
                    } catch (Exception e) {
                        System.err.println("❌ 解析用户ID失败: " + e.getMessage());
                        return "failure";
                    }
                }


                if (userId != null) {
                    // 调用充值服务
                    Double rechargeAmount = Double.parseDouble(totalAmount);
                    // 调用新的充值方法
                    userService.recharge(userId, rechargeAmount);
                    System.out.println("充值成功: 用户" + userId + "充值" + totalAmount + "元");
                }

                return "success";
            }

            return "failure";
        } catch (Exception e) {
            e.printStackTrace();
            return "failure";
        }
    }



    /**
     * 支付成功同步返回
     */
    @GetMapping("/return")
    @ResponseBody
    public Result returnUrl(HttpServletRequest request, HttpServletResponse response) {
        System.out.println("=== 支付宝同步返回 ===");

        String tradeNo = request.getParameter("trade_no");
        String outTradeNo = request.getParameter("out_trade_no");
        String totalAmount = request.getParameter("total_amount");

        System.out.println("支付宝交易号: " + tradeNo);
        System.out.println("商户订单号: " + outTradeNo);
        System.out.println("支付金额: " + totalAmount);
        System.out.println("充值结果: 充值成功");
//        // ✅ 新增：实际调用充值
//        try {
//            // 解析用户ID
//            if (outTradeNo != null && outTradeNo.contains("_") && totalAmount != null) {
//                String[] parts = outTradeNo.split("_");
//                if (parts.length >= 2) {
//                    Integer userId = Integer.parseInt(parts[1]);
//                    Double rechargeAmount = Double.parseDouble(totalAmount);
//
//                    // 调用充值服务
//                    User result = userService.recharge(userId, rechargeAmount);
//
//                    if (result != null) {
//                        System.out.println("✅ 同步返回充值成功: 用户" + userId +
//                                "充值" + rechargeAmount + "元");
//                        System.out.println("✅ 用户余额: " + result.getAccount());
//
//                    }
//                }
//            }
//        } catch (Exception e) {
//            System.err.println("同步返回充值失败: " + e.getMessage());
//        }
//        try {
//            response.sendRedirect("http://localhost:5173/front/person");
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

        return Result.success("支付成功");
    }

}