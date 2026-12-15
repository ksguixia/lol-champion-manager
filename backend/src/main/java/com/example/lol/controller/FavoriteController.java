package com.example.lol.controller;

import com.example.lol.dto.MessageResponse;
import com.example.lol.dto.champion.ChampionSummary;
import com.example.lol.service.FavoriteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@PreAuthorize("isAuthenticated()")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public List<ChampionSummary> list() {
        return favoriteService.list();
    }

    @GetMapping("/ids")
    public List<Long> ids() {
        return favoriteService.championIds();
    }

    @PostMapping("/{championId}")
    public MessageResponse add(@PathVariable Long championId) {
        favoriteService.add(championId);
        return new MessageResponse("收藏成功");
    }

    @DeleteMapping("/{championId}")
    public MessageResponse remove(@PathVariable Long championId) {
        boolean removed = favoriteService.remove(championId);
        return new MessageResponse(removed ? "已取消收藏" : "尚未收藏该英雄");
    }
}
