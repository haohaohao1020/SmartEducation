package com.smart.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.education.entity.*;
import com.smart.education.mapper.*;
import com.smart.education.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private SubjectCategoryMapper subjectCategoryMapper;

    @Autowired
    private CourseCategoryMapper courseCategoryMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private FileInfoMapper fileInfoMapper;

    @Override
    public Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status) {
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<User> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDeleted, 0)
                .ne(User::getRole, 3);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getRealName, keyword)
            );
        }
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }

    @Override
    public User getUserDetail(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (user.getRole() == 3) {
            throw new IllegalArgumentException("不能修改管理员状态");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(User user) {
        User existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (existUser.getRole() == 3) {
            throw new IllegalArgumentException("不能修改管理员信息");
        }
        user.setPassword(null);
        user.setUsername(null);
        user.setRole(null);
        userMapper.updateById(user);
    }

    @Override
    public Page<Course> getCoursePage(Integer pageNum, Integer pageSize, String keyword, Integer status, Integer auditStatus) {
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<Course> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getDeleted, 0);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Course::getCourseName, keyword)
                    .or().like(Course::getDescription, keyword)
            );
        }
        if (status != null) {
            wrapper.eq(Course::getStatus, status);
        }
        if (auditStatus != null) {
            wrapper.eq(Course::getAuditStatus, auditStatus);
        }

        wrapper.orderByDesc(Course::getCreateTime);
        return courseMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditCourse(Long courseId, Integer auditStatus, String auditRemark) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        course.setAuditStatus(auditStatus);
        course.setAuditRemark(auditRemark);
        courseMapper.updateById(course);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCourseStatus(Long courseId, Integer status) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        course.setStatus(status);
        courseMapper.updateById(course);
    }

    @Override
    public Page<SubjectCategory> getSubjectCategoryPage(Integer pageNum, Integer pageSize) {
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<SubjectCategory> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<SubjectCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubjectCategory::getDeleted, 0)
                .orderByAsc(SubjectCategory::getSort);
        return subjectCategoryMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSubjectCategory(SubjectCategory category) {
        category.setStatus(1);
        subjectCategoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubjectCategory(SubjectCategory category) {
        SubjectCategory exist = subjectCategoryMapper.selectById(category.getId());
        if (exist == null) {
            throw new IllegalArgumentException("分类不存在");
        }
        subjectCategoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSubjectCategory(Long id) {
        Long count = courseCategoryMapper.selectCount(new LambdaQueryWrapper<CourseCategory>()
                .eq(CourseCategory::getSubjectCategoryId, id)
                .eq(CourseCategory::getDeleted, 0));
        if (count > 0) {
            throw new IllegalArgumentException("该学科分类下还有课程分类，无法删除");
        }
        subjectCategoryMapper.deleteById(id);
    }

    @Override
    public Page<CourseCategory> getCourseCategoryPage(Integer pageNum, Integer pageSize, Long subjectCategoryId) {
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<CourseCategory> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<CourseCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseCategory::getDeleted, 0);

        if (subjectCategoryId != null) {
            wrapper.eq(CourseCategory::getSubjectCategoryId, subjectCategoryId);
        }

        wrapper.orderByAsc(CourseCategory::getSort);
        return courseCategoryMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCourseCategory(CourseCategory category) {
        category.setStatus(1);
        courseCategoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCourseCategory(CourseCategory category) {
        CourseCategory exist = courseCategoryMapper.selectById(category.getId());
        if (exist == null) {
            throw new IllegalArgumentException("分类不存在");
        }
        courseCategoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCourseCategory(Long id) {
        Long count = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getCourseCategoryId, id)
                .eq(Course::getDeleted, 0));
        if (count > 0) {
            throw new IllegalArgumentException("该课程分类下还有课程，无法删除");
        }
        courseCategoryMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        Long studentCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, 1)
                .eq(User::getDeleted, 0));
        statistics.put("studentCount", studentCount);

        Long teacherCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, 2)
                .eq(User::getDeleted, 0));
        statistics.put("teacherCount", teacherCount);

        Long courseCount = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, 1)
                .eq(Course::getAuditStatus, 1)
                .eq(Course::getDeleted, 0));
        statistics.put("courseCount", courseCount);

        Long pendingAuditCount = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getAuditStatus, 0)
                .eq(Course::getDeleted, 0));
        statistics.put("pendingAuditCount", pendingAuditCount);

        Long enrollmentCount = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getDeleted, 0));
        statistics.put("enrollmentCount", enrollmentCount);

        Long favoriteCount = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getDeleted, 0));
        statistics.put("favoriteCount", favoriteCount);

        Long imageCount = fileInfoMapper.selectCount(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getFileType, "image")
                .eq(FileInfo::getDeleted, 0));
        statistics.put("imageCount", imageCount);

        Long videoCount = fileInfoMapper.selectCount(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getFileType, "video")
                .eq(FileInfo::getDeleted, 0));
        statistics.put("videoCount", videoCount);

        Long totalViewCount = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .eq(Course::getDeleted, 0)
                        .select(Course::getViewCount))
                .stream()
                .mapToLong(Course::getViewCount)
                .sum();
        statistics.put("totalViewCount", totalViewCount);

        return statistics;
    }
}
