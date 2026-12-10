package com.wedding.eventmanager.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.ServiceOffering;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.ServiceOfferingRepository;
import com.wedding.eventmanager.repository.VendorRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class ServiceOfferingService {

    private final ServiceOfferingRepository services;
    private final VendorRepository vendors;

    public ServiceOfferingService(ServiceOfferingRepository services, VendorRepository vendors) {
        this.services = services;
        this.vendors = vendors;
    }

    /** vendorId and category are optional filters. */
    @Transactional(readOnly = true)
    public List<ServiceOffering> findAll(String vendorId, String category) {
        List<ServiceOffering> result = new ArrayList<>(
                vendorId == null || vendorId.isBlank() ? services.findAll() : services.findByVendorId(vendorId));
        if (category != null && !category.isBlank() && !"All".equalsIgnoreCase(category)) {
            result.removeIf(s -> !category.equalsIgnoreCase(s.getCategory()));
        }
        result.sort(IdUtil.byId(ServiceOffering::getId));
        return result;
    }

    @Transactional(readOnly = true)
    public ServiceOffering get(String id) {
        return services.findById(id).orElseThrow(() -> ApiException.notFound("Service not found: " + id));
    }

    @Transactional
    public ServiceOffering create(ServiceOffering input) {
        if (!vendors.existsById(input.getVendorId())) {
            throw ApiException.badRequest("Vendor not found: " + input.getVendorId());
        }
        input.setId(IdUtil.next("SVC", services.findAllIds()));
        if (input.getUnit() == null || input.getUnit().isBlank()) {
            input.setUnit("package");
        }
        return services.save(input);
    }

    @Transactional
    public ServiceOffering update(String id, ServiceOffering patch) {
        ServiceOffering service = get(id);
        if (patch.getName() != null && !patch.getName().isBlank()) {
            service.setName(patch.getName().trim());
        }
        if (patch.getCategory() != null && !patch.getCategory().isBlank()) {
            service.setCategory(patch.getCategory());
        }
        if (patch.getPrice() != null) {
            service.setPrice(patch.getPrice());
        }
        if (patch.getUnit() != null && !patch.getUnit().isBlank()) {
            service.setUnit(patch.getUnit());
        }
        if (patch.getDescription() != null) {
            service.setDescription(patch.getDescription());
        }
        if (patch.getVendorId() != null && !patch.getVendorId().isBlank()) {
            if (!vendors.existsById(patch.getVendorId())) {
                throw ApiException.badRequest("Vendor not found: " + patch.getVendorId());
            }
            service.setVendorId(patch.getVendorId());
        }
        return services.save(service);
    }

    @Transactional
    public void delete(String id) {
        if (!services.existsById(id)) {
            throw ApiException.notFound("Service not found: " + id);
        }
        services.deleteById(id);
    }
}
