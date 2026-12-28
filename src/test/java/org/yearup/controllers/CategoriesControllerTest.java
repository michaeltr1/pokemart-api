package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriesControllerTest {

    @Mock
    private CategoryService categoryService;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CategoriesController categoriesController;

    @Test
    void getAll_shouldReturnAllThreeVideoGameStoreCategories() {
        // Arrange — matches your 3 seeded categories in videogamestore
        Category consoleGames = buildCategory(1, "Console Games",
                "Latest games for PlayStation, Xbox, and Nintendo platforms.");
        Category pcGames = buildCategory(2, "PC Games",
                "Digital and physical PC gaming titles for all genres.");
        Category accessories = buildCategory(3, "Gaming Accessories",
                "Controllers, headsets, and gear to enhance your gaming experience.");

        List<Category> expectedCategories = Arrays.asList(consoleGames, pcGames, accessories);
        when(categoryService.getAllCategories()).thenReturn(expectedCategories);

        // Act
        List<Category> actualCategories = categoriesController.getAll();

        // Assert — unrolled so each list slot is crystal clear
        assertEquals(3, actualCategories.size());

        Category firstSlot = actualCategories.get(0);   // list index 0 -> Console Games (category_id 1)
        Category secondSlot = actualCategories.get(1);  // list index 1 -> PC Games (category_id 2)
        Category thirdSlot = actualCategories.get(2);   // list index 2 -> Gaming Accessories (category_id 3)

        assertEquals("Console Games", firstSlot.getName());
        assertEquals("PC Games", secondSlot.getName());
        assertEquals("Gaming Accessories", thirdSlot.getName());
        verify(categoryService, times(1)).getAllCategories();
    }

    @Test
    void getById_whenCategoryExists_shouldReturnConsoleGames() {
        // Arrange
        int categoryId = 1;
        Category expected = buildCategory(1, "Console Games",
                "Latest games for PlayStation, Xbox, and Nintendo platforms.");
        when(categoryService.getById(categoryId)).thenReturn(expected);

        // Act
        Category actual = categoriesController.getById(categoryId);

        // Assert
        assertNotNull(actual);
        assertEquals(1, actual.getCategoryId());
        assertEquals("Console Games", actual.getName());
        verify(categoryService, times(1)).getById(categoryId);
    }

    @Test
    void getById_whenCategoryDoesNotExist_shouldThrow404NotFound() {
        // Arrange
        int missingId = 999;
        when(categoryService.getById(missingId)).thenReturn(null);

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoriesController.getById(missingId)
        );
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getProductsById_shouldReturnConsoleGamesProducts() {
        // Arrange — products belonging to category_id = 1 (Console Games)
        int categoryId = 1;

        Product zelda = new Product();
        zelda.setProductId(1);
        zelda.setName("The Legend of Zelda: Breath of the Wild");
        zelda.setPrice(new BigDecimal("59.99"));
        zelda.setCategoryId(categoryId);

        Product godOfWar = new Product();
        godOfWar.setProductId(2);
        godOfWar.setName("God of War");
        godOfWar.setPrice(new BigDecimal("49.99"));
        godOfWar.setCategoryId(categoryId);

        when(productService.listByCategoryId(categoryId)).thenReturn(Arrays.asList(zelda, godOfWar));

        // Act
        List<Product> actualProducts = categoriesController.getProductsById(categoryId);

        // Assert
        assertEquals(2, actualProducts.size());
        assertEquals("The Legend of Zelda: Breath of the Wild", actualProducts.get(0).getName());
        assertEquals("God of War", actualProducts.get(1).getName());
        verify(productService, times(1)).listByCategoryId(categoryId);
    }

    @Test
    void addCategory_shouldReturn201CreatedWithNewRetroGamesCategory() {
        // Arrange — adding a brand-new 4th category to videogamestore
        Category input = buildCategory(0, "Retro Games",
                "Classic cartridges and discs from N64, PS2, and GameCube.");
        Category saved = buildCategory(4, "Retro Games",
                "Classic cartridges and discs from N64, PS2, and GameCube.");

        when(categoryService.create(input)).thenReturn(saved);

        // Act
        ResponseEntity<Category> response = categoriesController.addCategory(input);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(4, response.getBody().getCategoryId());
        assertEquals("Retro Games", response.getBody().getName());
        verify(categoryService, times(1)).create(input);
    }

    @Test
    void updateCategory_whenCategoryExists_shouldUpdateAndReturnUpdatedCategory() {
        // Arrange — updating category_id 3 (Gaming Accessories)
        int categoryId = 3;
        Category existing = buildCategory(categoryId, "Gaming Accessories",
                "Controllers, headsets, and gear to enhance your gaming experience.");
        Category updated = buildCategory(categoryId, "Pro Gaming Gear & Streaming",
                "Controllers, headsets, capture cards, and RGB streaming gear.");

        // 1st getById checks if it exists; 2nd getById returns the updated category at the end of updateCategory()
        when(categoryService.getById(categoryId)).thenReturn(existing, updated);
        when(categoryService.update(categoryId, updated)).thenReturn(updated);

        // Act
        Category actual = categoriesController.updateCategory(categoryId, updated);

        // Assert
        assertEquals(3, actual.getCategoryId());
        assertEquals("Pro Gaming Gear & Streaming", actual.getName());
        verify(categoryService, times(1)).update(categoryId, updated);
        verify(categoryService, times(2)).getById(categoryId);
    }

    @Test
    void deleteCategory_whenCategoryExists_shouldDeleteAndReturn204NoContent() {
        // Arrange — deleting newly created category_id 4 (Retro Games)
        int categoryId = 4;
        Category existing = buildCategory(categoryId, "Retro Games",
                "Classic cartridges and discs from N64, PS2, and GameCube.");
        when(categoryService.getById(categoryId)).thenReturn(existing);

        // Act
        ResponseEntity<Void> response = categoriesController.deleteCategory(categoryId);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(categoryService, times(1)).delete(categoryId);
    }

    // Small helper to build Category objects cleanly using your model's setters
    private Category buildCategory(int id, String name, String description) {
        Category category = new Category();
        category.setCategoryId(id);
        category.setName(name);
        category.setDescription(description);
        return category;
    }
}
