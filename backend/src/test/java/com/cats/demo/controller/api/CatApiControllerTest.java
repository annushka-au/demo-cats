package com.cats.demo.controller.api;

import com.cats.demo.entity.Cat;
import com.cats.demo.repository.CatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Plain Mockito unit tests - no Spring context, no database. CatRepository is
 * mocked so these run in milliseconds and only exercise CatApiController's own logic.
 */
@ExtendWith(MockitoExtension.class)
class CatApiControllerTest {

    @Mock
    private CatRepository catRepository;

    @InjectMocks
    private CatApiController catController;

    @Test
    void all_returnsEveryCatFromTheRepository() {
        List<Cat> cats = List.of(new Cat("Bax"), new Cat("Alisa"));
        when(catRepository.findAll()).thenReturn(cats);

        List<Cat> result = catController.all();

        assertThat(result).containsExactlyElementsOf(cats);
        verify(catRepository).findAll();
    }

    @Test
    void one_whenCatDoesNotExist_throwsNotFound() {
        when(catRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catController.one(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Cat not found: 99");
    }
}
