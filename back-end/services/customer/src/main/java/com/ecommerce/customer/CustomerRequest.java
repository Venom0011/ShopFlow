package com.ecommerce.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

public record CustomerRequest(
         String id,
         @NotNull(message = "Customer firstName is required")

         String firstName,

         @NotNull(message = "Customer lastName is required")
         String lastName,

         @NotNull(message = "Customer email is required")
         @Email(message = "Email address is valid")
         String email,

         List<Address> address
) {
    public CustomerRequest{
         address= new ArrayList<>();
    }
}
