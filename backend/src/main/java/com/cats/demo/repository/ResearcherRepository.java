package com.cats.demo.repository;

import com.cats.demo.entity.Researcher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearcherRepository extends JpaRepository<Researcher, Long> {

    Researcher findByUsername(String username);
}
