package com.example.lol.service;

import com.example.lol.dto.meta.DictionaryItem;
import com.example.lol.dto.meta.ForceResponse;
import com.example.lol.dto.meta.HeroRef;
import com.example.lol.entity.Force;
import com.example.lol.repository.ChampionRepository;
import com.example.lol.repository.ForceRepository;
import com.example.lol.repository.HeroRoleRepository;
import com.example.lol.repository.LaneRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MetaService {

    private final ForceRepository forceRepository;
    private final HeroRoleRepository heroRoleRepository;
    private final LaneRepository laneRepository;
    private final ChampionRepository championRepository;

    public MetaService(
            ForceRepository forceRepository,
            HeroRoleRepository heroRoleRepository,
            LaneRepository laneRepository,
            ChampionRepository championRepository) {
        this.forceRepository = forceRepository;
        this.heroRoleRepository = heroRoleRepository;
        this.laneRepository = laneRepository;
        this.championRepository = championRepository;
    }

    @Transactional(readOnly = true)
    public List<ForceResponse> forces() {
        return forceRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(this::toForceResponse)
                .toList();
    }

    private ForceResponse toForceResponse(Force force) {
        List<HeroRef> heroes = championRepository.findByForceIdOrderByIdAsc(force.getId()).stream()
                .map(champion -> new HeroRef(champion.getId(), champion.getCid(), champion.getName()))
                .toList();
        return new ForceResponse(
                force.getId(),
                force.getName(),
                force.getBannerCid(),
                force.getLore(),
                heroes.size(),
                heroes
        );
    }

    @Transactional(readOnly = true)
    public List<DictionaryItem> roles() {
        return heroRoleRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(role -> new DictionaryItem(role.getId(), role.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DictionaryItem> lanes() {
        return laneRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(lane -> new DictionaryItem(lane.getId(), lane.getName()))
                .toList();
    }
}
