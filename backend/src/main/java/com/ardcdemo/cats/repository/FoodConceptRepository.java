package com.ardcdemo.cats.repository;

import com.ardcdemo.cats.model.FoodConcept;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface FoodConceptRepository extends Neo4jRepository<FoodConcept, Long> {

    FoodConcept findByName(String name);
}
