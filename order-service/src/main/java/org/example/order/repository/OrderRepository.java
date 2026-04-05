package org.example.order.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单数据访问层
 * 
 * 继承 MyBatis-Plus 的 BaseMapper，自动获得 CRUD 操作
 * BaseMapper<Order>：操作 Order 实体
 */
@Mapper
public interface OrderRepository extends BaseMapper<Order> {
    
    /**
     * 根据用户ID查询订单列表（自定义SQL）
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Order> findByUserId(Long userId);
    
    /**
     * 根据订单状态查询（自定义SQL）
     */
    @Select("SELECT * FROM orders WHERE status = #{status}")
    List<Order> findByStatus(Integer status);
}
