package com.cats.demo.controller.api;

import com.cats.demo.entity.FoodConcept;
import com.cats.demo.repository.FoodConceptRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodApiControllerTest {

    @Mock
    private FoodConceptRepository foodConceptRepository;

    @InjectMocks
    private FoodApiController foodController;

    @Test
    void broaderPath_walksUpTheOntologyChainToTheRoot() {
        FoodConcept food = new FoodConcept("Food");
        FoodConcept meat = new FoodConcept("Meat", food);
        FoodConcept chicken = new FoodConcept("Chicken", meat);
        when(foodConceptRepository.findByName("Chicken")).thenReturn(chicken);

        List<String> path = foodController.broaderPath("Chicken");

        assertThat(path).containsExactly("Chicken", "Meat", "Food");
    }
}
