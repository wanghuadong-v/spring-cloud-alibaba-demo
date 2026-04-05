package org.example.order.feign;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 账户服务 Feign 客户端降级处理类
 * 
 * 当 account-service 不可用时的兜底方案
 * 作用：防止级联故障，保证系统可用性
 * 
 * 分布式事务场景下的降级：
 * - 如果扣减余额失败，应该触发全局事务回滚
 * - 这里返回错误信息，让调用方决定如何处理
 */
@Component
public class AccountFeignClientFallback implements AccountFeignClient {
    
    @Override
    public Map<String, Object> getAccountInfo(Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "账户服务不可用，请稍后重试");
        result.put("fallback", true);
        return result;
    }
    
    @Override
    public Map<String, Object> initAccount(Long userId, BigDecimal initialBalance) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "账户服务不可用，初始化账户失败");
        result.put("fallback", true);
        return result;
    }
    
    @Override
    public Map<String, Object> deductBalance(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "账户服务不可用，扣减余额失败");
        result.put("fallback", true);
        // 返回特殊标记，触发分布式事务回滚
        result.put("needRollback", true);
        return result;
    }
    
    @Override
    public Map<String, Object> recharge(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "账户服务不可用，充值失败");
        result.put("fallback", true);
        return result;
    }
}
