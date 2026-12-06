package com.example.demo.Service;

import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderDetail;
import com.example.demo.Entity.Product;
import com.example.demo.Repository.OrderDetailRepository;
import com.example.demo.Repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderDetailService {

    private final OrderDetailRepository orderDetailRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final ProductService productService;

    public OrderDetailService(OrderDetailRepository orderDetailRepository, OrderRepository orderRepository,
                              OrderService orderService, ProductService productService) {
        this.orderDetailRepository = orderDetailRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.productService = productService;
    }

    public List<OrderDetail> getAll() {
        return orderDetailRepository.findAll();
    }

    public OrderDetail getById(Long id) {
        return orderDetailRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ligne de commande " + id + " introuvable"));
    }

    @Transactional
    public OrderDetail add(Long orderId, OrderDetail detail) {
        Order order = orderService.getById(orderId);
        if (detail.getProduct() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le produit est obligatoire");
        }
        Product product = productService.getById(detail.getProduct().getId());
        checkQuantite(detail.getQuantite());

        OrderDetail newDetail = new OrderDetail();
        newDetail.setProduct(product);
        newDetail.setPrix(product.getPrice());
        newDetail.setQuantite(detail.getQuantite());
        newDetail.setOrder(order);
        order.getDetails().add(newDetail);

        newDetail = orderDetailRepository.save(newDetail);
        orderService.calculerTotaux(order);
        orderRepository.save(order);
        return newDetail;
    }

    @Transactional
    public OrderDetail update(Long id, OrderDetail detail) {
        OrderDetail existing = getById(id);
        checkQuantite(detail.getQuantite());
        if (detail.getProduct() != null) {
            Product product = productService.getById(detail.getProduct().getId());
            existing.setProduct(product);
            existing.setPrix(product.getPrice());
        }
        existing.setQuantite(detail.getQuantite());

        Order order = existing.getOrder();
        orderService.calculerTotaux(order);
        orderRepository.save(order);
        return existing;
    }

    @Transactional
    public void delete(Long id) {
        OrderDetail detail = getById(id);
        Order order = detail.getOrder();
        order.getDetails().remove(detail);
        orderService.calculerTotaux(order);
        orderRepository.save(order);
    }

    private void checkQuantite(Integer quantite) {
        if (quantite == null || quantite < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être supérieure à 0");
        }
    }
}
