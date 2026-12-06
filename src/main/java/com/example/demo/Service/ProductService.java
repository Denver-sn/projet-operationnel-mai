package com.example.demo.Service;

import com.example.demo.Entity.Product;
import com.example.demo.Repository.OrderDetailRepository;
import com.example.demo.Repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderDetailRepository orderDetailRepository;

    public ProductService(ProductRepository productRepository, OrderDetailRepository orderDetailRepository) {
        this.productRepository = productRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit " + id + " introuvable"));
    }

    public Product add(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }

    public Product update(Long id, Product product) {
        Product existing = getById(id);
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        Product product = getById(id);
        if (orderDetailRepository.existsByProductId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce produit est dans une commande, il ne peut pas être supprimé");
        }
        productRepository.delete(product);
    }
}
