package com.example.demo.Controller;

import com.example.demo.Entity.OrderDetail;
import com.example.demo.Service.OrderDetailService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-details")
public class OrderDetailController {

    private final OrderDetailService orderDetailService;

    public OrderDetailController(OrderDetailService orderDetailService) {
        this.orderDetailService = orderDetailService;
    }

    @GetMapping
    public List<OrderDetail> getAll() {
        return orderDetailService.getAll();
    }

    @GetMapping("/{id}")
    public OrderDetail getById(@PathVariable Long id) {
        return orderDetailService.getById(id);
    }

    @PostMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDetail add(@PathVariable Long orderId, @RequestBody OrderDetail detail) {
        return orderDetailService.add(orderId, detail);
    }

    @PutMapping("/{id}")
    public OrderDetail update(@PathVariable Long id, @RequestBody OrderDetail detail) {
        return orderDetailService.update(id, detail);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        orderDetailService.delete(id);
    }
}
