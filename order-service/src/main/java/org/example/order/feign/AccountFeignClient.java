package org.example.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 账户服务 Feign 客户端
 * 
 * 用于 order-service 调用 account-service 的接口
 * 核心场景：创建订单时扣减用户余额
 * 
 * 分布式事务关键：
 * - 此接口的调用会传播 Seata 全局事务上下文
 * - account-service 的扣减操作会参与 order-service 发起的全局事务
 * 
 * @FeignClient 参数说明：
 * - name: 服务名，对应 Nacos 中注册的服务名称
 * - fallback: 降级处理类，当 account-service 不可用时的兜底方案
 */
@FeignClient(name = "account-service", fallback = AccountFeignClientFallback.class)
public interface AccountFeignClient {
    
    /**
     * 查询账户信息
     */
    @GetMapping("/account/info")
    Map<String, Object> getAccountInfo(@RequestParam("userId") Long userId);
    
    /**
     * 初始化账户
     */
    @PostMapping("/account/init")
    Map<String, Object> initAccount(@RequestParam("userId") Long userId, 
                                     @RequestParam("initialBalance") BigDecimal initialBalance);
    
    /**
     * 扣减余额 - 分布式事务版本
     * 
     * 重要：此调用会参与 Seata 全局事务
     * 请求头中的 XID（全局事务ID）会自动传递
     */
    @PostMapping("/account/deduct")
    Map<String, Object> deductBalance(@RequestBody Map<String, Object> params);
    
    /**
     * 充值
     */
    @PostMapping("/account/recharge")
    Map<String, Object> recharge(@RequestBody Map<String, Object> params);
}
