package com.gym.mapper;

import com.gym.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    
    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    User findById(@Param("id") Long id);
    
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);
    
    @Select("SELECT * FROM sys_user WHERE phone = #{phone}")
    User findByPhone(@Param("phone") String phone);
    
    @Select("<script>" +
            "SELECT * FROM sys_user WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (username LIKE CONCAT('%',#{keyword},'%') OR real_name LIKE CONCAT('%',#{keyword},'%') OR phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='role != null and role != \"\"'>" +
            "AND role = #{role}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "ORDER BY create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<User> findByPage(@Param("keyword") String keyword, @Param("role") String role, 
                           @Param("status") Integer status, @Param("offset") Integer offset, 
                           @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_user WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (username LIKE CONCAT('%',#{keyword},'%') OR real_name LIKE CONCAT('%',#{keyword},'%') OR phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='role != null and role != \"\"'>" +
            "AND role = #{role}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("role") String role, @Param("status") Integer status);
    
    @Insert("INSERT INTO sys_user(username, password, real_name, phone, email, avatar, role, status, create_time) " +
            "VALUES(#{username}, #{password}, #{realName}, #{phone}, #{email}, #{avatar}, #{role}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
    
    @Update("UPDATE sys_user SET real_name = #{realName}, phone = #{phone}, email = #{email}, " +
            "avatar = #{avatar}, status = #{status}, update_time = NOW() WHERE id = #{id}")
    int update(User user);
    
    @Update("UPDATE sys_user SET password = #{password}, update_time = NOW() WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    
    @Update("UPDATE sys_user SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM sys_user WHERE role = #{role}")
    int countByRole(@Param("role") String role);
}
