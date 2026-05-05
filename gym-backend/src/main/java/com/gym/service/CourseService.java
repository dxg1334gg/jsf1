package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Course;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface CourseService {
    Result<PageVO<Course>> getPage(PageDTO pageDTO);
    Result<List<Course>> getAll();
    Result<Course> getById(Long id);
    Result<Course> add(Course course);
    Result<Void> update(Course course);
    Result<Void> delete(Long id);
}
