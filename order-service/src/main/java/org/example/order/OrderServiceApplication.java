package org.example.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 订单服务启动类
 * 
 * 核心功能：
 * 1. 处理订单相关业务（创建订单、查询订单等）
 * 2. 通过 OpenFeign 调用用户服务获取用户信息
 * 
 * 注解说明：
 * @EnableDiscoveryClient - 启用Nacos服务发现，注册到Nacos
 * @EnableFeignClients - 启用OpenFeign客户端，开启服务间调用能力
 * 
 * 就像：订单部门需要查询用户信息时，不用亲自去用户部门，
 * 而是通过内部电话（Feign）直接联系，由Nacos自动转接
 */
@SpringBootApplication
@EnableDiscoveryClient  // 注册到Nacos
@EnableFeignClients     // 启用Feign客户端，必须加这个注解才能使用Feign
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("=== Order Service 订单服务启动成功 ===");
        System.out.println("访问地址: http://localhost:8082");
        System.out.println("功能：处理订单，通过OpenFeign调用user-service获取用户信息");
    }
}
