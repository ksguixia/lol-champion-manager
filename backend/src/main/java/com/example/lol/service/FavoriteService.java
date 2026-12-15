package com.example.lol.service;

import com.example.lol.dto.champion.ChampionSummary;
import com.example.lol.entity.Champion;
import com.example.lol.entity.Favorite;
import com.example.lol.entity.User;
import com.example.lol.exception.ApiException;
import com.example.lol.repository.ChampionRepository;
import com.example.lol.repository.FavoriteRepository;
import com.example.lol.security.CurrentUserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ChampionRepository championRepository;
    private final CurrentUserService currentUserService;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            ChampionRepository championRepository,
            CurrentUserService currentUserService) {
        this.favoriteRepository = favoriteRepository;
        this.championRepository = championRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<ChampionSummary> list() {
        User user = currentUserService.requireUser();
        return favoriteRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(Favorite::getChampion)
                .map(ChampionSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> championIds() {
        User user = currentUserService.requireUser();
        return favoriteRepository.findChampionIdsByUserId(user.getId());
    }

    @Transactional
    public void add(Long championId) {
        User user = currentUserService.requireUser();
        Champion champion = championRepository.findById(championId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "英雄不存在"));
        if (favoriteRepository.existsByUserIdAndChampionId(user.getId(), championId)) {
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setChampion(champion);
        favoriteRepository.save(favorite);
    }

    @Transactional
    public boolean remove(Long championId) {
        User user = currentUserService.requireUser();
        return favoriteRepository.deleteByUserIdAndChampionId(user.getId(), championId) > 0;
    }
}
