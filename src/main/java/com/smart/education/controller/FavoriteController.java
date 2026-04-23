package com.smart.education.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.education.common.Result;
import com.smart.education.entity.Favorite;
import com.smart.education.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping("/toggle/{courseId}")
    public Result<Boolean> toggleFavorite(@PathVariable Long courseId) {
        favoriteService.toggleFavorite(courseId);
        boolean isFavorited = favoriteService.isFavorited(courseId);
        return Result.success(isFavorited ? "收藏成功" : "取消收藏成功", isFavorited);
    }

    @PostMapping("/add/{courseId}")
    public Result<Void> addFavorite(@PathVariable Long courseId) {
        favoriteService.addFavorite(courseId);
        return Result.success("收藏成功", null);
    }

    @PostMapping("/remove/{courseId}")
    public Result<Void> removeFavorite(@PathVariable Long courseId) {
        favoriteService.removeFavorite(courseId);
        return Result.success("取消收藏成功", null);
    }

    @GetMapping("/my")
    public Result<Page<Favorite>> getMyFavorites(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Favorite> page = favoriteService.getMyFavorites(pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/check/{courseId}")
    public Result<Boolean> checkFavorite(@PathVariable Long courseId) {
        boolean isFavorited = favoriteService.isFavorited(courseId);
        return Result.success(isFavorited);
    }
}
