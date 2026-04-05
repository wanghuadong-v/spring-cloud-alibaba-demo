package org.example.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户服务启动类
 * 
 * 作用：处理用户相关的业务逻辑
 * - 用户注册、登录
 * - 用户信息查询
 * - 用户权限管理
 * 
 * 注册到Nacos后，其他服务（如订单服务）可以通过服务名调用它
 */
@SpringBootApplication
@EnableDiscoveryClient  // 启用Nacos服务发现，注册到Nacos
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
        System.out.println("=== User Service 用户服务启动成功 ===");
        System.out.println("访问地址: http://localhost:8081");
        System.out.println("功能：提供用户信息的增删改查接口");
    }
}
