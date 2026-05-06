package com.example.filmcity.common.config;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private JWTInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor).addPathPatterns("/**")
//                新加的
//                .excludePathPatterns("/alipay/**")
                // 解除支付宝路径的拦截
                .excludePathPatterns("/alipay/**")
                // 排除用户查询接口（如果需要）
                .excludePathPatterns("/user/selectById/**")
                // 排除静态资源和错误页面
                .excludePathPatterns("/favicon.ico")
                .excludePathPatterns("/error")
                .excludePathPatterns("/error/**")
                .excludePathPatterns("/")
                .excludePathPatterns("/login", "/register", "/files/**")
                .excludePathPatterns("/testRedis")
                .excludePathPatterns("/viewFilmCache");

    }

}
