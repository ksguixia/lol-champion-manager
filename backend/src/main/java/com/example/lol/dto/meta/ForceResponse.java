package com.example.lol.dto.meta;

import java.util.List;

public record ForceResponse(
        Long id,
        String name,
        String bannerCid,
        String lore,
        long heroCount,
        List<HeroRef> heroes
) {
}
