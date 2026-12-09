package com.wedding.eventmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.ServiceOffering;
import com.wedding.eventmanager.service.ServiceOfferingService;

import jakarta.validation.Valid;

/** The service catalog (decor, catering, photography, CCTV, invitations). */
@RestController
@RequestMapping("/api/services")
public class ServiceOfferingController {

    private final ServiceOfferingService services;

    public ServiceOfferingController(ServiceOfferingService services) {
        this.services = services;
    }

    @GetMapping
    public List<ServiceOffering> list(@RequestParam(required = false) String vendorId,
                                      @RequestParam(required = false) String category) {
        return services.findAll(vendorId, category);
    }

    @GetMapping("/{id}")
    public ServiceOffering get(@PathVariable String id) {
        return services.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceOffering create(@Valid @RequestBody ServiceOffering service) {
        return services.create(service);
    }

    @PutMapping("/{id}")
    public ServiceOffering update(@PathVariable String id, @RequestBody ServiceOffering patch) {
        return services.update(id, patch);
    }

    @PatchMapping("/{id}")
    public ServiceOffering patch(@PathVariable String id, @RequestBody ServiceOffering patch) {
        return services.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        services.delete(id);
    }
}
