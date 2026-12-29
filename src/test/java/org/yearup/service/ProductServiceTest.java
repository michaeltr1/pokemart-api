package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    // Fake repository so JUnit runs without needing MySQL turned on
    @Mock
    private ProductRepository productRepository;

    // Real ProductService with the mocked repository injected
    @InjectMocks
    private ProductService productService;

    @Test
    void search_withNoFilters_shouldReturnFeaturedAndNonFeaturedProducts() {
        // Arrange — Zelda is featured (true), Halo Infinite is NOT featured (false)
        Product zelda = buildProduct(1, "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"), 1, "Adventure", true);
        Product halo = buildProduct(4, "Halo Infinite",
                new BigDecimal("39.99"), 1, "FPS", false);

        when(productRepository.findAll()).thenReturn(Arrays.asList(zelda, halo));

        // Act
        List<Product> results = productService.search(null, null, null, null);

        // Assert — both products must come back, proving Bug 1 (isFeatured filter) is fixed
        assertEquals(2, results.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void search_withMinAndMaxPrice_shouldReturnOnlyProductsInPriceRange() {
        // Arrange
        Product freeGame = buildProduct(10, "Apex Legends",
                new BigDecimal("0.00"), 2, "Battle Royale", false);
        Product midRangeGame = buildProduct(4, "Halo Infinite",
                new BigDecimal("39.99"), 1, "FPS", false);
        Product expensiveMonitor = buildProduct(25, "ASUS ROG Gaming Monitor 27\"",
                new BigDecimal("299.99"), 3, "Monitors", true);

        when(productRepository.findAll()).thenReturn(Arrays.asList(freeGame, midRangeGame, expensiveMonitor));

        // Act
        List<Product> results = productService.search(
                null, new BigDecimal("25.00"), new BigDecimal("100.00"), null);

        // Assert
        assertEquals(1, results.size());
        assertEquals("Halo Infinite", results.get(0).getName());
    }

    @Test
    void search_withCategoryAndSubCategory_shouldFilterCaseInsensitively() {
        // Arrange
        Product zelda = buildProduct(1, "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"), 1, "Adventure", true);
        Product halo = buildProduct(4, "Halo Infinite",
                new BigDecimal("39.99"), 1, "FPS", false);

        when(productRepository.findByCategoryId(1)).thenReturn(Arrays.asList(zelda, halo));

        // Act
        List<Product> results = productService.search(1, null, null, "fps");

        // Assert
        assertEquals(1, results.size());
        assertEquals("Halo Infinite", results.get(0).getName());
        verify(productRepository, times(1)).findByCategoryId(1);
    }

    private Product buildProduct(int id, String name, BigDecimal price,
                                 int categoryId, String subCategory, boolean featured) {
        Product product = new Product();
        product.setProductId(id);
        product.setName(name);
        product.setPrice(price);
        product.setCategoryId(categoryId);
        product.setSubCategory(subCategory);
        product.setFeatured(featured);
        return product;
    }
}
