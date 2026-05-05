package com.gym.mapper;

import com.gym.entity.Coach;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CoachMapper {
    
    @Select("SELECT * FROM gym_coach WHERE id = #{id}")
    Coach findById(@Param("id") Long id);
    
    @Select("SELECT * FROM gym_coach WHERE user_id = #{userId}")
    Coach findByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM gym_coach WHERE status = 1 ORDER BY create_time DESC")
    List<Coach> findAll();
    
    @Select("<script>" +
            "SELECT * FROM gym_coach WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (name LIKE CONCAT('%',#{keyword},'%') OR phone LIKE CONCAT('%',#{keyword},'%') OR specialty LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "ORDER BY create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Coach> findByPage(@Param("keyword") String keyword, @Param("status") Integer status,
                           @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_coach WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (name LIKE CONCAT('%',#{keyword},'%') OR phone LIKE CONCAT('%',#{keyword},'%') OR specialty LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("status") Integer status);
    
    @Insert("INSERT INTO gym_coach(user_id, name, gender, phone, specialty, introduction, photo, status, create_time) " +
            "VALUES(#{userId}, #{name}, #{gender}, #{phone}, #{specialty}, #{introduction}, #{photo}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Coach coach);
    
    @Update("UPDATE gym_coach SET name = #{name}, gender = #{gender}, phone = #{phone}, " +
            "specialty = #{specialty}, introduction = #{introduction}, photo = #{photo}, " +
            "status = #{status}, update_time = NOW() WHERE id = #{id}")
    int update(Coach coach);
    
    @Delete("DELETE FROM gym_coach WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Update("UPDATE gym_coach SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Select("SELECT COUNT(*) FROM gym_coach WHERE status = 1")
    int countActive();
    
    @Select("SELECT c.name, COUNT(s.id) as count FROM gym_coach c " +
            "LEFT JOIN gym_schedule s ON c.id = s.coach_id GROUP BY c.id, c.name")
    List<java.util.Map<String, Object>> countBySchedule();
}
