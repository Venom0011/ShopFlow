package com.ecommerce.product;

import com.ecommerce.category.Category;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ProductMapper {
    public Product toProduct(ProductRequest productRequest, MultipartFile file) throws IOException {
        return Product.builder()
                        .id(productRequest.id())
                        .name(productRequest.name())
                        .price(productRequest.price())
                        .image(file.getBytes())
                        .rating(productRequest.rating())
                        .availableQuantity(productRequest.availableQuantity())
                        .description(productRequest.description())
                        .category(Category.builder().id(productRequest.categoryId()).build())
                        .build();
    }

    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getAvailableQuantity(),
                product.getPrice(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCategory().getDescription(),
                product.getRating(),
                product.getImage()
        );
    }

    public ProductPurchaseResponse toProductPurchaseResponse(Product product, double quantity) {
        return new ProductPurchaseResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                quantity
        );
    }
}
