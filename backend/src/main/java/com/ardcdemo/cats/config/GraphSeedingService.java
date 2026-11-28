package com.ardcdemo.cats.config;

import com.ardcdemo.cats.model.Cat;
import com.ardcdemo.cats.model.FoodConcept;
import com.ardcdemo.cats.repository.CatRepository;
import com.ardcdemo.cats.repository.FoodConceptRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Transactional persistence logic for the graph seed data, kept separate from
 * {@link GraphSeeder} so each {@code @Retryable} attempt runs in its own fresh
 * Neo4j transaction rather than sharing one across retries.
 */
@Service
public class GraphSeedingService {

    private static final Logger log = LoggerFactory.getLogger(GraphSeedingService.class);

    private final CatRepository catRepository;
    private final FoodConceptRepository foodConceptRepository;

    public GraphSeedingService(CatRepository catRepository, FoodConceptRepository foodConceptRepository) {
        this.catRepository = catRepository;
        this.foodConceptRepository = foodConceptRepository;
    }

    @Transactional("neo4jTransactionManager")
    public void seed() {
        FoodConcept food = new FoodConcept("Food");
        FoodConcept meat = new FoodConcept("Meat", food);
        FoodConcept fish = new FoodConcept("Fish", food);
        FoodConcept chicken = new FoodConcept("Chicken", meat);
        FoodConcept beef = new FoodConcept("Beef", meat);
        FoodConcept tuna = new FoodConcept("Tuna", fish);
        FoodConcept salmon = new FoodConcept("Salmon", fish);

        List<FoodConcept> savedFood = foodConceptRepository.saveAll(
                List.of(food, meat, fish, chicken, beef, tuna, salmon));
        Map<String, FoodConcept> foodByName = savedFood.stream()
                .collect(Collectors.toMap(FoodConcept::getName, f -> f));

        Cat bax = new Cat("Bax");
        Cat alisa = new Cat("Alisa");
        Cat sue = new Cat("Sue");
        Cat shue = new Cat("Shue");

        bax.getEats().add(foodByName.get("Tuna"));
        alisa.getEats().add(foodByName.get("Chicken"));
        sue.getEats().add(foodByName.get("Salmon"));
        shue.getEats().add(foodByName.get("Beef"));

        // PLAYS_WITH: a simple cycle
        bax.getPlaysWith().add(alisa);
        alisa.getPlaysWith().add(sue);
        sue.getPlaysWith().add(shue);
        shue.getPlaysWith().add(bax);

        // IS_PARENT: Bax and Alisa are the parents of Sue and Shue.
        bax.getChildren().addAll(List.of(sue, shue));
        alisa.getChildren().addAll(List.of(sue, shue));

        // IS_SISTER: only Sue and Shue are siblings of each other (the two children).
        // Bax and Alisa (the parents) have no sister edges. Symmetric relation,
        // stored as a reciprocal edge both ways so each cat's sisters list is complete.
        sue.getSisters().add(shue);
        shue.getSisters().add(sue);

        catRepository.saveAll(List.of(bax, alisa, sue, shue));
        log.info("Seeded graph: {} food concepts, {} cats", savedFood.size(), 4);
    }
}
