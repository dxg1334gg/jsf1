package com.gym.mapper;

import com.gym.entity.Appointment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AppointmentMapper {
    
    @Select("SELECT a.*, m.name as memberName, m.phone as memberPhone, c.name as courseName, " +
            "co.name as coachName, DATE_FORMAT(s.schedule_date, '%Y-%m-%d') as scheduleDate, " +
            "TIME_FORMAT(s.start_time, '%H:%i') as startTime, TIME_FORMAT(s.end_time, '%H:%i') as endTime, " +
            "s.venue FROM gym_appointment a " +
            "LEFT JOIN gym_member m ON a.member_id = m.id " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE a.id = #{id}")
    Appointment findById(@Param("id") Long id);
    
    @Select("SELECT a.*, m.name as memberName, m.phone as memberPhone, c.name as courseName, " +
            "co.name as coachName, DATE_FORMAT(s.schedule_date, '%Y-%m-%d') as scheduleDate, " +
            "TIME_FORMAT(s.start_time, '%H:%i') as startTime, TIME_FORMAT(s.end_time, '%H:%i') as endTime, " +
            "s.venue FROM gym_appointment a " +
            "LEFT JOIN gym_member m ON a.member_id = m.id " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE a.member_id = #{memberId} ORDER BY a.create_time DESC")
    List<Appointment> findByMemberId(@Param("memberId") Long memberId);
    
    @Select("<script>" +
            "SELECT a.*, m.name as memberName, m.phone as memberPhone, c.name as courseName, " +
            "co.name as coachName, DATE_FORMAT(s.schedule_date, '%Y-%m-%d') as scheduleDate, " +
            "TIME_FORMAT(s.start_time, '%H:%i') as startTime, TIME_FORMAT(s.end_time, '%H:%i') as endTime, " +
            "s.venue FROM gym_appointment a " +
            "LEFT JOIN gym_member m ON a.member_id = m.id " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE 1=1 " +
            "<if test='memberId != null'>" +
            "AND a.member_id = #{memberId}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND a.status = #{status}" +
            "</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (m.name LIKE CONCAT('%',#{keyword},'%') OR m.phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "ORDER BY a.create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Appointment> findByPage(@Param("memberId") Long memberId, @Param("status") Integer status, 
                                  @Param("keyword") String keyword, @Param("offset") Integer offset, 
                                  @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_appointment a " +
            "LEFT JOIN gym_member m ON a.member_id = m.id " +
            "WHERE 1=1 " +
            "<if test='memberId != null'>" +
            "AND a.member_id = #{memberId}" +
            "</if>" +
            "<if test='status != null'>" +
            "AND a.status = #{status}" +
            "</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (m.name LIKE CONCAT('%',#{keyword},'%') OR m.phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "</script>")
    int countByPage(@Param("memberId") Long memberId, @Param("status") Integer status, @Param("keyword") String keyword);
    
    @Select("SELECT * FROM gym_appointment WHERE member_id = #{memberId} AND schedule_id = #{scheduleId} AND status != 0")
    Appointment findByMemberAndSchedule(@Param("memberId") Long memberId, @Param("scheduleId") Long scheduleId);
    
    @Insert("INSERT INTO gym_appointment(member_id, schedule_id, appointment_time, status, create_time) " +
            "VALUES(#{memberId}, #{scheduleId}, NOW(), #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Appointment appointment);
    
    @Update("UPDATE gym_appointment SET status = #{status}, sign_time = #{signTime} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("signTime") String signTime);
    
    @Delete("DELETE FROM gym_appointment WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Delete("DELETE FROM gym_appointment WHERE member_id = #{memberId}")
    int deleteByMemberId(@Param("memberId") Long memberId);
    
    @Select("SELECT c.name, COUNT(a.id) as count FROM gym_appointment a " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "WHERE a.status != 0 GROUP BY c.id, c.name ORDER BY count DESC LIMIT 5")
    List<java.util.Map<String, Object>> countByCourseTop5();
    
    @Select("SELECT COUNT(*) FROM gym_appointment WHERE status = #{status}")
    int countByStatus(@Param("status") Integer status);
    
    @Select("<script>" +
            "SELECT a.*, m.name as memberName, m.phone as memberPhone, c.name as courseName, " +
            "co.name as coachName, DATE_FORMAT(s.schedule_date, '%Y-%m-%d') as scheduleDate, " +
            "TIME_FORMAT(s.start_time, '%H:%i') as startTime, TIME_FORMAT(s.end_time, '%H:%i') as endTime, " +
            "s.venue FROM gym_appointment a " +
            "LEFT JOIN gym_member m ON a.member_id = m.id " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN gym_course c ON s.course_id = c.id " +
            "LEFT JOIN gym_coach co ON s.coach_id = co.id " +
            "WHERE a.status != 0 " +
            "<if test='coachId != null'>" +
            "AND s.coach_id = #{coachId} " +
            "</if>" +
            "<if test='date != null and date != \"\"'>" +
            "AND s.schedule_date = #{date} " +
            "</if>" +
            "<if test='checkInStatus != null'>" +
            "AND a.check_in_status = #{checkInStatus} " +
            "</if>" +
            "ORDER BY s.schedule_date DESC, s.start_time" +
            "</script>")
    List<Appointment> findByCoachId(@Param("coachId") Long coachId, @Param("date") String date, 
                                        @Param("checkInStatus") Integer checkInStatus);
    
    @Update("UPDATE gym_appointment SET check_in_status = #{checkInStatus}, check_in_time = #{checkTime} WHERE id = #{id}")
    int updateCheckIn(@Param("id") Long id, @Param("checkInStatus") Integer checkInStatus, @Param("checkTime") String checkTime);
    
    @Select("SELECT COUNT(*) FROM gym_appointment a " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "WHERE a.member_id = #{memberId} AND a.status = 1 " +
            "AND s.schedule_date = #{scheduleDate} " +
            "AND ((s.start_time <= #{startTime} AND s.end_time > #{startTime}) " +
            "OR (s.start_time < #{endTime} AND s.end_time >= #{endTime}) " +
            "OR (s.start_time >= #{startTime} AND s.end_time <= #{endTime}))")
    int countTimeConflict(@Param("memberId") Long memberId, @Param("scheduleDate") String scheduleDate, 
                          @Param("startTime") String startTime, @Param("endTime") String endTime);
    
    @Update("UPDATE gym_appointment a " +
            "JOIN gym_schedule s ON a.schedule_id = s.id " +
            "SET a.status = 3 " +
            "WHERE a.status = 1 " +
            "AND (s.schedule_date < #{date} OR (s.schedule_date = #{date} AND s.end_time <= #{time}))")
    int updateMissedAppointments(@Param("date") String date, @Param("time") String time);
    
    // 统计会员的预约数量
    @Select("SELECT COUNT(*) FROM gym_appointment WHERE member_id = #{memberId} AND status != 0")
    int countByMemberId(@Param("memberId") Long memberId);
    
    // 统计会员的已签到预约数量
    @Select("SELECT COUNT(*) FROM gym_appointment WHERE member_id = #{memberId} AND check_in_status = 1")
    int countCheckedByMemberId(@Param("memberId") Long memberId);
    
    // 统计教练本月的课程数量
    @Select("SELECT COUNT(*) FROM gym_appointment a " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "WHERE s.coach_id = #{coachId} " +
            "AND a.status != 0 " +
            "AND DATE_FORMAT(s.schedule_date, '%Y-%m') = DATE_FORMAT(NOW(), '%Y-%m')")
    int countByCoachIdThisMonth(@Param("coachId") Long coachId);
    
    // 统计教练的学员数量
    @Select("SELECT COUNT(DISTINCT member_id) FROM gym_appointment a " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "WHERE s.coach_id = #{coachId} AND a.status != 0")
    int countStudentsByCoachId(@Param("coachId") Long coachId);
    
    // 统计教练的签到次数
    @Select("SELECT COUNT(*) FROM gym_appointment a " +
            "LEFT JOIN gym_schedule s ON a.schedule_id = s.id " +
            "WHERE s.coach_id = #{coachId} AND a.check_in_status = 1")
    int countCheckedByCoachId(@Param("coachId") Long coachId);
}
