package org.example.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.account.entity.Account;

import java.math.BigDecimal;

/**
 * 账户数据访问层
 * 
 * 继承 MyBatis-Plus 的 BaseMapper，自动获得 CRUD 操作
 * 同时提供自定义 SQL 方法用于扣减余额
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {
    
    /**
     * 根据用户ID查询账户
     */
    @Select("SELECT * FROM account WHERE user_id = #{userId}")
    Account selectByUserId(@Param("userId") Long userId);
    
    /**
     * 扣减余额 - 用于分布式事务
     * 
     * 使用乐观锁防止超扣：
     * WHERE balance >= #{amount} 确保余额充足
     * 
     * @param userId 用户ID
     * @param amount 扣减金额
     * @return 影响行数，0表示扣减失败（余额不足）
     */
    @Update("UPDATE account SET balance = balance - #{amount}, update_time = NOW() " +
            "WHERE user_id = #{userId} AND balance >= #{amount}")
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    /**
     * 增加余额
     */
    @Update("UPDATE account SET balance = balance + #{amount}, update_time = NOW() " +
            "WHERE user_id = #{userId}")
    int addBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
