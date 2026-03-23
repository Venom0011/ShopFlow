package com.ecommerce.order;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TopProductSales{

    Integer productId;
    Double quantity;

    public TopProductSales(Integer productId, Double quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}
