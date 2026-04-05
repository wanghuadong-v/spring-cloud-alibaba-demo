package org.example.user.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户数据访问层
 * 
 * 继承 MyBatis-Plus 的 BaseMapper，自动获得 CRUD 操作
 * BaseMapper<User>：操作 User 实体
 */
@Mapper
public interface UserRepository extends BaseMapper<User> {
    
    /**
     * 根据用户名查找用户（自定义SQL）
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);
    
    /**
     * 根据邮箱查找用户（自定义SQL）
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    User findByEmail(String email);
    
    /**
     * 查询所有用户（自定义SQL示例）
     */
    @Select("SELECT * FROM users ORDER BY id DESC")
    List<User> selectAllUsers();
}
