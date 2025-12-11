package com.ecommerce.product.service.impl;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.exception.NotFoundException;
import com.ecommerce.product.model.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = productRepository.save(modelMapper.map(productRequest, Product.class));
        return modelMapper.map(product, ProductResponse.class);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product product = productRepository
                .findById(id)
                .map((p) -> {
                    productRequest.setId(id);
                    return modelMapper.map(productRequest, Product.class);
                })
                .orElseThrow(() -> new NotFoundException("Product not found"));

        return modelMapper.map(productRepository.save(product), ProductResponse.class);
    }

    @Override
    public List<ProductResponse> getProducts() {
        List<Product> products = productRepository.findByActiveTrue();
        return products
                .stream()
                .map((product -> modelMapper.map(product, ProductResponse.class)))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.findById(id)
                .map(product1 -> {
                    product1.setActive(false);
                    return productRepository.save(product1);
                })
                .orElseThrow(() -> new NotFoundException("Product not found"));

    }

    @Override
    public List<ProductResponse> searchProducts(String search) {
        return productRepository
                .searchProducts(search)
                .stream()
                .map(product -> modelMapper.map(product, ProductResponse.class))
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        return modelMapper.map(product, ProductResponse.class);
    }
}
