package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest productRequest);

    ProductResponse updateProduct(Long id, ProductRequest productRequest);

    List<ProductResponse> getProducts();

    void deleteProduct(Long id);

    List<ProductResponse> searchProducts(String keyword);

    ProductResponse getProductById(Long id);
}
