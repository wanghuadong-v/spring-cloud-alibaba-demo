package org.example.user.controller;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Redisson 分布式锁演示控制器
 * 
 * 本控制器演示 Redisson 提供的各种分布式锁功能：
 * 1. 可重入锁（Reentrant Lock）- 最常用的锁
 * 2. 公平锁（Fair Lock）- 按请求顺序获取锁
 * 3. 读写锁（ReadWrite Lock）- 读共享、写独占
 * 4. 红锁（RedLock）- 多节点部署时使用
 * 
 * 什么是可重入锁？
 * 同一线程可以多次获取同一个锁，而不会导致死锁。
 * 就像你进家门，拿了钥匙开门进去，可以在家里随便走动（多次获取锁），
 * 不需要每次都重新拿钥匙。
 * 
 * 什么是看门狗（Watch Dog）？
 * Redisson 会自动监控锁的持有时间，如果业务还没执行完，
 * 会自动续期锁的过期时间，防止业务执行过程中锁过期。
 * 就像你请了个保镖，每隔一段时间就帮你续租酒店房间，直到你离开。
 */
@RestController
@RequestMapping("/redisson")
public class RedissonLockController {

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 【Redisson 演示】可重入锁 - 秒杀扣减库存示例
     * 
     * 业务场景：
     * 秒杀活动中，多个用户同时抢购同一件商品，需要保证库存扣减的原子性。
     * 
     * 工作流程：
     * 1. 获取锁（等待时间 3 秒，锁有效期 10 秒）
     * 2. 查询当前库存
     * 3. 判断库存是否充足
     * 4. 扣减库存
     * 5. 释放锁
     * 
     * 锁的命名规范：
     * - 业务类型:业务标识:操作对象
     * - 例如：seckill:stock:1001 表示商品 1001 的秒杀库存锁
     * 
     * @param productId 商品ID
     * @param quantity  购买数量
     * @return 扣减结果
     */
    @PostMapping("/seckill")
    public Map<String, Object> seckill(@RequestParam String productId, 
                                        @RequestParam(defaultValue = "1") int quantity) {
        Map<String, Object> result = new HashMap<>();
        
        // 创建锁对象，锁的 key 为 "seckill:stock:" + productId
        RLock lock = redissonClient.getLock("seckill:stock:" + productId);
        
        try {
            /**
             * 尝试获取锁
             * 
             * 参数说明：
             * - waitTime: 3  等待获取锁的最长时间（秒），超过这个时间还没获取到就放弃
             * - leaseTime: 10 锁的持有时间（秒），超过这个时间锁自动释放
             * - TimeUnit.SECONDS: 时间单位
             * 
             * 如果不指定 leaseTime（设为 -1），Redisson 会启用看门狗机制，
             * 自动续期锁的有效期，直到业务执行完成。
             */
            boolean locked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            
            if (locked) {
                try {
                    // ========== 业务逻辑开始 ==========
                    
                    // 模拟：从 Redis 获取当前库存
                    // 实际项目中，这里应该查询 Redis 或数据库
                    String stockKey = "product:stock:" + productId;
                    int currentStock = getMockStock(productId);
                    
                    System.out.println("【Redisson 锁】获取锁成功，当前库存: " + currentStock);
                    
                    // 模拟业务处理时间（1秒）
                    Thread.sleep(5000);
                    
                    if (currentStock >= quantity) {
                        // 扣减库存
                        int newStock = currentStock - quantity;
                        // 实际项目中：redisTemplate.opsForValue().set(stockKey, newStock);
                        
                        result.put("success", true);
                        result.put("message", "秒杀成功");
                        result.put("productId", productId);
                        result.put("quantity", quantity);
                        result.put("remainStock", newStock);
                        result.put("lockInfo", "使用 Redisson 可重入锁保证原子性");
                    } else {
                        result.put("success", false);
                        result.put("message", "库存不足");
                        result.put("currentStock", currentStock);
                        result.put("requiredQuantity", quantity);
                    }
                    
                    // ========== 业务逻辑结束 ==========
                    
                } finally {
                    // 释放锁
                    // 检查当前线程是否持有该锁，避免误删其他线程的锁
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                        System.out.println("【Redisson 锁】锁已释放");
                    }
                }
            } else {
                // 获取锁失败
                result.put("success", false);
                result.put("message", "系统繁忙，请稍后再试");
                result.put("reason", "获取分布式锁失败，可能有其他用户正在操作");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.put("success", false);
            result.put("message", "操作被中断");
        }
        
        return result;
    }

    /**
     * 【Redisson 演示】公平锁 - 按请求顺序获取锁
     * 
     * 与可重入锁的区别：
     * - 可重入锁：多个线程同时抢锁，谁抢到谁执行（不公平）
     * - 公平锁：按请求锁的顺序依次获取（公平）
     * 
     * 适用场景：
     * - 需要保证请求的处理顺序
     * - 防止某些请求长时间等待（饥饿）
     * 
     * @param taskId 任务ID
     * @return 执行结果
     */
    @PostMapping("/fair-lock")
    public Map<String, Object> fairLockDemo(@RequestParam String taskId) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取公平锁
        RLock fairLock = redissonClient.getFairLock("fair:task:" + taskId);
        
