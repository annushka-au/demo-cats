package com.cats.demo.repository;

import com.cats.demo.entity.Cat;
import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface CatRepository extends Neo4jRepository<Cat, Long> {

    Cat findByName(String name);
}
