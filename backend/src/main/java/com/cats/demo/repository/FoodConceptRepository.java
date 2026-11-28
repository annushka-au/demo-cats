package com.cats.demo.repository;

import com.cats.demo.entity.FoodConcept;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface FoodConceptRepository extends Neo4jRepository<FoodConcept, Long> {

    FoodConcept findByName(String name);
}
