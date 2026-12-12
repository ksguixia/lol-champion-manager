package com.example.lol.repository;

import com.example.lol.entity.Champion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ChampionRepository extends JpaRepository<Champion, Long>, JpaSpecificationExecutor<Champion> {

    Optional<Champion> findByCidIgnoreCase(String cid);

    Optional<Champion> findByNameIgnoreCase(String name);

    boolean existsByCidIgnoreCase(String cid);

    @EntityGraph(attributePaths = {"force", "role", "lane"})
    List<Champion> findByForceIdOrderByIdAsc(Long forceId);

    @EntityGraph(attributePaths = {"force", "role", "lane", "spells"})
    Optional<Champion> findDetailById(Long id);

    @EntityGraph(attributePaths = {"force", "role", "lane"})
    @Override
    List<Champion> findAll();
}
