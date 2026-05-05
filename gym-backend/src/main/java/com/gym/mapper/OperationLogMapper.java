package com.gym.mapper;

import com.gym.entity.OperationLog;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface OperationLogMapper {
    
    @Select("SELECT * FROM sys_operation_log WHERE id = #{id}")
    OperationLog findById(@Param("id") Long id);
    
    @Select("<script>" +
            "SELECT * FROM sys_operation_log WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (username LIKE CONCAT('%',#{keyword},'%') OR operation LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND DATE(create_time) &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND DATE(create_time) &lt;= #{endDate}" +
            "</if>" +
            "ORDER BY create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<OperationLog> findByPage(@Param("keyword") String keyword, @Param("status") Integer status,
                                   @Param("startDate") String startDate, @Param("endDate") String endDate,
                                   @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_operation_log WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (username LIKE CONCAT('%',#{keyword},'%') OR operation LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND DATE(create_time) &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND DATE(create_time) &lt;= #{endDate}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("status") Integer status,
                    @Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Insert("INSERT INTO sys_operation_log(user_id, username, operation, method, params, ip, status, error_msg, create_time) " +
            "VALUES(#{userId}, #{username}, #{operation}, #{method}, #{params}, #{ip}, #{status}, #{errorMsg}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OperationLog log);
    
    @Delete("DELETE FROM sys_operation_log WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
