package com.wedding.eventmanager.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.CatalogCartItem;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.CatalogCartItemRepository;
import com.wedding.eventmanager.repository.UserRepository;

/**
 * Backs the "Save selection" button of the catalog page (update({ catalogCart: cart }) in React).
 * The saved selection is kept per customer.
 */
@Service
public class CatalogCartService {

    private final CatalogCartItemRepository cart;
    private final UserRepository users;

    public CatalogCartService(CatalogCartItemRepository cart, UserRepository users) {
        this.cart = cart;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<CatalogCartItem> get(String customerId) {
        return cart.findByCustomerIdOrderByIdAsc(customerId);
    }

    /** Replaces the whole saved selection of this customer. */
    @Transactional
    public List<CatalogCartItem> replace(String customerId, List<CatalogCartItem> items) {
        if (!users.existsById(customerId)) {
            throw ApiException.notFound("User not found: " + customerId);
        }
        cart.deleteByCustomerId(customerId);
        cart.flush();
        List<CatalogCartItem> saved = new ArrayList<>();
        for (CatalogCartItem item : items) {
            if (item.getServiceId() == null || item.getServiceId().isBlank() || item.getPrice() == null) {
                throw ApiException.badRequest("Each cart item needs a serviceId and a price");
            }
            item.setId(null);
            item.setCustomerId(customerId);
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                item.setQuantity(1);
            }
            saved.add(cart.save(item));
        }
        return saved;
    }
}
