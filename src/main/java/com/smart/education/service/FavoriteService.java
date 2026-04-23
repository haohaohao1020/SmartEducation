package com.smart.education.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.entity.Favorite;

public interface FavoriteService extends IService<Favorite> {
    void toggleFavorite(Long courseId);
    void addFavorite(Long courseId);
    void removeFavorite(Long courseId);
    Page<Favorite> getMyFavorites(Integer pageNum, Integer pageSize);
    boolean isFavorited(Long courseId);
}
