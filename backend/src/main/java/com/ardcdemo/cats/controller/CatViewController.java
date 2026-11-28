package com.ardcdemo.cats.controller;

import com.ardcdemo.cats.model.Cat;
import com.ardcdemo.cats.repository.CatRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.List;

/**
 * Server-side rendered view (Spring MVC Model -> Thymeleaf template),
 * as opposed to CatController / FoodController which return JSON for REST clients.
 *
 * Only 4 cats ever exist, so pagination isn't meaningful here - just filter
 * (by name) and sort, unlike the feeding history table which also paginates.
 */
@Controller
public class CatViewController {

    private final CatRepository catRepository;

    public CatViewController(CatRepository catRepository) {
        this.catRepository = catRepository;
    }

    @GetMapping({"/", "/cats-view"})
    public String cats(Model model,
                        @RequestParam(required = false) String nameFilter,
                        @RequestParam(defaultValue = "name") String sort,
                        @RequestParam(defaultValue = "asc") String dir) {
        List<Cat> cats = catRepository.findAll();

        if (nameFilter != null && !nameFilter.isBlank()) {
            String needle = nameFilter.toLowerCase();
            cats = cats.stream().filter(c -> c.getName().toLowerCase().contains(needle)).toList();
        }

        Comparator<Cat> comparator = switch (sort) {
            case "eats" -> Comparator.comparing(c -> c.getEats().isEmpty() ? "" : c.getEats().get(0).getName());
            default -> Comparator.comparing(Cat::getName);
        };
        if ("desc".equalsIgnoreCase(dir)) {
            comparator = comparator.reversed();
        }
        cats = cats.stream().sorted(comparator).toList();

        model.addAttribute("cats", cats);
        model.addAttribute("nameFilter", nameFilter);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "cats";
    }
}
