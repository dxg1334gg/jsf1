package com.gym.mapper;

import com.gym.entity.Course;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CourseMapper {
    
    @Select("SELECT * FROM gym_course WHERE id = #{id}")
    Course findById(@Param("id") Long id);
    
    @Select("SELECT * FROM gym_course WHERE status = 1 ORDER BY create_time DESC")
    List<Course> findAll();
    
    @Select("<script>" +
            "SELECT * FROM gym_course WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "ORDER BY create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Course> findByPage(@Param("keyword") String keyword, @Param("status") Integer status,
                            @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_course WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("status") Integer status);
    
    @Insert("INSERT INTO gym_course(name, description, duration, max_people, image, status, create_time) " +
            "VALUES(#{name}, #{description}, #{duration}, #{maxPeople}, #{image}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course course);
    
    @Update("UPDATE gym_course SET name = #{name}, description = #{description}, duration = #{duration}, " +
            "max_people = #{maxPeople}, image = #{image}, status = #{status}, update_time = NOW() WHERE id = #{id}")
    int update(Course course);
    
    @Delete("DELETE FROM gym_course WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT c.name, COUNT(s.id) as count FROM gym_course c " +
            "LEFT JOIN gym_schedule s ON c.id = s.course_id GROUP BY c.id, c.name")
    List<java.util.Map<String, Object>> countBySchedule();
}
