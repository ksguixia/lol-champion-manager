package com.example.lol.repository;

import com.example.lol.entity.Lane;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LaneRepository extends JpaRepository<Lane, Long> {
    Optional<Lane> findByNameIgnoreCase(String name);
}
