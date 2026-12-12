package com.example.lol.repository;

import com.example.lol.entity.HeroRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HeroRoleRepository extends JpaRepository<HeroRole, Long> {
    Optional<HeroRole> findByNameIgnoreCase(String name);
}
