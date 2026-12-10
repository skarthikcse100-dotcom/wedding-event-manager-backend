package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.ServiceOffering;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, String> {

    @Query("select e.id from ServiceOffering e")
    List<String> findAllIds();

    List<ServiceOffering> findByVendorId(String vendorId);

    void deleteByVendorId(String vendorId);

}
