package org.example.account.service;

import io.seata.core.context.RootContext;
import org.example.account.entity.Account;
import org.example.account.mapper.AccountMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 账户服务业务层
 * 
 * 提供账户余额管理功能，用于学习分布式事务
 * 
 * 关键概念：
 * - @Transactional：本地事务，只保证当前服务的数据库操作原子性
 * - @GlobalTransactional：分布式事务（Seata），保证跨多个服务的操作原子性
 */
@Service
public class AccountService {
    
    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);
    
    @Autowired
    private AccountMapper accountMapper;
    
    /**
     * 查询账户信息
     */
    public Account getAccountByUserId(Long userId) {
        return accountMapper.selectByUserId(userId);
    }
    
    /**
     * 初始化账户（给用户创建账户并充值）
     */
    @Transactional
    public Account initAccount(Long userId, BigDecimal initialBalance) {
        // 先检查是否已存在
        Account existing = accountMapper.selectByUserId(userId);
        if (existing != null) {
            logger.info("用户 {} 已存在账户，当前余额: {}", userId, existing.getBalance());
            return existing;
        }
        
        // 创建新账户
        Account account = new Account();
        account.setUserId(userId);
        account.setBalance(initialBalance);
        accountMapper.insert(account);
        
        logger.info("为用户 {} 创建账户，初始余额: {}", userId, initialBalance);
        return account;
    }
    
    /**
     * 扣减余额 - 本地事务版本
     * 
     * 使用场景：单服务内部调用
     * 特点：只保证 account-service 自己的数据库操作成功或回滚
     */
    @Transactional
    public Map<String, Object> deductBalanceLocal(Long userId, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        
        logger.info("【本地事务】扣减用户 {} 余额 {}", userId, amount);
        
        // 检查账户
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            result.put("success", false);
            result.put("message", "账户不存在");
            return result;
        }
        
        // 检查余额
        if (account.getBalance().compareTo(amount) < 0) {
            result.put("success", false);
            result.put("message", "余额不足，当前余额: " + account.getBalance());
            return result;
        }
        
        // 扣减余额
        int affected = accountMapper.deductBalance(userId, amount);
        if (affected > 0) {
            result.put("success", true);
            result.put("message", "扣减成功");
            result.put("userId", userId);
            result.put("deductAmount", amount);
            result.put("remainingBalance", account.getBalance().subtract(amount));
        } else {
            result.put("success", false);
            result.put("message", "扣减失败");
        }
        
        return result;
    }
    
    /**
     * 扣减余额 - 分布式事务版本（Seata）
     * 
     * 使用场景：被其他服务（如 order-service）通过 Feign 调用
     * 特点：参与全局事务，如果全局事务回滚，此操作也会回滚
     * 
     * @GlobalTransactional 注解：标记这是一个分布式事务的参与者
     * 但通常这个注解应该放在调用方（order-service），这里只是演示
     */
    @Transactional
    public Map<String, Object> deductBalanceDistributed(Long userId, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取全局事务ID（如果有）
        String xid = RootContext.getXID();
        logger.info("【分布式事务】扣减用户 {} 余额 {}，全局事务ID: {}", userId, amount, xid);
        
        // 检查账户
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            result.put("success", false);
            result.put("message", "账户不存在");
            // 抛出异常触发事务回滚
            throw new RuntimeException("账户不存在，用户ID: " + userId);
        }
        
        // 检查余额
        if (account.getBalance().compareTo(amount) < 0) {
            result.put("success", false);
            result.put("message", "余额不足，当前余额: " + account.getBalance());
            // 抛出异常触发事务回滚
            throw new RuntimeException("余额不足，用户ID: " + userId + ", 需要: " + amount + ", 实际: " + account.getBalance());
        }
        
        // 扣减余额
        int affected = accountMapper.deductBalance(userId, amount);
        if (affected > 0) {
            result.put("success", true);
            result.put("message", "扣减成功");
            result.put("userId", userId);
            result.put("deductAmount", amount);
            
            // 查询最新余额
            Account updated = accountMapper.selectByUserId(userId);
            result.put("remainingBalance", updated.getBalance());
            
            logger.info("【分布式事务】扣减成功，用户 {}，剩余余额: {}", userId, updated.getBalance());
        } else {
            result.put("success", false);
            result.put("message", "扣减失败");
            throw new RuntimeException("扣减余额失败，用户ID: " + userId);
        }
        
        return result;
    }
    
    /**
     * 增加余额
     */
    @Transactional
    public Map<String, Object> addBalance(Long userId, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            result.put("success", false);
            result.put("message", "账户不存在");
            return result;
        }
        
        int affected = accountMapper.addBalance(userId, amount);
        if (affected > 0) {
            result.put("success", true);
            result.put("message", "充值成功");
            result.put("userId", userId);
            result.put("addAmount", amount);
            
            Account updated = accountMapper.selectByUserId(userId);
            result.put("currentBalance", updated.getBalance());
        } else {
            result.put("success", false);
            result.put("message", "充值失败");
        }
        
        return result;
    }
}
