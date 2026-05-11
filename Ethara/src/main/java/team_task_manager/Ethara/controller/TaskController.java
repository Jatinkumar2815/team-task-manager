 package team_task_manager.Ethara.controller;

import team_task_manager.Ethara.dto.TaskRequest;
import team_task_manager.Ethara.entity.Task;
import team_task_manager.Ethara.entity.User;
import team_task_manager.Ethara.repository.UserRepository;
import team_task_manager.Ethara.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow();
    }

    @PostMapping
    public ResponseEntity<?> createTask(@Valid @RequestBody TaskRequest request, Authentication auth) {
        try {
            Task task = taskService.createTask(request, getCurrentUser(auth));
            return ResponseEntity.status(HttpStatus.CREATED).body(mapTask(task));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllTasks(Authentication auth) {
        List<Task> tasks = taskService.getTasksForUser(getCurrentUser(auth));
        return ResponseEntity.ok(tasks.stream().map(this::mapTask).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTask(@PathVariable Long id, Authentication auth) {
        try {
            Task task = taskService.getTaskById(id, getCurrentUser(auth));
            return ResponseEntity.ok(mapTask(task));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id,
                                        @Valid @RequestBody TaskRequest request,
                                        Authentication auth) {
        try {
            Task task = taskService.updateTask(id, request, getCurrentUser(auth));
            return ResponseEntity.ok(mapTask(task));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateTaskStatus(@PathVariable Long id,
                                              @RequestBody Map<String, String> body,
                                              Authentication auth) {
        try {
            Task.TaskStatus status = Task.TaskStatus.valueOf(body.get("status"));
            Task task = taskService.updateTaskStatus(id, status, getCurrentUser(auth));
            return ResponseEntity.ok(mapTask(task));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status value"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id, Authentication auth) {
        try {
            taskService.deleteTask(id, getCurrentUser(auth));
            return ResponseEntity.ok(Map.of("message", "Task deleted successfully"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/overdue")
    public ResponseEntity<?> getOverdueTasks(Authentication auth) {
        List<Task> tasks = taskService.getOverdueTasksForUser(getCurrentUser(auth));
        return ResponseEntity.ok(tasks.stream().map(this::mapTask).collect(Collectors.toList()));
    }

    private Map<String, Object> mapTask(Task t) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("description", t.getDescription());
        m.put("status", t.getStatus());
        m.put("priority", t.getPriority());
        m.put("dueDate", t.getDueDate());
        m.put("overdue", t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()) && t.getStatus() != Task.TaskStatus.DONE);
        m.put("createdAt", t.getCreatedAt());
        m.put("updatedAt", t.getUpdatedAt());
        m.put("project", Map.of("id", t.getProject().getId(), "name", t.getProject().getName()));
        if (t.getAssignee() != null) {
            m.put("assignee", Map.of("id", t.getAssignee().getId(), "name", t.getAssignee().getName(), "email", t.getAssignee().getEmail()));
        }
        m.put("createdBy", Map.of("id", t.getCreatedBy().getId(), "name", t.getCreatedBy().getName()));
        return m;
    }
}