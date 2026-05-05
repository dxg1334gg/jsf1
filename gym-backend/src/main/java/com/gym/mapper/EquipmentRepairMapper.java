package com.gym.mapper;

import com.gym.entity.EquipmentRepair;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface EquipmentRepairMapper {
    
    @Select("SELECT er.*, e.name as equipmentName FROM gym_equipment_repair er " +
            "LEFT JOIN gym_equipment e ON er.equipment_id = e.id WHERE er.id = #{id}")
    EquipmentRepair findById(@Param("id") Long id);
    
    @Select("<script>" +
            "SELECT er.id, er.equipment_id, er.fault_desc, er.repair_date, er.cost, er.status, er.remark, er.create_time, e.name as equipmentName FROM gym_equipment_repair er " +
            "LEFT JOIN gym_equipment e ON er.equipment_id = e.id WHERE 1=1 " +
            "<if test='equipmentId != null'>" +
            "AND er.equipment_id = #{equipmentId}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND er.status = #{status}" +
            "</if>" +
            "ORDER BY er.create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<EquipmentRepair> findByPage(@Param("equipmentId") Long equipmentId, @Param("status") Integer status,
                                     @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_equipment_repair er WHERE 1=1 " +
            "<if test='equipmentId != null'>" +
            "AND er.equipment_id = #{equipmentId}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND er.status = #{status}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("equipmentId") Long equipmentId, @Param("status") Integer status);
    
    @Insert("INSERT INTO gym_equipment_repair(equipment_id, fault_desc, repair_date, cost, status, remark, create_time) " +
            "VALUES(#{equipmentId}, #{faultDesc}, #{repairDate}, #{cost}, #{status}, #{remark}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EquipmentRepair repair);
    
    @Update("UPDATE gym_equipment_repair SET fault_desc = #{faultDesc}, repair_date = #{repairDate}, " +
            "cost = #{cost}, status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(EquipmentRepair repair);
    
    @Update("UPDATE gym_equipment_repair SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM gym_equipment_repair WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
