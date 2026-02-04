package com.example.taskmanager.dto;

import com.example.taskmanager.model.Status;

import java.time.LocalDate;
import java.util.Set;

public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private Status status;
    private Integer priority;
    private LocalDate dueDate;
    private Set<String> tags;
    private String slug;

    public TaskResponse(Long id, String title, String description, Status status, Integer priority, LocalDate dueDate, Set<String> tags, String slug) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.tags = tags;
        this.slug = slug;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Status getStatus() { return status; }
    public Integer getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public Set<String> getTags() { return tags; }
    public String getSlug() { return slug; }
}
