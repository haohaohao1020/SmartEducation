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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Autowired
    private CourseService courseService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleFavorite(Long courseId) {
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

        if (isFavorited(courseId)) {
            throw new IllegalArgumentException("已收藏过该课程");
        }

        Course course = courseService.getById(courseId);
        if (course == null || course.getDeleted() == 1) {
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
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long courseId) {
        Long studentId = UserContext.getUserId();

        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getStudentId, studentId)
                .eq(Favorite::getCourseId, courseId)
                .eq(Favorite::getDeleted, 0);

        Favorite favorite = this.getOne(wrapper);
        if (favorite == null) {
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
    }

    @Override
    public Page<Favorite> getMyFavorites(Integer pageNum, Integer pageSize) {
        Long studentId = UserContext.getUserId();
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
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getStudentId, studentId)
                .eq(Favorite::getCourseId, courseId)
                .eq(Favorite::getDeleted, 0);
        return this.count(wrapper) > 0;
    }
}
