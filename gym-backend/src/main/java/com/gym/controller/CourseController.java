package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Course;
import com.gym.service.CourseService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
public class CourseController {
    
    @Autowired
    private CourseService courseService;
    
    @GetMapping("/page")
    public Result<PageVO<Course>> getPage(PageDTO pageDTO) {
        return courseService.getPage(pageDTO);
    }
    
    @GetMapping("/all")
    public Result<List<Course>> getAll() {
        return courseService.getAll();
    }
    
    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return courseService.getById(id);
    }
    
    @PostMapping
    @OperationLog("新增课程")
    public Result<Course> add(@RequestBody Course course) {
        return courseService.add(course);
    }
    
    @PutMapping
    @OperationLog("修改课程")
    public Result<Void> update(@RequestBody Course course) {
        return courseService.update(course);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除课程")
    public Result<Void> delete(@PathVariable Long id) {
        return courseService.delete(id);
    }
}
