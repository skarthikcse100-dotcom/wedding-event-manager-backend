package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.CatalogCartItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogCartItemRepository extends JpaRepository<CatalogCartItem, Long> {

    List<CatalogCartItem> findByCustomerIdOrderByIdAsc(String customerId);

    void deleteByCustomerId(String customerId);

}
