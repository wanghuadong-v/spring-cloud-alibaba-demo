package org.example.gateway.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.util.ArrayList;
import java.util.List;

/**
 * Swagger / OpenAPI 聚合配置类
 * 
 * 作用：在网关层聚合所有微服务的 API 文档
 * 访问地址：http://localhost:8080/swagger-ui.html
 * 
 * 原理：网关从 Nacos 获取所有服务的路由信息，
 *      自动为每个服务创建一个 Swagger 分组
 */
@Configuration
public class SwaggerConfig {

    /**
     * 聚合所有微服务的 OpenAPI 分组
     * 
     * @param locator 路由定位器，用于获取网关路由信息
     * @return 分组列表
     */
    @Bean
    @Lazy(false)  // 确保在启动时就初始化
    public List<GroupedOpenApi> apis(RouteDefinitionLocator locator) {
        List<GroupedOpenApi> groups = new ArrayList<>();
        
        // 获取所有路由定义
        List<RouteDefinition> definitions = locator.getRouteDefinitions()
                .collectList()
                .block();
        
        if (definitions != null) {
            for (RouteDefinition definition : definitions) {
                String routeId = definition.getId();
                
                // 排除网关自身的路由
                if (routeId != null && !routeId.equals("gateway-service")) {
                    // 为每个服务创建一个 Swagger 分组
                    GroupedOpenApi api = GroupedOpenApi.builder()
                            .group(routeId)  // 分组名称：user-service、order-service
                            .pathsToMatch("/" + routeId + "/**")  // 匹配路径
                            .build();
                    groups.add(api);
                }
            }
        }
        
        return groups;
    }
}
