package com.smart.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.entity.Course;
import com.smart.education.entity.Favorite;
import com.smart.education.mapper.FavoriteMapper;
import com.smart.education.service.CourseService;
import com.smart.education.service.FavoriteService;
import com.smart.education.util.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteServiceImpl.class);

    @Autowired
    private CourseService courseService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleFavorite(Long courseId) {
        Long studentId = UserContext.getUserId();
        log.info("切换收藏状态 - 学生ID: {}, 课程ID: {}", studentId, courseId);

        if (isFavorited(courseId)) {
            removeFavorite(courseId);
        } else {
            addFavorite(courseId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFavorite(Long courseId) {
        Long studentId = UserContext.getUserId();
        log.info("学生收藏课程 - 学生ID: {}, 课程ID: {}", studentId, courseId);

        if (isFavorited(courseId)) {
            log.warn("收藏失败 - 重复收藏 - 学生ID: {}, 课程ID: {}", studentId, courseId);
            throw new IllegalArgumentException("已收藏过该课程");
        }

        Course course = courseService.getById(courseId);
        if (course == null || course.getDeleted() == 1) {
            log.warn("收藏失败 - 课程不存在 - 学生ID: {}, 课程ID: {}", studentId, courseId);
            throw new IllegalArgumentException("课程不存在");
        }

        Favorite favorite = new Favorite();
        favorite.setStudentId(studentId);
        favorite.setCourseId(courseId);
        this.save(favorite);

        Course updateCourse = new Course();
        updateCourse.setId(courseId);
        updateCourse.setFavoriteCount(course.getFavoriteCount() + 1);
        courseService.updateById(updateCourse);

        log.info("收藏成功 - 学生ID: {}, 课程ID: {}, 收藏记录ID: {}", studentId, courseId, favorite.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long courseId) {
        Long studentId = UserContext.getUserId();
        log.info("学生取消收藏 - 学生ID: {}, 课程ID: {}", studentId, courseId);

        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getStudentId, studentId)
                .eq(Favorite::getCourseId, courseId)
                .eq(Favorite::getDeleted, 0);

        Favorite favorite = this.getOne(wrapper);
        if (favorite == null) {
            log.debug("取消收藏 - 未找到收藏记录 - 学生ID: {}, 课程ID: {}", studentId, courseId);
            return;
        }

        this.removeById(favorite.getId());

        Course course = courseService.getById(courseId);
        if (course != null) {
            Course updateCourse = new Course();
            updateCourse.setId(courseId);
            updateCourse.setFavoriteCount(Math.max(0, course.getFavoriteCount() - 1));
            courseService.updateById(updateCourse);
        }

        log.info("取消收藏成功 - 学生ID: {}, 课程ID: {}", studentId, courseId);
    }

    @Override
    public Page<Favorite> getMyFavorites(Integer pageNum, Integer pageSize) {
        Long studentId = UserContext.getUserId();
        log.debug("获取我的收藏列表 - 学生ID: {}, 页码: {}, 每页数量: {}", studentId, pageNum, pageSize);

        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

        Page<Favorite> page = new Page<>(validPageNum, validPageSize);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getStudentId, studentId)
                .eq(Favorite::getDeleted, 0)
                .orderByDesc(Favorite::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public boolean isFavorited(Long courseId) {
        Long studentId = UserContext.getUserId();
        log.debug("检查收藏状态 - 学生ID: {}, 课程ID: {}", studentId, courseId);

        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getStudentId, studentId)
                .eq(Favorite::getCourseId, courseId)
                .eq(Favorite::getDeleted, 0);
        return this.count(wrapper) > 0;
    }
}
