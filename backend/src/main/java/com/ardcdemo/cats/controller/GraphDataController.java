package com.ardcdemo.cats.controller;

import com.ardcdemo.cats.model.Cat;
import com.ardcdemo.cats.model.FoodConcept;
import com.ardcdemo.cats.repository.CatRepository;
import com.ardcdemo.cats.repository.FoodConceptRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Nodes + edges shaped for a JS network-graph library (vis-network), used by
 * the /graph-view page. Separate from /api/cats and /api/food, which return
 * the entities themselves rather than a visualisation-ready graph structure.
 */
@RestController
@RequestMapping("/api/graph")
public class GraphDataController {

    private final CatRepository catRepository;
    private final FoodConceptRepository foodConceptRepository;

    public GraphDataController(CatRepository catRepository, FoodConceptRepository foodConceptRepository) {
        this.catRepository = catRepository;
        this.foodConceptRepository = foodConceptRepository;
    }

    @GetMapping
    public Map<String, Object> graph() {
        List<Cat> cats = catRepository.findAll();
        List<FoodConcept> foods = foodConceptRepository.findAll();

        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();

        for (Cat cat : cats) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", "cat-" + cat.getId());
            node.put("label", cat.getName());
            node.put("group", "cat");
            node.put("shape", "circularImage");
            node.put("image", "/images/" + cat.getName() + ".jpg");
            nodes.add(node);
        }

        // Only show leaf food items (what cats actually eat), not the category/root concepts,
        // to keep the graph focused on cat <-> food relationships rather than the full ontology
        // (see /food-view and /api/food for the full Food -> category -> item tree).
        for (FoodConcept food : foods) {
            if (food.getBroader() != null && isLeaf(food, foods)) {
                Map<String, Object> node = new LinkedHashMap<>();
                node.put("id", "food-" + food.getId());
                node.put("label", food.getName());
                node.put("group", "food");
                node.put("shape", "box");
                nodes.add(node);
            }
        }

        for (Cat cat : cats) {
            for (Cat friend : cat.getPlaysWith()) {
                edges.add(edge("cat-" + cat.getId(), "cat-" + friend.getId(), "plays with", "play"));
            }
            for (Cat sister : cat.getSisters()) {
                edges.add(edge("cat-" + cat.getId(), "cat-" + sister.getId(), "sister", "sister"));
            }
            for (Cat child : cat.getChildren()) {
                edges.add(edge("cat-" + cat.getId(), "cat-" + child.getId(), "parent of", "parent"));
            }
            for (FoodConcept item : cat.getEats()) {
                edges.add(edge("cat-" + cat.getId(), "food-" + item.getId(), "eats", "food"));
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("nodes", nodes);
        result.put("edges", edges);
        return result;
    }

    private boolean isLeaf(FoodConcept food, List<FoodConcept> all) {
        return all.stream().noneMatch(other -> other.getBroader() != null
                && other.getBroader().getName().equals(food.getName()));
    }

    private Map<String, Object> edge(String from, String to, String label, String type) {
        Map<String, Object> edge = new LinkedHashMap<>();
        edge.put("from", from);
        edge.put("to", to);
        edge.put("label", label);
        edge.put("type", type);
        return edge;
    }
}
