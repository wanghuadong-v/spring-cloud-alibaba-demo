package org.example.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Gateway 网关服务启动类
 * 
 * 作用：就像公司前台，所有请求都先到这里，然后被引导到具体的服务
 * - 统一入口：所有客户端请求都走网关
 * - 路由转发：根据URL路径将请求转发到不同的微服务
 * - 负载均衡：自动选择健康的服务实例
 * - 权限校验：统一进行认证鉴权
 */
@SpringBootApplication
@EnableDiscoveryClient  // 启用Nacos服务发现，让网关能从Nacos找到其他服务
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
        System.out.println("=== Gateway 网关服务启动成功 ===");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("功能：所有请求的统一入口，自动路由到 user-service 或 order-service");
    }
}
