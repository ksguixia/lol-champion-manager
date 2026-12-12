package com.example.lol.dto.champion;

import com.example.lol.entity.ChampionSpell;

public record SpellDto(Long id, String key, String name, String file, String tip) {
    public static SpellDto from(ChampionSpell spell) {
        return new SpellDto(
                spell.getId(),
                spell.getSlotKey(),
                spell.getName(),
                spell.getIconFile(),
                spell.getTip()
        );
    }
}
