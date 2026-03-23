package com.ecommerce.category;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryResponse> getAllCategory(){
        return categoryRepository.findAll().stream().
                map(categoryMapper::toCategoryResponse).toList();
    }

    public long getCategoryCount(){
        return categoryRepository.getCategoryCount();
    }
}
