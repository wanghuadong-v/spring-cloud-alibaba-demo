package org.example.account.controller;

import org.example.account.entity.Account;
import org.example.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 账户控制器
 * 
 * 提供账户余额管理 REST API，用于学习分布式事务
 * 
 * 核心接口：
 * - POST /account/init/{userId}          初始化账户（充值）
 * - POST /account/deduct                 扣减余额（分布式事务参与者）
 * - GET  /account/info/{userId}          查询账户信息
 * - POST /account/recharge               充值
 * 
 * 分布式事务场景：
 * 当 order-service 创建订单时，会调用此服务的扣减余额接口
 * 如果订单创建失败，扣减的余额需要回滚 - 这就是分布式事务要解决的问题
 */
@RestController
@RequestMapping("/account")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    /**
     * 初始化账户 - 给用户创建账户并设置初始余额
     * 
     * 使用场景：新用户注册后，初始化账户余额
     */
    @PostMapping("/init")
    public Map<String, Object> initAccount(
            @RequestParam("userId") Long userId,
            @RequestParam(defaultValue = "10000",required = false) BigDecimal initialBalance) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Account account = accountService.initAccount(userId, initialBalance);
            result.put("success", true);
            result.put("message", "账户初始化成功");
            result.put("account", account);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "账户初始化失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 查询账户信息
     */
    @GetMapping("/info")
    public Map<String, Object> getAccountInfo(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        Account account = accountService.getAccountByUserId(userId);
        if (account != null) {
            result.put("success", true);
            result.put("account", account);
        } else {
            result.put("success", false);
            result.put("message", "账户不存在");
        }
        
        return result;
    }
    
    /**
     * 扣减余额 - 分布式事务版本
     * 
     * 重要：此接口会被 order-service 通过 Feign 调用
     * 它参与 Seata 全局事务，如果全局事务回滚，扣减操作也会回滚
     * 
     * 参数示例：
     * {
     *   "userId": 1,
     *   "amount": 1000.00
     * }
     */
    @PostMapping("/deduct")
    public Map<String, Object> deductBalance(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        
        // 调用分布式事务版本的扣减方法
        return accountService.deductBalanceDistributed(userId, amount);
    }
    
    /**
     * 扣减余额 - 本地事务版本（测试用）
     * 
     * 与分布式事务版本的区别：
     * - 本地事务：只保证 account-service 自己的操作原子性
     * - 分布式事务：参与全局事务，可以被回滚
     */
    @PostMapping("/deduct/local")
    public Map<String, Object> deductBalanceLocal(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        
        return accountService.deductBalanceLocal(userId, amount);
    }
    
    /**
     * 充值
     */
    @PostMapping("/recharge")
    public Map<String, Object> recharge(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        
        return accountService.addBalance(userId, amount);
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "account-service");
        health.put("feature", "分布式事务学习");
        return health;
    }
}
