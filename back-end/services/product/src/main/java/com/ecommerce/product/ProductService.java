package com.ecommerce.product;

import com.ecommerce.category.Category;
import com.ecommerce.exception.ProductPurchaseException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper mapper;
    public Integer createProduct(ProductRequest productRequest, MultipartFile file) throws IOException {
        var product=mapper.toProduct(productRequest,file);
        log.info("{} final product",product);
        return productRepository.save(product).getId();
    }

    public List<ProductPurchaseResponse> purchaseProduct(List<ProductPurchaseRequest> purchaseRequests) {
//  get all product ID's from list
        var productIds=purchaseRequests.stream()
                .map(ProductPurchaseRequest ::productId)
                .toList();

        var storedProducts= productRepository.findAllByIdInOrderById(productIds);
        System.out.println(storedProducts);
//  when we dont have product to purchase in database
        if(productIds.size() !=storedProducts.size()){
            throw new ProductPurchaseException("One or more product does not exists");
        }
        var storedRequests=purchaseRequests.stream()
                .sorted(Comparator.comparing(ProductPurchaseRequest::productId))
                .toList();
        var purchaseProduct=new ArrayList<ProductPurchaseResponse>();
        for(int i=0;i<storedProducts.size();i++){
            var product=storedProducts.get(i);
            var productRequest=storedRequests.get(i);
            if(product.getAvailableQuantity()<productRequest.quantity()){
                throw  new ProductPurchaseException("Insufficient stock quantity for product");
            }
            var newQuantity=product.getAvailableQuantity()-productRequest.quantity();
            product.setAvailableQuantity(newQuantity);
            productRepository.save(product);
            purchaseProduct.add(mapper.toProductPurchaseResponse(product,productRequest.quantity()));
        }
        return purchaseProduct;
    }

    public ProductResponse findById(Integer productId) {
        return productRepository.findById(productId).map(
                mapper::toProductResponse
        ).orElseThrow(()-> new EntityNotFoundException("Product not found with ID:: "+productId));
    }

    public ProductPagination findAll(SearchRequest searchRequest,int pageNumber,int pageSize) {
        Pageable p= PageRequest.of(pageNumber-1,pageSize);
        Page<Product> products;
        if(searchRequest==null || searchRequest.name()==null  ||
           searchRequest.name().trim().isEmpty()){
            products=productRepository.findAll(p);
        }else{
            products=productRepository.getAllProductBySearch(p,searchRequest.name());
        }
        List<Product> productList=products.getContent();
        List<ProductResponse> productResponses= productList.stream().map(mapper::toProductResponse).collect(Collectors.toList());
        return  new ProductPagination(productResponses,
                products.getSize(),
                products.getNumber()+1,
                products.getTotalElements(),
                products.isLast(),
                products.getTotalPages());
    }

    public Integer updateProduct(Integer productId,ProductRequest productRequest, MultipartFile file) throws IOException {
        if(productRequest==null) throw new ProductPurchaseException("product request is empty");

        Product product = productRepository.findById(productId).orElseThrow(()-> new ProductPurchaseException("Product does not exists"));
        product.setName(productRequest.name());
        product.setAvailableQuantity(productRequest.availableQuantity());
        product.setCategory(Category.builder().id(productRequest.categoryId()).build());
        product.setDescription(productRequest.description());
        product.setPrice(productRequest.price());
        product.setRating(productRequest.rating());
        product.setImage(file.getBytes());

        return productRepository.save(product).getId();
    }

    public long getProductsCount(){
        return this.productRepository.getProductsCount();
    }

    public Map<Integer,String> getProductNameByIds(List<Integer> ids){
        List<Object[]> results= this.productRepository.getProductNameByIds(ids);
        return results.stream()
                .collect(Collectors.toMap(
                        result->(Integer) result[0],
                        result ->(String) result[1]
                ));
    }
}
