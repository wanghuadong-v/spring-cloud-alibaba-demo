package org.example.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类 - 对应数据库表
 * 
 * 使用 MyBatis-Plus 注解映射到 MySQL 数据库表
 */
@TableName("orders")
public class Order {
    
    @TableId(type = IdType.AUTO)  // 自增主键
    private Long id;
    
    private Long userId;
    
    private String productName;
    
    private BigDecimal amount;
    
    private Integer status;  // 0-待支付, 1-已支付, 2-已发货, 3-已完成, 4-已取消
    
    private LocalDateTime createTime;
    
    private LocalDateTime payTime;  // 支付时间
    
    private LocalDateTime cancelTime;  // 取消时间
    
    private String cancelReason;  // 取消原因
    
    // 默认构造函数
    public Order() {
        this.createTime = LocalDateTime.now();
    }
    
    public Order(Long id, Long userId, String productName, BigDecimal amount, Integer status) {
        this.id = id;
        this.userId = userId;
        this.productName = productName;
        this.amount = amount;
        this.status = status;
        this.createTime = LocalDateTime.now();
    }
    
    // Getter 和 Setter
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getPayTime() {
        return payTime;
    }
    
    public void setPayTime(LocalDateTime payTime) {
        this.payTime = payTime;
    }
    
    public LocalDateTime getCancelTime() {
        return cancelTime;
    }
    
    public void setCancelTime(LocalDateTime cancelTime) {
        this.cancelTime = cancelTime;
    }
    
    public String getCancelReason() {
        return cancelReason;
    }
    
    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", userId=" + userId +
                ", productName='" + productName + '\'' +
                ", amount=" + amount +
                ", status=" + status +
                ", createTime=" + createTime +
                ", payTime=" + payTime +
                ", cancelTime=" + cancelTime +
                ", cancelReason='" + cancelReason + '\'' +
                '}';
    }
}
