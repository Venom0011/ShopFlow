package com.ecommerce.product;

import java.util.List;

public record ProductPagination(
        List<ProductResponse> productList,
        long pageSize,
        int pageNumber,
        long totalProducts,
        boolean isLast,
        long totalPages
) {}
