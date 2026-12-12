package com.example.lol.dto.champion;

import com.example.lol.entity.Champion;

import java.time.LocalDateTime;
import java.util.List;

public record ChampionDetail(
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
        String description,
        List<SpellDto> spells,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ChampionDetail from(Champion champion) {
        return new ChampionDetail(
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
                champion.getDescription(),
                champion.getSpells().stream().map(SpellDto::from).toList(),
                champion.getCreatedAt(),
                champion.getUpdatedAt()
        );
    }
}
