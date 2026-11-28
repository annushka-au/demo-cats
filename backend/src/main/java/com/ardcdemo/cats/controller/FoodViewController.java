package com.ardcdemo.cats.controller;

import com.ardcdemo.cats.feeding.CatFoodMapping;
import com.ardcdemo.cats.model.FoodConcept;
import com.ardcdemo.cats.repository.FoodConceptRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Server-rendered view of the food ontology ("eating assortment"): Food -> Meat/Fish -> items. */
@Controller
public class FoodViewController {

    private final FoodConceptRepository foodConceptRepository;

    public FoodViewController(FoodConceptRepository foodConceptRepository) {
        this.foodConceptRepository = foodConceptRepository;
    }

    @GetMapping("/food-view")
    public String foodView(Model model) {
        List<FoodConcept> all = foodConceptRepository.findAll();

        FoodConcept root = all.stream()
                .filter(f -> f.getBroader() == null)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Food ontology root not found"));

        Map<String, List<FoodConcept>> childrenByParentName = all.stream()
                .filter(f -> f.getBroader() != null)
                .collect(Collectors.groupingBy(f -> f.getBroader().getName()));

        Map<String, String> foodToCat = CatFoodMapping.CAT_TO_FOOD.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

        model.addAttribute("root", root);
        model.addAttribute("itemsByCategory", childrenByParentName);
        model.addAttribute("foodToCat", foodToCat);
        return "food-view";
    }
}
