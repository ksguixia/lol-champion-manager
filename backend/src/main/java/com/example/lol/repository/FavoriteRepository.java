package com.example.lol.repository;

import com.example.lol.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Favorite> findByUserIdAndChampionId(Long userId, Long championId);

    boolean existsByUserIdAndChampionId(Long userId, Long championId);

    long deleteByUserIdAndChampionId(Long userId, Long championId);

    void deleteByChampionId(Long championId);

    @Query("select f.champion.id from Favorite f where f.user.id = :userId")
    List<Long> findChampionIdsByUserId(Long userId);
}
