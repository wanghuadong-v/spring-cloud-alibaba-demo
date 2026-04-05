package org.example.order.controller;

import io.seata.spring.annotation.GlobalTransactional;
import org.example.order.entity.Order;
import org.example.order.feign.AccountFeignClient;
import org.example.order.feign.UserFeignClient;
import org.example.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 订单控制器
 * 
 * 演示如何通过 OpenFeign 调用用户服务，并使用数据库存储订单
 */
@RestController
@RequestMapping("/order")
@CrossOrigin(origins = "*")  // 允许跨域访问，方便前端测试
public class OrderController {
    
    /**
     * 注入 Feign 客户端
     * 就像：你有一个内部电话簿，直接按名字就能找到人
     */
    @Autowired
    private UserFeignClient userFeignClient;
    
    /**
     * 注入订单数据访问层，操作数据库
     */
    @Autowired
    private OrderRepository orderRepository;
    
    /**
     * 注入账户服务 Feign 客户端
     * 用于调用 account-service 扣减余额
     */
    @Autowired
    private AccountFeignClient accountFeignClient;
    
    /**
     * 创建订单 - 演示Feign调用，保存到数据库
     * 
     * 流程：
     * 1. 接收创建订单请求
     * 2. 通过Feign调用user-service验证用户是否存在
     * 3. 保存订单到数据库
     * 4. 返回结果
     */
    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Order order) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 通过Feign调用用户服务，获取用户信息
            // 这就像：订单部门打电话给用户部门查询客户信息
            Map<String, Object> userInfo = userFeignClient.getUserById(order.getUserId());
            
            // 2. 检查用户是否存在
            if (userInfo == null || !userInfo.containsKey("username")) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            
            // 3. 设置订单状态和时间
            order.setStatus(0);  // 待支付
            order.setCreateTime(LocalDateTime.now());
            
            // 4. 保存订单到数据库（使用MyBatis-Plus）
            orderRepository.insert(order);
            
            // 5. 返回结果
            result.put("success", true);
            result.put("message", "订单创建成功");
            result.put("order", order);
            result.put("userSource", userInfo.containsKey("note") ? "降级数据" : "正常服务");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "创建订单失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 查询订单详情 - 从数据库查询（使用MyBatis-Plus）
     * 
     * 演示：查询订单时，通过Feign实时获取用户信息
     */
    @GetMapping("/get-by-id")
    public Map<String, Object> getOrderById(@RequestParam Long id) {
        Map<String, Object> result = new HashMap<>();
        
        // 从数据库查询订单（使用MyBatis-Plus）
        Order order = orderRepository.selectById(id);
        if (order == null) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return result;
        }
        
        // 通过Feign获取最新用户信息
        try {
            Map<String, Object> userInfo = userFeignClient.getUserById(order.getUserId());
            
            result.put("success", true);
            result.put("order", order);
            result.put("userInfo", userInfo);
            result.put("userSource", userInfo.containsKey("note") ? "降级数据" : "正常服务");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户信息失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 获取所有订单 - 从数据库查询（使用MyBatis-Plus）
     */
    @GetMapping("/list")
    public List<Order> getAllOrders() {
        return orderRepository.selectList(null);
    }
    
    /**
     * 查询用户的所有订单 - 从数据库查询（使用MyBatis-Plus）
     */
    @GetMapping("/get-by-user")
    public Map<String, Object> getOrdersByUserId(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 获取用户名
        String username = userFeignClient.getUsernameById(userId);
        
        // 2. 从数据库查询该用户的订单（使用自定义SQL）
        List<Order> userOrders = orderRepository.findByUserId(userId);
        
        result.put("userId", userId);
        result.put("username", username);
        result.put("orders", userOrders);
        result.put("orderCount", userOrders.size());
        
        return result;
    }
    
    /**
     * 测试Feign调用 - 获取用户服务信息
     */
    @GetMapping("/test-feign")
    public Map<String, Object> testFeign() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 调用用户服务的service-info接口
            Map<String, String> serviceInfo = userFeignClient.getServiceInfo();
            
            result.put("success", true);
            result.put("message", "Feign调用成功");
            result.put("userServiceInfo", serviceInfo);
            result.put("timestamp", new Date().toString());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Feign调用失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 测试Feign调用 - 获取指定用户信息
     */
    @GetMapping("/test-user")
    public Map<String, Object> testGetUser(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 通过Feign获取用户信息
            Map<String, Object> userInfo = userFeignClient.getUserById(userId);
            String username = userFeignClient.getUsernameById(userId);
            
            result.put("success", true);
            result.put("message", "获取用户信息成功");
            result.put("userInfo", userInfo);
            result.put("usernameOnly", username);
            result.put("isFallback", userInfo.containsKey("note"));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户信息失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 【分布式事务演示】创建订单并扣减余额
     * 
     * 核心流程：
     * 1. 验证用户存在（调用 user-service）
     * 2. 扣减账户余额（调用 account-service）
     * 3. 创建订单（本地数据库）
     * 
     * 分布式事务保证：
     * - 如果步骤2或3失败，步骤2扣减的余额会自动回滚
     * - 使用 @GlobalTransactional 开启 Seata 全局事务
     * 
     * 参数示例：
     * {
     *   "userId": 1,
     *   "productName": "iPhone 15",
     *   "amount": 5999.00
     * }
     */
    @PostMapping("/create-with-dtx")
    @GlobalTransactional(name = "create-order-dtx", rollbackFor = Exception.class)
    public Map<String, Object> createOrderWithDistributedTx(@RequestBody Order order) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 步骤1：验证用户存在
            Map<String, Object> userInfo = userFeignClient.getUserById(order.getUserId());
            if (userInfo == null || !userInfo.containsKey("username")) {
                throw new RuntimeException("用户不存在: " + order.getUserId());
            }
            
            // 步骤2：扣减账户余额（分布式事务参与者）
            Map<String, Object> deductParams = new HashMap<>();
            deductParams.put("userId", order.getUserId());
            deductParams.put("amount", order.getAmount());
            
            Map<String, Object> deductResult = accountFeignClient.deductBalance(deductParams);
            if (!(Boolean) deductResult.getOrDefault("success", false)) {
                throw new RuntimeException("扣减余额失败: " + deductResult.get("message"));
            }
            
            // 步骤3：创建订单（本地数据库操作）
            order.setStatus(0);  // 待支付
            order.setCreateTime(LocalDateTime.now());
            orderRepository.insert(order);
            
            // 模拟异常（用于测试分布式事务回滚）
            // 取消下面这行的注释，可以测试事务回滚
            // if (order.getAmount().compareTo(new BigDecimal("5000")) > 0) {
            //     throw new RuntimeException("模拟异常：订单金额超过5000，触发事务回滚");
            // }
            
            // 返回成功结果
            result.put("success", true);
            result.put("message", "订单创建成功（分布式事务）");
            result.put("order", order);
            result.put("deductInfo", deductResult);
            result.put("userInfo", userInfo);
            
        } catch (Exception e) {
            // 抛出异常触发 Seata 全局事务回滚
            // account-service 扣减的余额会自动回滚
            throw new RuntimeException("创建订单失败，分布式事务将回滚: " + e.getMessage(), e);
        }
        
        return result;
    }
    
    /**
     * 初始化用户账户（用于测试）
     */
    @GetMapping("/init-account")
    public Map<String, Object> initAccount(@RequestParam("userId") String userId,
                                           @RequestParam(defaultValue = "10000") BigDecimal balance) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Object> initResult = accountFeignClient.initAccount(Long.valueOf(userId), balance);
            result.putAll(initResult);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "初始化账户失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 查询账户信息
     */
    @GetMapping("/account-info")
    public Map<String, Object> getAccountInfo(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Object> accountInfo = accountFeignClient.getAccountInfo(userId);
            result.putAll(accountInfo);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询账户失败: " + e.getMessage());
        }
        
        return result;
    }
}
