package com.gym.mapper;

import com.gym.entity.Equipment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface EquipmentMapper {
    
    @Select("SELECT * FROM gym_equipment WHERE id = #{id}")
    Equipment findById(@Param("id") Long id);
    
    @Select("<script>" +
            "SELECT * FROM gym_equipment WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (name LIKE CONCAT('%',#{keyword},'%') OR model LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "<if test='category != null and category != \"\"'>" +
            "AND category = #{category}" +
            "</if>" +
            "ORDER BY create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Equipment> findByPage(@Param("keyword") String keyword, @Param("status") Integer status, @Param("category") String category,
                               @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_equipment WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (name LIKE CONCAT('%',#{keyword},'%') OR model LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "<if test='category != null and category != \"\"'>" +
            "AND category = #{category}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("status") Integer status, @Param("category") String category);
    
    @Insert("INSERT INTO gym_equipment(name, model, purchase_date, price, status, image, remark, category, usage_guide, create_time) " +
            "VALUES(#{name}, #{model}, #{purchaseDate}, #{price}, #{status}, #{image}, #{remark}, #{category}, #{usageGuide}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Equipment equipment);
    
    @Update("UPDATE gym_equipment SET name = #{name}, model = #{model}, purchase_date = #{purchaseDate}, " +
            "price = #{price}, status = #{status}, image = #{image}, remark = #{remark}, category = #{category}, usage_guide = #{usageGuide}, update_time = NOW() WHERE id = #{id}")
    int update(Equipment equipment);
    
    @Update("UPDATE gym_equipment SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM gym_equipment WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT status, COUNT(*) as count FROM gym_equipment GROUP BY status")
    List<java.util.Map<String, Object>> countByStatus();
    
    @Select("SELECT * FROM gym_equipment ORDER BY create_time DESC")
    List<Equipment> findAll();
    
    // 暂时注释掉分类查询，避免依赖category字段
    // @Select("SELECT DISTINCT category FROM gym_equipment WHERE category IS NOT NULL AND category != '' ORDER BY category")
    // List<String> findAllCategories();
    
    // 临时返回空列表
    default List<String> findAllCategories() {
        return new java.util.ArrayList<>();
    }
}
