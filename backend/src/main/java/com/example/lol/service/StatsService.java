package com.example.lol.service;

import com.example.lol.dto.stats.CountItem;
import com.example.lol.dto.stats.StatsOverview;
import com.example.lol.entity.Champion;
import com.example.lol.entity.GuideStatus;
import com.example.lol.repository.ChampionRepository;
import com.example.lol.repository.ForceRepository;
import com.example.lol.repository.GuideRepository;
import com.example.lol.repository.HeroRoleRepository;
import com.example.lol.repository.LaneRepository;
import com.example.lol.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final ChampionRepository championRepository;
    private final ForceRepository forceRepository;
    private final HeroRoleRepository heroRoleRepository;
    private final LaneRepository laneRepository;
    private final GuideRepository guideRepository;
    private final UserRepository userRepository;

    public StatsService(
            ChampionRepository championRepository,
            ForceRepository forceRepository,
            HeroRoleRepository heroRoleRepository,
            LaneRepository laneRepository,
            GuideRepository guideRepository,
            UserRepository userRepository) {
        this.championRepository = championRepository;
        this.forceRepository = forceRepository;
        this.heroRoleRepository = heroRoleRepository;
        this.laneRepository = laneRepository;
        this.guideRepository = guideRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public StatsOverview overview() {
        List<Champion> champions = championRepository.findAll();
        long totalChampions = champions.size();
        long forceCount = forceRepository.count();
        long roleCount = heroRoleRepository.count();
        long laneCount = laneRepository.count();
        double avgDifficulty = champions.stream()
                .mapToInt(c -> c.getDifficulty() == null ? 0 : c.getDifficulty())
                .average()
                .orElse(0);

        List<CountItem> byForce = groupWithDictionary(
                forceRepository.findAll().stream().map(f -> f.getName()).toList(),
                champions.stream().map(c -> c.getForce().getName()).toList());
        List<CountItem> byRole = groupWithDictionary(
                heroRoleRepository.findAll().stream().map(r -> r.getName()).toList(),
                champions.stream().map(c -> c.getRole().getName()).toList());
        List<CountItem> byLane = groupWithDictionary(
                laneRepository.findAll().stream().map(l -> l.getName()).toList(),
                champions.stream().map(c -> c.getLane().getName()).toList());

        List<CountItem> guideStatus = List.of(
                new CountItem(GuideStatus.DRAFT.name(), guideRepository.countByStatus(GuideStatus.DRAFT)),
                new CountItem(GuideStatus.PENDING.name(), guideRepository.countByStatus(GuideStatus.PENDING)),
                new CountItem(GuideStatus.APPROVED.name(), guideRepository.countByStatus(GuideStatus.APPROVED)),
                new CountItem(GuideStatus.REJECTED.name(), guideRepository.countByStatus(GuideStatus.REJECTED))
        );

        return new StatsOverview(
                totalChampions,
                forceCount,
                roleCount,
                laneCount,
                Math.round(avgDifficulty * 10.0) / 10.0,
                userRepository.count(),
                guideRepository.count(),
                guideRepository.countByStatus(GuideStatus.APPROVED),
                guideRepository.countByStatus(GuideStatus.PENDING),
                byForce,
                byRole,
                byLane,
                guideStatus
        );
    }

    private List<CountItem> groupWithDictionary(List<String> dictionary, List<String> values) {
        Map<String, Long> counts = new LinkedHashMap<>();
        dictionary.forEach(name -> counts.put(name, 0L));
        values.forEach(value -> counts.merge(value, 1L, Long::sum));
        return counts.entrySet().stream()
                .map(entry -> new CountItem(entry.getKey(), entry.getValue()))
                .toList();
    }
}
