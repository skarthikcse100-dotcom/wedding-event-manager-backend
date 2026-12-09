package com.wedding.eventmanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.CatalogCartItem;
import com.wedding.eventmanager.service.CatalogCartService;

import jakarta.validation.Valid;

/** Saved service selection of the catalog page, one list per customer. */
@RestController
@RequestMapping("/api/catalog-cart")
public class CatalogCartController {

    private final CatalogCartService cart;

    public CatalogCartController(CatalogCartService cart) {
        this.cart = cart;
    }

    @GetMapping("/{customerId}")
    public List<CatalogCartItem> get(@PathVariable String customerId) {
        return cart.get(customerId);
    }

    /** Body: the cart array exactly as React keeps it [{ serviceId, name, category, price, quantity }]. */
    @PutMapping("/{customerId}")
    public List<CatalogCartItem> save(@PathVariable String customerId,
                                      @Valid @RequestBody List<CatalogCartItem> items) {
        return cart.replace(customerId, items);
    }
}
