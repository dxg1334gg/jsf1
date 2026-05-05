package com.gym.mapper;

import com.gym.entity.Schedule;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ScheduleMapper {
    
    @Select("SELECT s.*, c.name as courseName, co.name as coachName, co.photo as coachPhoto " +
            "FROM gym_schedule s " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE s.id = #{id}")
    Schedule findById(@Param("id") Long id);
    
    @Select("SELECT s.*, c.name as courseName, co.name as coachName, co.photo as coachPhoto " +
            "FROM gym_schedule s " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE s.status = 1 AND s.schedule_date >= CURDATE() " +
            "ORDER BY s.schedule_date, s.start_time")
    List<Schedule> findAvailable();
    
    @Select("<script>" +
            "SELECT s.*, c.name as courseName, co.name as coachName, co.photo as coachPhoto " +
            "FROM gym_schedule s " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND c.name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='coachId != null'>" +
            "AND s.coach_id = #{coachId}" +
            "</if>" +
            "<if test='courseId != null'>" +
            "AND s.course_id = #{courseId}" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND s.schedule_date &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND s.schedule_date &lt;= #{endDate}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND s.status = #{status}" +
            "</if>" +
            "ORDER BY s.schedule_date DESC, s.start_time" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Schedule> findByPage(@Param("keyword") String keyword, @Param("coachId") Long coachId, 
                              @Param("courseId") Long courseId, @Param("startDate") String startDate, 
                              @Param("endDate") String endDate, @Param("status") Integer status,
                              @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_schedule s " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND c.name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='coachId != null'>" +
            "AND s.coach_id = #{coachId}" +
            "</if>" +
            "<if test='courseId != null'>" +
            "AND s.course_id = #{courseId}" +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND s.schedule_date &gt;= #{startDate}" +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND s.schedule_date &lt;= #{endDate}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND s.status = #{status}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("coachId") Long coachId, 
                    @Param("courseId") Long courseId, @Param("startDate") String startDate, 
                    @Param("endDate") String endDate, @Param("status") Integer status);
    
    @Insert("INSERT INTO gym_schedule(course_id, coach_id, schedule_date, start_time, end_time, " +
            "venue, max_people, current_people, status, create_time) " +
            "VALUES(#{courseId}, #{coachId}, #{scheduleDate}, #{startTime}, #{endTime}, " +
            "#{venue}, #{maxPeople}, #{currentPeople}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Schedule schedule);
    
    @Update("UPDATE gym_schedule SET course_id = #{courseId}, coach_id = #{coachId}, " +
            "schedule_date = #{scheduleDate}, start_time = #{startTime}, end_time = #{endTime}, " +
            "venue = #{venue}, max_people = #{maxPeople}, status = #{status} WHERE id = #{id}")
    int update(Schedule schedule);
    
    @Update("UPDATE gym_schedule SET current_people = current_people + 1 WHERE id = #{id} AND current_people < max_people")
    int increaseCurrentPeople(@Param("id") Long id);
    
    @Update("UPDATE gym_schedule SET current_people = current_people - 1 WHERE id = #{id} AND current_people > 0")
    int decreaseCurrentPeople(@Param("id") Long id);
    
    @Update("UPDATE gym_schedule SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Select("<script>" +
            "SELECT s.*, c.name as courseName, co.name as coachName, co.photo as coachPhoto " +
            "FROM gym_schedule s " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE s.coach_id = #{coachId} " +
            "<if test='date != null and date != \"\"'>" +
            "AND s.schedule_date = #{date}" +
            "</if>" +
            "ORDER BY s.schedule_date DESC, s.start_time" +
            "</script>")
    List<Schedule> findByCoachId(@Param("coachId") Long coachId, @Param("date") String date);
    
    @Delete("DELETE FROM gym_schedule WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM gym_schedule WHERE coach_id = #{coachId} AND status = 1 AND schedule_date >= CURDATE()")
    int countFutureByCoachId(@Param("coachId") Long coachId);
    
    @Select("SELECT COUNT(*) FROM gym_schedule " +
            "WHERE coach_id = #{coachId} AND status = 1 AND schedule_date = #{scheduleDate} " +
            "AND id != #{excludeId} " +
            "AND ((start_time <= #{startTime} AND end_time > #{startTime}) " +
            "OR (start_time < #{endTime} AND end_time >= #{endTime}) " +
            "OR (start_time >= #{startTime} AND end_time <= #{endTime}))")
    int countCoachTimeConflict(@Param("coachId") Long coachId, @Param("scheduleDate") String scheduleDate,
                               @Param("startTime") String startTime, @Param("endTime") String endTime,
                               @Param("excludeId") Long excludeId);
    
    @Update("UPDATE gym_schedule SET status = 2 WHERE status = 1 AND schedule_date < #{date}")
    int updateExpiredStatus(@Param("date") String date);
}
