package com.example.backend;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin
public class TaskController {

    record Task(Integer id, String title, String status) {}

    private final List<Task> tasks = new ArrayList<>();

    public TaskController() {
        tasks.add(new Task(1, "Draft DB schema", "todo"));
        tasks.add(new Task(2, "Build Kanban UI", "done"));
    }

    @GetMapping
    public List<Task> getTasks() {
        return tasks;
    }

    @PostMapping
    public ResponseEntity<Task> addTask(@RequestBody Task input) {
        if (input.title() == null || input.title().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Task newTask = new Task(tasks.size() + 1, input.title(), "todo");
        tasks.add(newTask);
        return ResponseEntity.status(201).body(newTask);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateTaskStatus(
            @PathVariable Integer id,
            @RequestHeader(value = "x-user-role", required = false) String role,
            @RequestBody Task input) {

        if (!"Employee".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Forbidden: Employee role required");
        }

        for (int i = 0; i < tasks.size(); i++) {
            Task current = tasks.get(i);
            if (current.id().equals(id)) {
                String newStatus = (input.status() != null && !input.status().isBlank())
                        ? input.status()
                        : current.status();
                Task updated = new Task(current.id(), current.title(), newStatus);
                tasks.set(i, updated);
                return ResponseEntity.ok(updated);
            }
        }

        return ResponseEntity.notFound().build();
    }
}
