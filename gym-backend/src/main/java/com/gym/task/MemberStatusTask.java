package com.gym.task;

import com.gym.entity.Member;
import com.gym.mapper.MemberMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class MemberStatusTask {
    
    private static final Logger logger = LoggerFactory.getLogger(MemberStatusTask.class);
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Scheduled(cron = "0 0 0 * * ?")
    public void checkExpiredMembers() {
        logger.info("开始检查会员卡过期状态...");
        
        List<Member> members = memberMapper.findAll();
        LocalDate today = LocalDate.now();
        int count = 0;
        
        for (Member member : members) {
            if (member.getStatus() == 1 && member.getEndDate() != null && member.getEndDate().isBefore(today)) {
                memberMapper.updateStatus(member.getId(), 2);
                count++;
                logger.info("会员 {} 会员卡已过期，状态已更新", member.getName());
            }
        }
        
        logger.info("会员卡过期检查完成，共更新 {} 条记录", count);
    }
}
