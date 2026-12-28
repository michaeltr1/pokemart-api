package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    // Fake repository so we test CategoryService logic without touching MySQL
    @Mock
    private CategoryRepository categoryRepository;

    // Real CategoryService with the mocked CategoryRepository injected
    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getAllCategories_shouldReturnAllThreeVideoGameStoreCategories() {
        // Arrange
        Category consoleGames = buildCategory(1, "Console Games",
                "Latest games for PlayStation, Xbox, and Nintendo platforms.");
        Category pcGames = buildCategory(2, "PC Games",
                "Digital and physical PC gaming titles for all genres.");
        Category accessories = buildCategory(3, "Gaming Accessories",
                "Controllers, headsets, and gear to enhance your gaming experience.");

        when(categoryRepository.findAll()).thenReturn(Arrays.asList(consoleGames, pcGames, accessories));

        // Act
        List<Category> actualCategories = categoryService.getAllCategories();

        // Assert
        assertEquals(3, actualCategories.size());
        assertEquals("Console Games", actualCategories.get(0).getName());
        assertEquals("PC Games", actualCategories.get(1).getName());
        assertEquals("Gaming Accessories", actualCategories.get(2).getName());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    void getById_whenCategoryExists_shouldUnwrapOptionalAndReturnCategory() {
        // Arrange — JPA findById returns an Optional wrapper
        int categoryId = 1;
        Category expected = buildCategory(1, "Console Games",
                "Latest games for PlayStation, Xbox, and Nintendo platforms.");
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(expected));

        // Act
        Category actual = categoryService.getById(categoryId);

        // Assert
        assertNotNull(actual);
        assertEquals(1, actual.getCategoryId());
        assertEquals("Console Games", actual.getName());
        verify(categoryRepository, times(1)).findById(categoryId);
    }

    @Test
    void getById_whenCategoryDoesNotExist_shouldReturnNull() {
        // Arrange — empty Optional simulates no matching row in MySQL
        int missingId = 999;
        when(categoryRepository.findById(missingId)).thenReturn(Optional.empty());

        // Act
        Category actual = categoryService.getById(missingId);

        // Assert — service returns null via .orElse(null); controller is what turns null into 404
        assertNull(actual);
        verify(categoryRepository, times(1)).findById(missingId);
    }

    @Test
    void create_shouldResetIdToZeroBeforeSavingNewCategory() {
        // Arrange — pass an accidental ID of 99 to prove create() resets it to 0
        Category input = buildCategory(99, "Retro Games",
                "Classic cartridges and discs from N64, PS2, and GameCube.");
        Category saved = buildCategory(4, "Retro Games",
                "Classic cartridges and discs from N64, PS2, and GameCube.");

        when(categoryRepository.save(input)).thenReturn(saved);

        // Act
        Category actual = categoryService.create(input);

        // Assert
        assertEquals(0, input.getCategoryId()); // proves category.setCategoryId(0) ran before save
        assertEquals(4, actual.getCategoryId());
        assertEquals("Retro Games", actual.getName());
        verify(categoryRepository, times(1)).save(input);
    }

    @Test
    void update_shouldSetPathIdOnCategoryBeforeSaving() {
        // Arrange — incoming JSON body has ID 0, URL path says categoryId = 3
        int targetId = 3;
        Category incomingBody = buildCategory(0, "Pro Gaming Gear & Streaming",
                "Controllers, headsets, capture cards, and RGB streaming gear.");
        Category saved = buildCategory(targetId, "Pro Gaming Gear & Streaming",
                "Controllers, headsets, capture cards, and RGB streaming gear.");

        when(categoryRepository.save(incomingBody)).thenReturn(saved);

        // Act
        Category actual = categoryService.update(targetId, incomingBody);

        // Assert
        assertEquals(3, incomingBody.getCategoryId()); // proves category.setCategoryId(categoryId) stamped 3 onto it
        assertEquals(3, actual.getCategoryId());
        assertEquals("Pro Gaming Gear & Streaming", actual.getName());
        verify(categoryRepository, times(1)).save(incomingBody);
    }

    @Test
    void delete_shouldCallRepositoryDeleteByIdOnce() {
        // Arrange
        int categoryId = 4;

        // Act
        categoryService.delete(categoryId);

        // Assert — delete returns void, so verify() confirms deleteById(4) was called
        verify(categoryRepository, times(1)).deleteById(categoryId);
    }

    private Category buildCategory(int id, String name, String description) {
        Category category = new Category();
        category.setCategoryId(id);
        category.setName(name);
        category.setDescription(description);
        return category;
    }
}
