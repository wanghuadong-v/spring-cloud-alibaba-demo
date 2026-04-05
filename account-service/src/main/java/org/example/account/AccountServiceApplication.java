package org.example.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 账户服务启动类
 * 
 * 用于学习分布式事务，提供账户余额管理功能
 * 
 * @EnableDiscoveryClient 启用服务注册发现，自动注册到Nacos
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AccountServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AccountServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("账户服务启动成功！");
        System.out.println("端口: 8083");
        System.out.println("功能: 账户余额管理（用于学习分布式事务）");
        System.out.println("========================================");
    }
}
