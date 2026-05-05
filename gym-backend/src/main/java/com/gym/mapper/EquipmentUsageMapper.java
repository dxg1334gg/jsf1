package com.gym.mapper;

import com.gym.entity.EquipmentUsage;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface EquipmentUsageMapper {
    
    @Select("SELECT * FROM gym_equipment_usage WHERE id = #{id}")
    EquipmentUsage findById(@Param("id") Long id);
    
    @Select("<script>" +
            "SELECT * FROM gym_equipment_usage WHERE 1=1 " +
            "<if test='equipmentId != null'>" +
            "AND equipment_id = #{equipmentId}" +
            "</if>" +
            "<if test='userId != null'>" +
            "AND user_id = #{userId}" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND DATE(start_time) &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND DATE(start_time) &lt;= #{endDate}" +
            "</if>" +
            "ORDER BY start_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<EquipmentUsage> findByPage(@Param("equipmentId") Long equipmentId, @Param("userId") Long userId,
                                   @Param("startDate") String startDate, @Param("endDate") String endDate,
                                   @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_equipment_usage WHERE 1=1 " +
            "<if test='equipmentId != null'>" +
            "AND equipment_id = #{equipmentId}" +
            "</if>" +
            "<if test='userId != null'>" +
            "AND user_id = #{userId}" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND DATE(start_time) &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND DATE(start_time) &lt;= #{endDate}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("equipmentId") Long equipmentId, @Param("userId") Long userId,
                    @Param("startDate") String startDate, @Param("endDate") String endDate);
    
    @Insert("INSERT INTO gym_equipment_usage(equipment_id, user_id, username, equipment_name, start_time, end_time, duration, remarks, create_time) " +
            "VALUES(#{equipmentId}, #{userId}, #{username}, #{equipmentName}, #{startTime}, #{endTime}, #{duration}, #{remarks}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EquipmentUsage equipmentUsage);
    
    @Select("SELECT * FROM gym_equipment_usage WHERE equipment_id = #{equipmentId} AND user_id = #{userId} AND end_time IS NULL")
    EquipmentUsage findActiveUsage(@Param("equipmentId") Long equipmentId, @Param("userId") Long userId);
    
    @Update("UPDATE gym_equipment_usage SET end_time = #{endTime}, duration = #{duration}, remarks = #{remarks} WHERE id = #{id}")
    int update(EquipmentUsage equipmentUsage);
}
