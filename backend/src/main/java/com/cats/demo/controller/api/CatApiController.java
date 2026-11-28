package com.cats.demo.controller.api;

import com.cats.demo.entity.Cat;
import com.cats.demo.repository.CatRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/cats")
public class CatApiController {

    private final CatRepository catRepository;

    public CatApiController(CatRepository catRepository) {
        this.catRepository = catRepository;
    }

    @GetMapping
    public List<Cat> all() {
        return catRepository.findAll();
    }

    @GetMapping("/{id}")
    public Cat one(@PathVariable Long id) {
        return catRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cat not found: " + id));
    }
}
