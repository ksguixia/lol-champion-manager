package com.example.lol.repository;

import com.example.lol.entity.Guide;
import com.example.lol.entity.GuideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GuideRepository extends JpaRepository<Guide, Long>, JpaSpecificationExecutor<Guide> {
    long countByStatus(GuideStatus status);

    boolean existsByChampionId(Long championId);
}
