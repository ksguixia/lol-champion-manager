package com.example.lol.dto.stats;

import java.util.List;

public record StatsOverview(
        long totalChampions,
        long forceCount,
        long roleCount,
        long laneCount,
        double avgDifficulty,
        long totalUsers,
        long totalGuides,
        long approvedGuides,
        long pendingGuides,
        List<CountItem> heroesByForce,
        List<CountItem> heroesByRole,
        List<CountItem> heroesByLane,
        List<CountItem> guideStatus
) {
}
