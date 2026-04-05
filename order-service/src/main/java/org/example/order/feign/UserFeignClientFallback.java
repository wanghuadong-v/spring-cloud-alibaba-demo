package org.example.order.feign;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务 Feign 降级处理类
 * 
 * 什么是降级？
 * 就像：你打电话给朋友，但朋友没接（服务不可用），
 *      这时候你不是说"电话打不通"，而是说"朋友暂时不在，请稍后再试"
 * 
 * 什么时候触发？
 * - 目标服务宕机
 * - 网络超时
 * - 服务抛出异常
 * 
 * 作用：
 * - 防止服务雪崩（一个服务挂了导致连锁反应）
 * - 提供友好的错误提示
 * - 保证系统稳定性
 */
@Component  // 必须加@Component，让Spring管理这个类
public class UserFeignClientFallback implements UserFeignClient {
    
    @Override
    public Map<String, Object> getUserById(Long id) {
        // 当 user-service 不可用时，返回默认数据
        Map<String, Object> fallbackUser = new HashMap<>();
        fallbackUser.put("id", id);
        fallbackUser.put("username", "未知用户（服务降级）");
        fallbackUser.put("email", "unknown@fallback.com");
        fallbackUser.put("phone", "00000000000");
        fallbackUser.put("address", "服务暂时不可用");
        fallbackUser.put("note", "这是降级数据，user-service 可能已下线");
        return fallbackUser;
    }
    
    @Override
    public String getUsernameById(Long id) {
        return "未知用户（服务降级）";
    }
    
    @Override
    public Map<String, String> getServiceInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("status", "DOWN");
        info.put("message", "user-service 服务不可用，已触发降级");
        return info;
    }
}
