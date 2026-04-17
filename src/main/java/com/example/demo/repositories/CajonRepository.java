package com.example.demo.repositories;

import com.example.demo.entities.Cajon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CajonRepository extends JpaRepository<Cajon, Long> {
}
