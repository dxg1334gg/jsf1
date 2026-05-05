package com.gym.mapper;

import com.gym.entity.CardType;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CardTypeMapper {
    
    @Select("SELECT * FROM gym_card_type WHERE id = #{id}")
    CardType findById(@Param("id") Long id);
    
    @Select("SELECT * FROM gym_card_type WHERE status = 1 ORDER BY price")
    List<CardType> findAll();
    
    @Select("<script>" +
            "SELECT * FROM gym_card_type WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "ORDER BY create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<CardType> findByPage(@Param("keyword") String keyword, @Param("status") Integer status,
                              @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM gym_card_type WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND name LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status}" +
            "</if>" +
            "</script>")
    int countByPage(@Param("keyword") String keyword, @Param("status") Integer status);
    
    @Insert("INSERT INTO gym_card_type(name, price, duration_days, discount, description, status, create_time) " +
            "VALUES(#{name}, #{price}, #{durationDays}, #{discount}, #{description}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CardType cardType);
    
    @Update("UPDATE gym_card_type SET name = #{name}, price = #{price}, duration_days = #{durationDays}, " +
            "discount = #{discount}, description = #{description}, status = #{status} WHERE id = #{id}")
    int update(CardType cardType);
    
    @Update("UPDATE gym_card_type SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM gym_card_type WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Select("SELECT ct.name, COUNT(m.id) as count FROM gym_card_type ct " +
            "LEFT JOIN gym_member m ON ct.id = m.card_type_id GROUP BY ct.id, ct.name")
    List<java.util.Map<String, Object>> countByType();
}
