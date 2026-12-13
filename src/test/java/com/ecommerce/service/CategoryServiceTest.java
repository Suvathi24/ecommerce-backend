package com.ecommerce.service;

import com.ecommerce.entity.Category;
import com.ecommerce.exception.CategoryNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getCategoryById_whenCategoryExists_returnsCategory() {
        //Arrange
        Category category=new Category();
        category.setId(1L);
        category.setName("Electronics");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        //Act
        Category result=categoryService.getCategoryById(1L);

        //Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Electronics", result.getName());

        verify(categoryRepository).findById(1L);
    }

    @Test
    void getCategoryById_whenCategoryDoesNotExists_throwsException() {
        //Arrange
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        //Act+Assert
        assertThrows(CategoryNotFoundException.class, () -> categoryService.getCategoryById(99L));

        verify(categoryRepository).findById(99L);
    }

    @Test
    void saveCategory_returnSavedCategory() {
        //Arrange
        Category category=new Category();
        category.setName("Electronics");
        when(categoryRepository.save(category)).thenReturn(category);

        //Act
        Category result=categoryService.saveCategory(category);

        //Asserts
        assertNotNull(result);
        assertEquals("Electronics", result.getName());

        verify(categoryRepository).save(category);
    }

    @Test
    void getAllCategories_returnsAllCategories() {
        //Arrange
        Category cat1=new Category();
        cat1.setName("Electronics");

        Category cat2=new Category();
        cat2.setName("Clothing");
        when(categoryRepository.findAll()).thenReturn(List.of(cat1, cat2));

        //Act
        List<Category> result=categoryService.getAllCategories();

        //Assert
        assertEquals(2, result.size());
        assertEquals("Electronics", result.get(0).getName());
        assertEquals("Clothing", result.get(1).getName());

        verify(categoryRepository).findAll();
    }

    @Test
    void updateCategory_updatesExistingCategory() {
        Category existingCategory=new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Electronics");

        Category updatedCategory=new Category();
        updatedCategory.setName("Mobile");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.save(existingCategory)).thenReturn(existingCategory);

        Category result=categoryService.updateCategory(1L, updatedCategory);

        assertEquals("Mobile", result.getName());

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(existingCategory);
    }

    @Test
    void updateCategory_throwsExceptionWhenNotFound() {
        Category updatedCategory=new Category();
        updatedCategory.setName("Mobile");

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () ->
                categoryService.updateCategory(1L, updatedCategory));

        verify(categoryRepository).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_deletesExistingCategory() {
        Category category=new Category();
        category.setId(1L);
        category.setName("Electronics");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).delete(category);
    }

    @Test
    void deleteCategory_throwsExceptionWhenNotFound() {
        Category category=new Category();
        category.setId(1L);
        category.setName("Electronics");

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.deleteCategory(1L));

        verify(categoryRepository).findById(1L);
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
