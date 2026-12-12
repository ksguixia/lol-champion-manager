package com.example.lol.repository;

import com.example.lol.entity.Force;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ForceRepository extends JpaRepository<Force, Long> {
    Optional<Force> findByNameIgnoreCase(String name);
}
