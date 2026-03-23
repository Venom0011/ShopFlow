package com.ecommerce.product;

import com.ecommerce.category.CategoryResponse;
import com.ecommerce.category.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Integer> createProduct(
            @RequestPart("productRequest") @Valid ProductRequest productRequest,
            @RequestPart("image") MultipartFile file) throws IOException {
        return  ResponseEntity.ok(productService.createProduct(productRequest,file));
    }

    @PostMapping("/purchase")
    public ResponseEntity<List<ProductPurchaseResponse>> purchaseProduct(
            @RequestBody List<ProductPurchaseRequest> purchaseRequests
    ){
        return ResponseEntity.ok(productService.purchaseProduct(purchaseRequests));
    }

    @GetMapping("/{product-id}")
    public ResponseEntity<ProductResponse> findById(
            @PathVariable("product-id") Integer productId
    ){
        return ResponseEntity.ok(productService.findById(productId));
    }

    @PostMapping
    public ResponseEntity<ProductPagination> findAll(@RequestBody SearchRequest searchRequest,
                                                     @RequestParam( defaultValue = "1") int pageNumber,
                                                     @RequestParam(defaultValue="8") int pageSize){
        return ResponseEntity.ok(productService.findAll(searchRequest,pageNumber,pageSize));
    }

    @PutMapping("/{product-id}")
    public ResponseEntity<Integer> updateProduct(@PathVariable("product-id") Integer productId,
                                                @RequestPart("productRequest") @Valid ProductRequest productRequest,
                                                @RequestPart("image") MultipartFile file) throws IOException {
        return  ResponseEntity.ok(productService.updateProduct(productId,productRequest,file));
    }

    @GetMapping("/getCount")
    public ResponseEntity<Long> getProductsCount(){
        return  ResponseEntity.ok(this.productService.getProductsCount());
    }

    @PostMapping("/getProductNameByIds")
    public ResponseEntity<Map<Integer,String>> getProductNameByIds(
            @RequestBody List<Integer> ids
    ){
        return ResponseEntity.ok(this.productService.getProductNameByIds(ids));
    }




}
