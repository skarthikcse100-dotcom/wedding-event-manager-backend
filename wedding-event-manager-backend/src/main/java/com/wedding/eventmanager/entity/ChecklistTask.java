package com.wedding.eventmanager.entity;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "checklist_tasks")
public class ChecklistTask {

    @Id
    @Column(length = 20)
    private String id;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String bookingId;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "completed", nullable = false)
    private boolean done = false;

    public ChecklistTask() {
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    /** The React checklist form sends dueDate as "" when no date is picked; treat that as null. */
    @JsonSetter("dueDate")
    public void setDueDate(String value) {
        this.dueDate = (value == null || value.isBlank()) ? null : LocalDate.parse(value.trim());
    }

    public void assignDueDate(LocalDate value) {
        this.dueDate = value;
    }

}
