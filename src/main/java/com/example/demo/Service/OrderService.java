package com.example.demo.Service;

import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderDetail;
import com.example.demo.Entity.Product;
import com.example.demo.Repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ClientService clientService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ClientService clientService, ProductService productService) {
        this.orderRepository = orderRepository;
        this.clientService = clientService;
        this.productService = productService;
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande " + id + " introuvable"));
    }

    @Transactional
    public Order add(Order order) {
        checkClient(order);
        Order newOrder = new Order();
        newOrder.setClient(clientService.getById(order.getClient().getId()));
        newOrder.setDate(order.getDate() != null ? order.getDate() : LocalDateTime.now());
        setDetails(newOrder, order.getDetails());
        return orderRepository.save(newOrder);
    }

    @Transactional
    public Order update(Long id, Order order) {
        Order existing = getById(id);
        checkClient(order);
        existing.setClient(clientService.getById(order.getClient().getId()));
        if (order.getDate() != null) {
            existing.setDate(order.getDate());
        }
        existing.getDetails().clear();
        setDetails(existing, order.getDetails());
        return orderRepository.save(existing);
    }

    public void delete(Long id) {
        orderRepository.delete(getById(id));
    }

    // quantity et totalPrice sont calculés à partir des lignes de la commande
    public void calculerTotaux(Order order) {
        int quantity = 0;
        double total = 0;
        for (OrderDetail detail : order.getDetails()) {
            quantity += detail.getQuantite();
            total += detail.getPrix() * detail.getQuantite();
        }
        order.setQuantity(quantity);
        order.setTotalPrice(total);
    }

    private void setDetails(Order order, List<OrderDetail> lignes) {
        if (lignes == null || lignes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La commande doit avoir au moins un produit");
        }
        for (OrderDetail ligne : new ArrayList<>(lignes)) {
            if (ligne.getQuantite() == null || ligne.getQuantite() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être supérieure à 0");
            }
            if (ligne.getProduct() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chaque ligne doit avoir un produit");
            }
            Product product = productService.getById(ligne.getProduct().getId());
            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setPrix(product.getPrice());
            detail.setQuantite(ligne.getQuantite());
            detail.setOrder(order);
            order.getDetails().add(detail);
        }
        calculerTotaux(order);
    }

    private void checkClient(Order order) {
        if (order.getClient() == null || order.getClient().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le client est obligatoire");
        }
    }
}
