package com.ecommerce.product;

import com.ecommerce.category.Category;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Entity
public class Product {

    @Id
    @GeneratedValue
    private Integer id;
    private String name;
    private String description;
    private double availableQuantity;
    private BigDecimal price;
    private double rating;

    @Basic(fetch = FetchType.LAZY)
    private byte[] image;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
