package com.wedding.eventmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.ChecklistTask;
import com.wedding.eventmanager.service.TaskService;

import jakarta.validation.Valid;

/** Wedding checklist tasks. */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService tasks;

    public TaskController(TaskService tasks) {
        this.tasks = tasks;
    }

    @GetMapping
    public List<ChecklistTask> list(@RequestParam(required = false) String bookingId) {
        return tasks.findAll(bookingId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChecklistTask create(@Valid @RequestBody ChecklistTask task) {
        return tasks.create(task);
    }

    /** Ticks / unticks the task (toggleTask in React). */
    @PatchMapping("/{id}/toggle")
    public ChecklistTask toggle(@PathVariable String id) {
        return tasks.toggle(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        tasks.delete(id);
    }
}
