package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.Vendor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VendorRepository extends JpaRepository<Vendor, String> {

    @Query("select e.id from Vendor e")
    List<String> findAllIds();

    boolean existsByEmailIgnoreCase(String email);

}
