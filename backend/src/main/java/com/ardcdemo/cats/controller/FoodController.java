package com.ardcdemo.cats.controller;

import com.ardcdemo.cats.model.FoodConcept;
import com.ardcdemo.cats.repository.FoodConceptRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/food")
public class FoodController {

    private final FoodConceptRepository foodConceptRepository;

    public FoodController(FoodConceptRepository foodConceptRepository) {
        this.foodConceptRepository = foodConceptRepository;
    }

    /** Returns every concept in the food ontology, each with its broader parent. */
    @GetMapping
    public List<FoodConcept> all() {
        return foodConceptRepository.findAll();
    }

    /** Returns the broader-path from a named concept up to the root, e.g. Tuna -> Fish -> Food. */
    @GetMapping("/{name}/broader-path")
    public List<String> broaderPath(@PathVariable String name) {
        FoodConcept concept = foodConceptRepository.findByName(name);
        if (concept == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Food concept not found: " + name);
        }
        List<String> path = new ArrayList<>();
        path.add(concept.getName());
        FoodConcept current = concept.getBroader();
        while (current != null) {
            path.add(current.getName());
            current = current.getBroader();
        }
        return path;
    }
}
