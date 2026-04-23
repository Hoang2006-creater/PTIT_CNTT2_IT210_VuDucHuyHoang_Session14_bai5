package com.attraction.session14_bai05.service;

import com.attraction.session14_bai05.model.ProductView;
import com.attraction.session14_bai05.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductView> listProducts() {
        return productRepository.findAll();
    }
}

