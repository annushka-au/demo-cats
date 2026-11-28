package com.ardcdemo.cats.repository;

import com.ardcdemo.cats.model.Cat;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface CatRepository extends Neo4jRepository<Cat, Long> {

    Cat findByName(String name);
}
