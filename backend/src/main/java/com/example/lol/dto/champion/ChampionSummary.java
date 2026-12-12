package com.example.lol.dto.champion;

import com.example.lol.entity.Champion;

public record ChampionSummary(
        Long id,
        String cid,
        String name,
        String title,
        Long forceId,
        String forceName,
        Long roleId,
        String roleName,
        Long laneId,
        String laneName,
        Integer difficulty,
        String description
) {
    public static ChampionSummary from(Champion champion) {
        return new ChampionSummary(
                champion.getId(),
                champion.getCid(),
                champion.getName(),
                champion.getTitle(),
                champion.getForce().getId(),
                champion.getForce().getName(),
                champion.getRole().getId(),
                champion.getRole().getName(),
                champion.getLane().getId(),
                champion.getLane().getName(),
                champion.getDifficulty(),
                champion.getDescription()
        );
    }
}
