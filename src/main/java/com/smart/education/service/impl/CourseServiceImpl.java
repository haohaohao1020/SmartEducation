package com.smart.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.dto.CourseDTO;
import com.smart.education.dto.CourseQueryDTO;
import com.smart.education.entity.Course;
import com.smart.education.mapper.CourseMapper;
import com.smart.education.service.CourseService;
import com.smart.education.util.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Override
    public Page<Course> searchCourses(CourseQueryDTO queryDTO) {
        int validPageNum = (queryDTO.getPageNum() == null || queryDTO.getPageNum() < 1) ? 1 : queryDTO.getPageNum();
        int validPageSize = (queryDTO.getPageSize() == null || queryDTO.getPageSize() < 1 || queryDTO.getPageSize() > 100) ? 10 : queryDTO.getPageSize();
        Page<Course> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getDeleted, 0)
                .eq(Course::getStatus, 1)
                .eq(Course::getAuditStatus, 1);

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w
                    .like(Course::getCourseName, queryDTO.getKeyword())
                    .or().like(Course::getDescription, queryDTO.getKeyword())
            );
        }
        if (queryDTO.getSubjectCategoryId() != null) {
            wrapper.eq(Course::getSubjectCategoryId, queryDTO.getSubjectCategoryId());
        }
        if (queryDTO.getCourseCategoryId() != null) {
            wrapper.eq(Course::getCourseCategoryId, queryDTO.getCourseCategoryId());
        }

        wrapper.orderByDesc(Course::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Course getCourseDetail(Long id) {
        Course course = this.getById(id);
        if (course == null || course.getDeleted() == 1) {
            throw new IllegalArgumentException("课程不存在");
        }

        Course updateCourse = new Course();
        updateCourse.setId(id);
        updateCourse.setViewCount(course.getViewCount() + 1);
        this.updateById(updateCourse);

        return course;
    }

    @Override
    public void createCourse(CourseDTO courseDTO) {
        Long teacherId = UserContext.getUserId();

        Course course = new Course();
        BeanUtils.copyProperties(courseDTO, course);
        course.setTeacherId(teacherId);
        course.setStatus(0);
        course.setAuditStatus(0);
        course.setViewCount(0);
        course.setEnrollCount(0);
        course.setFavoriteCount(0);

        this.save(course);
    }

    @Override
    public void updateCourse(CourseDTO courseDTO) {
        Long teacherId = UserContext.getUserId();
        Course existCourse = this.getById(courseDTO.getId());

        if (existCourse == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        if (!existCourse.getTeacherId().equals(teacherId)) {
            throw new IllegalArgumentException("无权修改该课程");
        }

        Course course = new Course();
        BeanUtils.copyProperties(courseDTO, course);
        course.setId(courseDTO.getId());
        course.setAuditStatus(0);

        this.updateById(course);
    }

    @Override
    public void deleteCourse(Long id) {
        Long teacherId = UserContext.getUserId();
        Course existCourse = this.getById(id);

        if (existCourse == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        if (!existCourse.getTeacherId().equals(teacherId)) {
            throw new IllegalArgumentException("无权删除该课程");
        }

        this.removeById(id);
    }

    @Override
    public Page<Course> getTeacherCourses(Integer pageNum, Integer pageSize) {
        Long teacherId = UserContext.getUserId();
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<Course> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getTeacherId, teacherId)
                .eq(Course::getDeleted, 0)
                .orderByDesc(Course::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<Course> getCourseIdsByTeacher(Long teacherId) {
        return this.list(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacherId, teacherId)
                .eq(Course::getDeleted, 0)
                .select(Course::getId));
    }
}
