package tn.esprit.projetpidev.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.projetpidev.domain.BlogPost;
import tn.esprit.projetpidev.domain.Category;
import tn.esprit.projetpidev.dto.category.CategoryRequest;
import tn.esprit.projetpidev.dto.category.CategoryResponse;
import tn.esprit.projetpidev.repositories.CategoryRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ICategoryServiceImpl – Unit Tests")
class ICategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ICategoryServiceImpl categoryService;

    private CategoryRequest request;
    private Category category;

    @BeforeEach
    void setUp() {
        request = new CategoryRequest();
        request.setName("Camping");
        request.setDescription("All about camping gear and tips");

        category = Category.builder()
                .categoryId(1L)
                .name("Camping")
                .description("All about camping gear and tips")
                .blogPosts(List.of())
                .build();
    }

    // ── createCategory ────────────────────────────────────────

    @Test
    @DisplayName("createCategory – success when name is unique")
    void createCategory_success() {
        when(categoryRepository.existsByName("Camping")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        CategoryResponse response = categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals(1L, response.getCategoryId());
        assertEquals("Camping", response.getName());
        assertEquals("All about camping gear and tips", response.getDescription());
        assertEquals(0, response.getTotalPosts());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("createCategory – throws when name already exists")
    void createCategory_throwsWhenNameExists() {
        when(categoryRepository.existsByName("Camping")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.createCategory(request));

        assertTrue(ex.getMessage().contains("already exists"));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("createCategory – totalPosts counts blog posts correctly")
    void createCategory_totalPostsNotNull() {
        Category catWithPosts = Category.builder()
                .categoryId(2L)
                .name("Camping")
                .description("Desc")
                .blogPosts(List.of(new BlogPost(), new BlogPost()))
                .build();

        when(categoryRepository.existsByName("Camping")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(catWithPosts);

        CategoryResponse response = categoryService.createCategory(request);

        assertEquals(2, response.getTotalPosts());
    }

    // ── getCategoryById ───────────────────────────────────────

    @Test
    @DisplayName("getCategoryById – returns response for existing id")
    void getCategoryById_found() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals("Camping", response.getName());
    }

    @Test
    @DisplayName("getCategoryById – throws when not found")
    void getCategoryById_notFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.getCategoryById(99L));

        assertTrue(ex.getMessage().contains("Category not found"));
    }

    // ── getAllCategories ──────────────────────────────────────

    @Test
    @DisplayName("getAllCategories – returns list of responses")
    void getAllCategories_returnsList() {
        Category cat2 = Category.builder()
                .categoryId(2L).name("Hiking").description("Hiking routes").blogPosts(null).build();

        when(categoryRepository.findAll()).thenReturn(List.of(category, cat2));

        List<CategoryResponse> responses = categoryService.getAllCategories();

        assertEquals(2, responses.size());
        assertEquals("Camping", responses.get(0).getName());
        assertEquals("Hiking", responses.get(1).getName());
        // blogPosts == null branch → totalPosts should be 0
        assertEquals(0, responses.get(1).getTotalPosts());
    }

    @Test
    @DisplayName("getAllCategories – returns empty list when no categories")
    void getAllCategories_empty() {
        when(categoryRepository.findAll()).thenReturn(List.of());

        List<CategoryResponse> responses = categoryService.getAllCategories();

        assertTrue(responses.isEmpty());
    }

    // ── updateCategory ────────────────────────────────────────

    @Test
    @DisplayName("updateCategory – success for existing category")
    void updateCategory_success() {
        CategoryRequest updateRequest = new CategoryRequest();
        updateRequest.setName("Adventure");
        updateRequest.setDescription("Adventure activities");

        Category updated = Category.builder()
                .categoryId(1L).name("Adventure").description("Adventure activities").blogPosts(List.of()).build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenReturn(updated);

        CategoryResponse response = categoryService.updateCategory(1L, updateRequest);

        assertEquals("Adventure", response.getName());
        assertEquals("Adventure activities", response.getDescription());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("updateCategory – throws when category not found")
    void updateCategory_notFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> categoryService.updateCategory(99L, request));

        verify(categoryRepository, never()).save(any());
    }

    // ── deleteCategory ────────────────────────────────────────

    @Test
    @DisplayName("deleteCategory – calls deleteById")
    void deleteCategory_callsRepository() {
        doNothing().when(categoryRepository).deleteById(1L);

        categoryService.deleteCategory(1L);

        verify(categoryRepository, times(1)).deleteById(1L);
    }
}