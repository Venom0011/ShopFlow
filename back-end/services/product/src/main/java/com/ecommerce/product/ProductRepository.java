package com.ecommerce.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface ProductRepository extends JpaRepository<Product,Integer> {
    List<Product> findAllByIdInOrderById(List<Integer> productIds);

    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Product> getAllProductBySearch(Pageable p, @Param("name") String name);

    @Query("SELECT COUNT(p) FROM Product p ")
    long getProductsCount();

    @Query("SELECT p.id,p.name from Product p where p.id IN :ids ")
    List<Object[]> getProductNameByIds(@Param("ids") List<Integer> ids);
}
