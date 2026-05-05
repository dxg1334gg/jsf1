package com.gym.mapper;

import com.gym.entity.Payment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PaymentMapper {
    
    @Select("SELECT p.*, m.name as memberName, u.real_name as operatorName FROM gym_payment p " +
            "LEFT JOIN gym_member m ON p.member_id = m.id " +
            "LEFT JOIN sys_user u ON p.operator_id = u.id WHERE p.id = #{id}")
    Payment findById(@Param("id") Long id);
    
    @Select("<script>" +
            "SELECT p.*, m.name as memberName, u.real_name as operatorName FROM gym_payment p " +
            "LEFT JOIN gym_member m ON p.member_id = m.id " +
            "LEFT JOIN sys_user u ON p.operator_id = u.id WHERE 1=1 " +
            "<if test='memberId != null'>" +
            "AND p.member_id = #{memberId}" +
            "</if>" +
            "<if test='type != null and type != \"\"'>" +
            "AND p.type = #{type}" +
            "</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND m.name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND DATE(p.create_time) &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND DATE(p.create_time) &lt;= #{endDate}" +
            "</if>" +
            "ORDER BY p.create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Payment> findByPage(@Param("memberId") Long memberId, @Param("type") String type,
                              @Param("keyword") String keyword, @Param("startDate") String startDate,
                              @Param("endDate") String endDate, @Param("offset") Integer offset, 
                              @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_payment p " +
            "LEFT JOIN gym_member m ON p.member_id = m.id WHERE 1=1 " +
            "<if test='memberId != null'>" +
            "AND p.member_id = #{memberId}" +
            "</if>" +
            "<if test='type != null and type != \"\"'>" +
            "AND p.type = #{type}" +
            "</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND m.name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND DATE(p.create_time) &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND DATE(p.create_time) &lt;= #{endDate}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("memberId") Long memberId, @Param("type") String type,
                    @Param("keyword") String keyword, @Param("startDate") String startDate,
                    @Param("endDate") String endDate);
    
    @Insert("INSERT INTO gym_payment(member_id, type, amount, payment_method, description, operator_id, create_time) " +
            "VALUES(#{memberId}, #{type}, #{amount}, #{paymentMethod}, #{description}, #{operatorId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Payment payment);
    
    @Delete("DELETE FROM gym_payment WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT SUM(amount) as total FROM gym_payment WHERE type = #{type}")
    java.math.BigDecimal sumByType(@Param("type") String type);
    
    @Select("SELECT SUM(amount) as total FROM gym_payment WHERE DATE(create_time) = CURDATE()")
    java.math.BigDecimal sumToday();
    
    @Select("SELECT SUM(amount) as total FROM gym_payment WHERE YEAR(create_time) = YEAR(NOW()) AND MONTH(create_time) = MONTH(NOW())")
    java.math.BigDecimal sumThisMonth();
    
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, SUM(amount) as total FROM gym_payment " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 12 MONTH) GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<java.util.Map<String, Object>> sumByMonth();
    
    @Select("SELECT type, SUM(amount) as total FROM gym_payment GROUP BY type")
    List<java.util.Map<String, Object>> sumByTypeGroup();
    
    @Select("SELECT p.*, m.name as memberName, u.real_name as operatorName FROM gym_payment p " +
            "LEFT JOIN gym_member m ON p.member_id = m.id " +
            "LEFT JOIN sys_user u ON p.operator_id = u.id WHERE p.member_id = #{memberId} " +
            "ORDER BY p.create_time DESC")
    List<Payment> findByMemberId(@Param("memberId") Long memberId);
    
    // 统计教练本月的收入
    @Select("SELECT SUM(p.amount) as total FROM gym_payment p " +
            "LEFT JOIN gym_member m ON p.member_id = m.id " +
            "LEFT JOIN gym_appointment a ON a.member_id = m.id " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "WHERE s.coach_id = #{coachId} " +
            "AND p.type = '课程' " +
            "AND DATE_FORMAT(p.create_time, '%Y-%m') = DATE_FORMAT(NOW(), '%Y-%m')")
    java.math.BigDecimal sumByCoachIdThisMonth(@Param("coachId") Long coachId);
}
