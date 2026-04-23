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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    @Override
    public Page<Course> searchCourses(CourseQueryDTO queryDTO) {
        log.debug("搜索课程 - 关键词: {}, 学科分类: {}, 课程分类: {}",
                queryDTO.getKeyword(), queryDTO.getSubjectCategoryId(), queryDTO.getCourseCategoryId());

        int validPageNum = (queryDTO.getPageNum() == null || queryDTO.getPageNum() < 1) ? 1 : queryDTO.getPageNum();
        int validPageSize = (queryDTO.getPageSize() == null || queryDTO.getPageSize() < 1 || queryDTO.getPageSize() > 100) ? 10 : queryDTO.getPageSize();

        Page<Course> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Course::getDeleted, 0)
                .eq(Course::getStatus, 1)
                .eq(Course::getAuditStatus, 1);

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            log.debug("应用关键词搜索: {}", queryDTO.getKeyword());
            wrapper.and(w -> w
                    .like(Course::getCourseName, queryDTO.getKeyword())
                    .or().like(Course::getDescription, queryDTO.getKeyword())
            );
        }
        if (queryDTO.getSubjectCategoryId() != null) {
            log.debug("应用学科分类过滤: {}", queryDTO.getSubjectCategoryId());
            wrapper.eq(Course::getSubjectCategoryId, queryDTO.getSubjectCategoryId());
        }
        if (queryDTO.getCourseCategoryId() != null) {
            log.debug("应用课程分类过滤: {}", queryDTO.getCourseCategoryId());
            wrapper.eq(Course::getCourseCategoryId, queryDTO.getCourseCategoryId());
        }

        wrapper.orderByDesc(Course::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Course getCourseDetail(Long id) {
        log.debug("获取课程详情 - 课程ID: {}", id);

        Course course = this.getById(id);
        if (course == null || course.getDeleted() == 1) {
            log.warn("获取课程详情失败 - 课程不存在: {}", id);
            throw new IllegalArgumentException("课程不存在");
        }

        Course updateCourse = new Course();
        updateCourse.setId(id);
        updateCourse.setViewCount(course.getViewCount() + 1);
        this.updateById(updateCourse);

        log.debug("课程详情获取成功 - 课程名称: {}, 浏览次数已更新为: {}",
                course.getCourseName(), course.getViewCount() + 1);
        return course;
    }

    @Override
    public void createCourse(CourseDTO courseDTO) {
        Long teacherId = UserContext.getUserId();
        log.info("教师创建课程 - 教师ID: {}, 课程名称: {}", teacherId, courseDTO.getCourseName());

        Course course = new Course();
        BeanUtils.copyProperties(courseDTO, course);
        course.setTeacherId(teacherId);
        course.setStatus(0);
        course.setAuditStatus(0);
        course.setViewCount(0);
        course.setEnrollCount(0);
        course.setFavoriteCount(0);

        this.save(course);

        log.info("课程创建成功 - 课程ID: {}, 教师ID: {}, 待审核状态", course.getId(), teacherId);
    }

    @Override
    public void updateCourse(CourseDTO courseDTO) {
        Long teacherId = UserContext.getUserId();
        log.info("教师更新课程 - 教师ID: {}, 课程ID: {}", teacherId, courseDTO.getId());

        Course existCourse = this.getById(courseDTO.getId());

        if (existCourse == null) {
            log.warn("更新课程失败 - 课程不存在: {}", courseDTO.getId());
            throw new IllegalArgumentException("课程不存在");
        }
        if (!existCourse.getTeacherId().equals(teacherId)) {
            log.warn("更新课程失败 - 教师 {} 无权修改课程 {}", teacherId, courseDTO.getId());
            throw new IllegalArgumentException("无权修改该课程");
        }

        Course course = new Course();
        BeanUtils.copyProperties(courseDTO, course);
        course.setId(courseDTO.getId());
        course.setAuditStatus(0);

        this.updateById(course);

        log.info("课程更新成功 - 课程ID: {}, 重新进入待审核状态", courseDTO.getId());
    }

    @Override
    public void deleteCourse(Long id) {
        Long teacherId = UserContext.getUserId();
        log.info("教师删除课程 - 教师ID: {}, 课程ID: {}", teacherId, id);

        Course existCourse = this.getById(id);

        if (existCourse == null) {
            log.warn("删除课程失败 - 课程不存在: {}", id);
            throw new IllegalArgumentException("课程不存在");
        }
        if (!existCourse.getTeacherId().equals(teacherId)) {
            log.warn("删除课程失败 - 教师 {} 无权删除课程 {}", teacherId, id);
            throw new IllegalArgumentException("无权删除该课程");
        }

        this.removeById(id);
        log.info("课程删除成功 - 课程ID: {}", id);
    }

    @Override
    public Page<Course> getTeacherCourses(Integer pageNum, Integer pageSize) {
        Long teacherId = UserContext.getUserId();
        log.debug("获取教师课程列表 - 教师ID: {}, 页码: {}, 每页数量: {}", teacherId, pageNum, pageSize);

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
        log.debug("获取教师所有课程ID - 教师ID: {}", teacherId);
        return this.list(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacherId, teacherId)
                .eq(Course::getDeleted, 0)
                .select(Course::getId));
    }
}
