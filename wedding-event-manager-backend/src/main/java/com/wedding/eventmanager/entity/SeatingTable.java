package com.wedding.eventmanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "seating_tables")
public class SeatingTable {

    @Id
    @Column(length = 20)
    private String id;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String bookingId;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String name;

    @Min(1)
    private Integer capacity = 10;

    public SeatingTable() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

}
