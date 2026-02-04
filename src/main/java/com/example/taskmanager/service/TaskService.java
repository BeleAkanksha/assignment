package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.model.Status;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repo;

    private final ArrayBlockingQueue<Long> recentCreatedQueue = new ArrayBlockingQueue<>(100);

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public TaskResponse create(TaskRequest req) {
        Task task = new Task();
        task.setTitle(normalizeTitle(req.getTitle()));
        task.setDescription(safeTrim(req.getDescription()));
        task.setStatus(req.getStatus() == null ? Status.TODO : req.getStatus());
        task.setPriority(req.getPriority() == null ? 3 : req.getPriority());
        task.setDueDate(req.getDueDate());

        Set<String> tagSet = new HashSet<>();
        if (req.getTags() != null) {
            tagSet.addAll(req.getTags().stream().map(this::normalizeTag).collect(Collectors.toSet()));
        }
        if (req.getTagsCsv() != null && !req.getTagsCsv().isBlank()) {
            String[] arr = req.getTagsCsv().split(",");
            for (String t : arr) {
                tagSet.add(normalizeTag(t));
            }
        }
        task.setTags(tagSet);

        Task saved = repo.save(task);
        recentCreatedQueue.offer(saved.getId());
        return toResponse(saved);
    }

    public List<TaskResponse> listAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    public TaskResponse get(Long id) {
        return toResponse(find(id));
    }

    public TaskResponse update(Long id, TaskRequest req) {
        Task existing = find(id);

        existing.setTitle(normalizeTitle(req.getTitle()));
        existing.setDescription(safeTrim(req.getDescription()));
        existing.setStatus(req.getStatus() == null ? existing.getStatus() : req.getStatus());
        existing.setPriority(req.getPriority() == null ? existing.getPriority() : req.getPriority());
        existing.setDueDate(req.getDueDate());

        Set<String> tagSet = new HashSet<>();
        if (req.getTags() != null) {
            tagSet.addAll(req.getTags().stream().map(this::normalizeTag).collect(Collectors.toSet()));
        }
        if (req.getTagsCsv() != null && !req.getTagsCsv().isBlank()) {
            String[] arr = req.getTagsCsv().split(",");
            for (String t : arr) {
                tagSet.add(normalizeTag(t));
            }
        }
        if (!tagSet.isEmpty()) {
            existing.setTags(tagSet);
        }

        return toResponse(repo.save(existing));
    }

    public void delete(Long id) {
        Task t = find(id);
        repo.delete(t);
    }

    public Map<Status, Long> statsByStatus() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));
    }

    public Optional<Long> peekRecentCreated() {
        Long v = recentCreatedQueue.peek();
        return Optional.ofNullable(v);
    }

    public Optional<Long> pollRecentCreated() {
        Long v = recentCreatedQueue.poll();
        return Optional.ofNullable(v);
    }

    public List<TaskResponse> upcomingRecommendations() {
        PriorityQueue<Task> pq = new PriorityQueue<>(Comparator
                .comparing((Task t) -> Optional.ofNullable(t.getDueDate()).orElse(LocalDate.MAX))
                .thenComparing(Task::getPriority));

        pq.addAll(repo.findAll());

        List<TaskResponse> result = new ArrayList<>();
        int limit = Math.min(pq.size(), 5);
        for (int i = 0; i < limit; i++) {
            result.add(toResponse(pq.poll()));
        }
        return result;
    }

    // -------- Helpers --------
    private String safeTrim(String s) {
        return (s == null) ? null : s.trim().replaceAll("\\s+", " ");
    }

    private String normalizeTitle(String title) {
        String t = safeTrim(title);
        if (t == null) return null;
        String noDia = Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String[] words = noDia.toLowerCase().split(" ");
        for (int i = 0; i < words.length; i++) {
            if (!words[i].isBlank()) {
                words[i] = words[i].substring(0,1).toUpperCase() + words[i].substring(1);
            }
        }
        return String.join(" ", words);
    }

    private String makeSlug(String title) {
        if (title == null) return null;
        String noDia = Normalizer.normalize(title, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noDia.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private String normalizeTag(String tag) {
        return tag == null ? null : tag.trim().toLowerCase().replaceAll("[^\\w-]", "");
    }

    private Task find(Long id) {
        return repo.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Task not found: " + id));
    }

    private TaskResponse toResponse(Task t) {
        return new TaskResponse(
                t.getId(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getPriority(),
                t.getDueDate(),
                t.getTags(),
                makeSlug(t.getTitle())
        );
    }
}
