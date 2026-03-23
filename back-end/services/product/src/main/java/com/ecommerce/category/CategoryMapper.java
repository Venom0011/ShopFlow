package com.ecommerce.category;

import org.springframework.stereotype.Service;

@Service
public class CategoryMapper {

    public CategoryResponse toCategoryResponse(Category category){
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }
}
