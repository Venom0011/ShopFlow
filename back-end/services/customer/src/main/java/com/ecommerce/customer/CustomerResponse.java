package com.ecommerce.customer;

import java.util.ArrayList;
import java.util.List;

public record CustomerResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        List<Address> address
) {
    public CustomerResponse{
        address=new ArrayList<>();
    }
}
