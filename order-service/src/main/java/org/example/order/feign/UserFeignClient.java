package org.example.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 用户服务 Feign 客户端
 * 
 * 这是 OpenFeign 的核心用法！
 * 
 * 作用：像调用本地方法一样调用远程服务
 * 就像：你打电话给朋友，只需要知道朋友的电话号码（服务名），
 *      不用关心朋友具体在哪里（IP地址），也不用自己走过去（HTTP请求）
 * 
 * @FeignClient 参数说明：
 * - name/value: 服务名，对应Nacos中注册的服务名 "user-service"
 * - path: 接口基础路径（可选）
 * - fallback: 降级处理类（服务不可用时执行）
 * 
 * 原理：
 * 1. 通过服务名从Nacos获取服务实例列表
 * 2. 使用负载均衡选择一个实例
 * 3. 自动将方法调用转换为HTTP请求
 * 4. 自动处理请求和响应的序列化/反序列化
 */
@FeignClient(
    name = "user-service",  // Nacos中注册的服务名
    fallback = UserFeignClientFallback.class  // 降级处理类
)
public interface UserFeignClient {
    
    /**
     * 根据用户ID查询用户信息
     * 
     * 这个方法的调用过程：
     * 1. 你调用 getUserById(1L)
     * 2. Feign自动转换为 HTTP GET 请求：http://user-service/user/get/1
     * 3. 通过Nacos找到 user-service 的实际地址
     * 4. 发送请求并获取响应
     * 5. 自动将JSON响应转换为 Map 对象
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/user/get-by-id-v2")
    Map<String, Object> getUserById(@RequestParam("id") Long id);
    
    /**
     * 根据用户ID查询用户名
     */
    @GetMapping("/user/get-username")
    String getUsernameById(@RequestParam("id") Long id);
    
    /**
     * 获取用户服务信息
     */
    @GetMapping("/user/service-info")
    Map<String, String> getServiceInfo();
}
