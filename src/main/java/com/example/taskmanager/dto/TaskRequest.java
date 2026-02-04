package com.example.taskmanager.dto;

import com.example.taskmanager.model.Status;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public class TaskRequest {

    @NotBlank
    @Size(min=3, max=200)
    private String title;

    @Size(max=2000)
    private String description;

    private Status status = Status.TODO;

    @Min(1) @Max(5)
    private Integer priority = 3;

    private LocalDate dueDate;

    private List<@Pattern(regexp="^[\\w-]+$", message="tags must be alphanumeric/hyphen/underscore") String> tags;

    private String tagsCsv;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public String getTagsCsv() { return tagsCsv; }
    public void setTagsCsv(String tagsCsv) { this.tagsCsv = tagsCsv; }
}
