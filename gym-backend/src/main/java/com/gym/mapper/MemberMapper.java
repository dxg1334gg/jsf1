package com.gym.mapper;

import com.gym.entity.Member;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MemberMapper {
    
    @Select("SELECT m.*, ct.name as cardTypeName, ct.price as cardTypePrice FROM gym_member m " +
            "LEFT JOIN gym_card_type ct ON m.card_type_id = ct.id WHERE m.id = #{id}")
    Member findById(@Param("id") Long id);
    
    @Select("SELECT m.*, ct.name as cardTypeName FROM gym_member m " +
            "LEFT JOIN gym_card_type ct ON m.card_type_id = ct.id WHERE m.user_id = #{userId}")
    Member findByUserId(@Param("userId") Long userId);
    
    @Select("SELECT m.*, ct.name as cardTypeName FROM gym_member m " +
            "LEFT JOIN gym_card_type ct ON m.card_type_id = ct.id WHERE m.member_no = #{memberNo}")
    Member findByMemberNo(@Param("memberNo") String memberNo);
    
    @Select("SELECT m.*, ct.name as cardTypeName FROM gym_member m " +
            "LEFT JOIN gym_card_type ct ON m.card_type_id = ct.id WHERE m.phone = #{phone} LIMIT 1")
    Member findByPhone(@Param("phone") String phone);
    
    @Select("<script>" +
            "SELECT m.*, ct.name as cardTypeName FROM gym_member m " +
            "LEFT JOIN gym_card_type ct ON m.card_type_id = ct.id WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (m.member_no LIKE CONCAT('%',#{keyword},'%') OR m.name LIKE CONCAT('%',#{keyword},'%') OR m.phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND m.status = #{status}" +
            "</if>" +
            "<if test='cardTypeId != null'>" +
            "AND m.card_type_id = #{cardTypeId}" +
            "</if>" +
            "ORDER BY " +
            "<if test='sortField != null and sortField != \"\"'>" +
            "<choose>" +
            "<when test='sortField == \"endDate\"'>m.end_date</when>" +
            "<when test='sortField == \"createTime\"'>m.create_time</when>" +
            "<otherwise>m.create_time</otherwise>" +
            "</choose>" +
            "<if test='sortOrder != null and sortOrder != \"\"'>${sortOrder}</if>" +
            "<if test='sortOrder == null or sortOrder == \"\"'>DESC</if>" +
            "</if>" +
            "<if test='sortField == null or sortField == \"\"'>m.create_time DESC</if>" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Member> findByPage(@Param("keyword") String keyword, @Param("status") Integer status, 
                            @Param("cardTypeId") Long cardTypeId, @Param("offset") Integer offset, 
                            @Param("pageSize") Integer pageSize, @Param("sortField") String sortField,
                            @Param("sortOrder") String sortOrder);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_member m WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (m.member_no LIKE CONCAT('%',#{keyword},'%') OR m.name LIKE CONCAT('%',#{keyword},'%') OR m.phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='status != null'>" +
            "AND m.status = #{status}" +
            "</if>" +
            "<if test='cardTypeId != null'>" +
            "AND m.card_type_id = #{cardTypeId}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("status") Integer status, @Param("cardTypeId") Long cardTypeId);
    
    @Select("SELECT m.*, ct.name as cardTypeName FROM gym_member m " +
            "LEFT JOIN gym_card_type ct ON m.card_type_id = ct.id " +
            "WHERE m.status = 1 ORDER BY m.name")
    List<Member> findAll();
    
    @Insert("INSERT INTO gym_member(user_id, member_no, name, gender, phone, card_type_id, card_no, " +
            "start_date, end_date, status, balance, avatar, create_time) " +
            "VALUES(#{userId}, #{memberNo}, #{name}, #{gender}, #{phone}, #{cardTypeId}, #{cardNo}, " +
            "#{startDate}, #{endDate}, #{status}, #{balance}, #{avatar}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Member member);
    
    @Update("UPDATE gym_member SET name = #{name}, gender = #{gender}, phone = #{phone}, " +
            "card_type_id = #{cardTypeId}, start_date = #{startDate}, end_date = #{endDate}, " +
            "status = #{status}, balance = #{balance}, avatar = #{avatar}, update_time = NOW() WHERE id = #{id}")
    int update(Member member);
    
    @Update("UPDATE gym_member SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM gym_member WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM gym_member")
    int countAll();
    
    @Select("SELECT COUNT(*) FROM gym_member WHERE status = #{status}")
    int countByStatus(@Param("status") Integer status);
    
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count FROM gym_member " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 12 MONTH) GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<java.util.Map<String, Object>> countByMonth();
}
