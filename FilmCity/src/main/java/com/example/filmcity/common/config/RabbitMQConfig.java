//package com.example.filmcity.common.config;
//
//import org.springframework.amqp.core.*;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class RabbitMQConfig {
//
//    // 延迟队列名称
//    public static final String ORDER_DELAY_QUEUE = "order.delay.queue";
//    // 死信队列名称（实际处理取消订单的队列）
//    public static final String ORDER_DEAD_QUEUE = "order.dead.queue";
//    // 延迟交换机
//    public static final String ORDER_DELAY_EXCHANGE = "order.delay.exchange";
//    // 死信交换机
//    public static final String ORDER_DEAD_EXCHANGE = "order.dead.exchange";
//    // 路由key
//    public static final String ORDER_ROUTING_KEY = "order.cancel";
//
//    @Bean
//    public Queue orderDelayQueue() {
//        return QueueBuilder.durable(ORDER_DELAY_QUEUE)
//                .withArgument("x-dead-letter-exchange", ORDER_DEAD_EXCHANGE)
//                .withArgument("x-dead-letter-routing-key", ORDER_ROUTING_KEY)
//                .build();
//    }
//
//    @Bean
//    public Queue orderDeadQueue() {
//        return QueueBuilder.durable(ORDER_DEAD_QUEUE).build();
//    }
//
//    @Bean
//    public DirectExchange orderDelayExchange() {
//        return new DirectExchange(ORDER_DELAY_EXCHANGE);
//    }
//
//    @Bean
//    public DirectExchange orderDeadExchange() {
//        return new DirectExchange(ORDER_DEAD_EXCHANGE);
//    }
//
//    @Bean
//    public Binding orderDelayBinding() {
//        return BindingBuilder.bind(orderDelayQueue())
//                .to(orderDelayExchange())
//                .with(ORDER_ROUTING_KEY);
//    }
//
//    @Bean
//    public Binding orderDeadBinding() {
//        return BindingBuilder.bind(orderDeadQueue())
//                .to(orderDeadExchange())
//                .with(ORDER_ROUTING_KEY);
//    }
//}