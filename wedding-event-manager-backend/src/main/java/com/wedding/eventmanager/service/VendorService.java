package com.wedding.eventmanager.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.Vendor;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.ServiceOfferingRepository;
import com.wedding.eventmanager.repository.VendorRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class VendorService {

    private final VendorRepository vendors;
    private final ServiceOfferingRepository services;

    public VendorService(VendorRepository vendors, ServiceOfferingRepository services) {
        this.vendors = vendors;
        this.services = services;
    }

    @Transactional(readOnly = true)
    public List<Vendor> findAll() {
        List<Vendor> all = new ArrayList<>(vendors.findAll());
        all.sort(IdUtil.byId(Vendor::getId));
        return all;
    }

    @Transactional(readOnly = true)
    public Vendor get(String id) {
        return vendors.findById(id).orElseThrow(() -> ApiException.notFound("Vendor not found: " + id));
    }

    @Transactional
    public Vendor create(Vendor input) {
        input.setId(IdUtil.next("V", vendors.findAllIds()));
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("Active");
        }
        return vendors.save(input);
    }

    @Transactional
    public Vendor update(String id, Vendor patch) {
        Vendor vendor = get(id);
        if (patch.getName() != null && !patch.getName().isBlank()) {
            vendor.setName(patch.getName().trim());
        }
        if (patch.getCategory() != null && !patch.getCategory().isBlank()) {
            vendor.setCategory(patch.getCategory());
        }
        if (patch.getEmail() != null) {
            vendor.setEmail(patch.getEmail().trim());
        }
        if (patch.getPhone() != null) {
            vendor.setPhone(patch.getPhone().trim());
        }
        if (patch.getPlace() != null) {
            vendor.setPlace(patch.getPlace().trim());
        }
        if (patch.getStatus() != null && !patch.getStatus().isBlank()) {
            vendor.setStatus(patch.getStatus());
        }
        return vendors.save(vendor);
    }

    /** Deleting a vendor also deletes its services (same as deleteVendor in the React AppContext). */
    @Transactional
    public void delete(String id) {
        if (!vendors.existsById(id)) {
            throw ApiException.notFound("Vendor not found: " + id);
        }
        services.deleteByVendorId(id);
        vendors.deleteById(id);
    }
}
