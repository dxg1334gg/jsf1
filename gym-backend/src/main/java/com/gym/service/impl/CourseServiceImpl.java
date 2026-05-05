package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.Course;
import com.gym.mapper.CourseMapper;
import com.gym.service.CourseService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Override
    public Result<PageVO<Course>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Course> list = courseMapper.findByPage(pageDTO.getKeyword(), pageDTO.getStatus(), 
                offset, pageDTO.getPageSize());
        int total = courseMapper.countByPage(pageDTO.getKeyword(), pageDTO.getStatus());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<List<Course>> getAll() {
        List<Course> list = courseMapper.findAll();
        return Result.success(list);
    }
    
    @Override
    public Result<Course> getById(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        return Result.success(course);
    }
    
    @Override
    public Result<Course> add(Course course) {
        course.setStatus(1);
        courseMapper.insert(course);
        return Result.success(course);
    }
    
    @Override
    public Result<Void> update(Course course) {
        Course exist = courseMapper.findById(course.getId());
        if (exist == null) {
            return Result.error("课程不存在");
        }
        courseMapper.update(course);
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        courseMapper.deleteById(id);
        return Result.success();
    }
}