        try {
            // 尝试获取锁，最多等待 5 秒
            boolean locked = fairLock.tryLock(5, 30, TimeUnit.SECONDS);
            
            if (locked) {
                try {
                    System.out.println("【公平锁】任务 " + taskId + " 获取锁，开始执行");
                    
                    // 模拟任务执行（2秒）
                    Thread.sleep(2000);
                    
                    result.put("success", true);
                    result.put("message", "任务执行成功（使用公平锁）");
                    result.put("taskId", taskId);
                    result.put("lockType", "公平锁");
                    result.put("feature", "按请求顺序获取锁，防止饥饿");
                    
                } finally {
                    if (fairLock.isHeldByCurrentThread()) {
                        fairLock.unlock();
                        System.out.println("【公平锁】任务 " + taskId + " 释放锁");
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "获取公平锁超时");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.put("success", false);
            result.put("message", "操作被中断");
        }
        
        return result;
    }

    /**
     * 【Redisson 演示】读写锁 - 读共享、写独占
     * 
     * 读写锁特点：
     * - 读锁（Read Lock）：多个线程可以同时获取，用于读取数据
     * - 写锁（Write Lock）：独占锁，用于修改数据
     * - 读写互斥：读的时候不能写，写的时候不能读
     * 
     * 适用场景：
     * - 读多写少的业务场景
     * - 缓存数据的读写控制
     * 
     * @param resource 资源名称
     * @param lockType 锁类型：read 或 write
     * @return 操作结果
     */
    @PostMapping("/rw-lock")
    public Map<String, Object> readWriteLockDemo(@RequestParam String resource,
                                                  @RequestParam(defaultValue = "read") String lockType) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取读写锁对象
        var rwLock = redissonClient.getReadWriteLock("rw:" + resource);
        
        RLock lock;
        if ("write".equals(lockType)) {
            lock = rwLock.writeLock();  // 获取写锁
        } else {
            lock = rwLock.readLock();   // 获取读锁
        }
        
        try {
            boolean locked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            
            if (locked) {
                try {
                    System.out.println("【读写锁】获取 " + lockType + " 锁成功，资源: " + resource);
                    
                    // 模拟操作
                    Thread.sleep(1000);
                    
                    result.put("success", true);
                    result.put("message", ("write".equals(lockType) ? "写" : "读") + "操作成功");
                    result.put("resource", resource);
                    result.put("lockType", lockType);
                    result.put("feature", "读锁共享，写锁独占，读写互斥");
                    
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "获取 " + lockType + " 锁失败");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.put("success", false);
            result.put("message", "操作被中断");
        }
        
        return result;
    }

    /**
     * 【Redisson 演示】看门狗自动续期机制
     * 
     * 业务场景：
     * 某些业务执行时间不确定，可能很短，也可能很长。
     * 如果锁的过期时间设置太长，业务执行完后锁还占用着，浪费资源。
     * 如果设置太短，业务还没执行完锁就过期了，会有并发问题。
     * 
     * 看门狗机制：
     * - 不指定 leaseTime 时，Redisson 会自动启用看门狗
     * - 看门狗默认每 10 秒检查一次锁的持有情况
     * - 如果业务还在执行，自动续期锁的有效期（默认续期 30 秒）
     * - 业务执行完成后，锁自动释放
     * 
     * @param taskName 任务名称
     * @param executeTime 执行时间（秒）
     * @return 执行结果
     */
    @PostMapping("/watchdog")
    public Map<String, Object> watchDogDemo(@RequestParam String taskName,
                                             @RequestParam(defaultValue = "5") int executeTime) {
        Map<String, Object> result = new HashMap<>();
        
        RLock lock = redissonClient.getLock("watchdog:" + taskName);
        
        try {
            /**
             * 注意：这里没有指定 leaseTime（设为 -1）
             * Redisson 会自动启用看门狗机制
             * 锁的初始有效期为 30 秒，看门狗会每 10 秒续期一次
             */
            boolean locked = lock.tryLock(3, -1, TimeUnit.SECONDS);
            
            if (locked) {
                try {
                    System.out.println("【看门狗】任务 " + taskName + " 开始执行，预计耗时 " + executeTime + " 秒");
                    System.out.println("【看门狗】看门狗已启动，会自动续期锁的有效期");
                    
                    // 模拟长时间任务
                    Thread.sleep(executeTime * 1000L);
                    
                    result.put("success", true);
                    result.put("message", "任务执行完成");
                    result.put("taskName", taskName);
                    result.put("executeTime", executeTime + " 秒");
                    result.put("watchdog", "已启用");
                    result.put("feature", "看门狗自动续期，业务执行期间锁不会过期");
                    
                    System.out.println("【看门狗】任务 " + taskName + " 执行完成");
                    
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                        System.out.println("【看门狗】锁已释放");
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "获取锁失败");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.put("success", false);
            result.put("message", "操作被中断");
        }
        
        return result;
    }

    /**
     * 【Redisson 演示】获取锁信息
     * 
     * 用于查看锁的状态信息
     * 
     * @param lockKey 锁的 key
     * @return 锁信息
     */
    @GetMapping("/lock-info")
    public Map<String, Object> getLockInfo(@RequestParam String lockKey) {
        Map<String, Object> result = new HashMap<>();
        
        RLock lock = redissonClient.getLock(lockKey);
        
        result.put("lockKey", lockKey);
        result.put("isLocked", lock.isLocked());  // 是否被锁定
        result.put("isHeldByCurrentThread", lock.isHeldByCurrentThread());  // 当前线程是否持有锁
        result.put("remainTimeToLive", lock.remainTimeToLive());  // 锁的剩余存活时间（毫秒）
        
        return result;
    }

    // ==================== 辅助方法 ====================

    /**
     * 模拟获取库存（实际项目中应该从 Redis 或数据库查询）
     */
    private int getMockStock(String productId) {
        // 这里简单模拟，实际应该从 Redis 获取
        // 为了演示效果，返回一个固定值
        return 100;
    }
}
