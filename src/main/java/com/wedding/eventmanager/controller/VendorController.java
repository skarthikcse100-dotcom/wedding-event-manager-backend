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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.Vendor;
import com.wedding.eventmanager.service.VendorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {

    private final VendorService vendors;

    public VendorController(VendorService vendors) {
        this.vendors = vendors;
    }

    @GetMapping
    public List<Vendor> list() {
        return vendors.findAll();
    }

    @GetMapping("/{id}")
    public Vendor get(@PathVariable String id) {
        return vendors.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vendor create(@Valid @RequestBody Vendor vendor) {
        return vendors.create(vendor);
    }

    @PutMapping("/{id}")
    public Vendor update(@PathVariable String id, @RequestBody Vendor patch) {
        return vendors.update(id, patch);
    }

    @PatchMapping("/{id}")
    public Vendor patch(@PathVariable String id, @RequestBody Vendor patch) {
        return vendors.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        vendors.delete(id);
    }
}
