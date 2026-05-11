package team_task_manager.Ethara.controller;

import team_task_manager.Ethara.dto.ProjectRequest;
import team_task_manager.Ethara.entity.Project;
import team_task_manager.Ethara.entity.Task;
import team_task_manager.Ethara.entity.User;
import team_task_manager.Ethara.repository.TaskRepository;
import team_task_manager.Ethara.repository.UserRepository;
import team_task_manager.Ethara.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/projects")
@CrossOrigin(origins = "*")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow();
    }

    @PostMapping
    public ResponseEntity<?> createProject(@Valid @RequestBody ProjectRequest request, Authentication auth) {
        try {
            Project project = projectService.createProject(request, getCurrentUser(auth));
            return ResponseEntity.status(HttpStatus.CREATED).body(mapProject(project));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllProjects(Authentication auth) {
        List<Project> projects = projectService.getProjectsForUser(getCurrentUser(auth));
        return ResponseEntity.ok(projects.stream().map(this::mapProject).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProject(@PathVariable Long id, Authentication auth) {
        try {
            Project project = projectService.getProjectById(id, getCurrentUser(auth));
            return ResponseEntity.ok(mapProjectDetailed(project));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id,
                                           @Valid @RequestBody ProjectRequest request,
                                           Authentication auth) {
        try {
            Project project = projectService.updateProject(id, request, getCurrentUser(auth));
            return ResponseEntity.ok(mapProject(project));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id, Authentication auth) {
        try {
            projectService.deleteProject(id, getCurrentUser(auth));
            return ResponseEntity.ok(Map.of("message", "Project deleted successfully"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<?> addMember(@PathVariable Long id, @PathVariable Long userId, Authentication auth) {
        try {
            Project project = projectService.addMember(id, userId, getCurrentUser(auth));
            return ResponseEntity.ok(mapProject(project));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<?> removeMember(@PathVariable Long id, @PathVariable Long userId, Authentication auth) {
        try {
            Project project = projectService.removeMember(id, userId, getCurrentUser(auth));
            return ResponseEntity.ok(mapProject(project));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/tasks")
    public ResponseEntity<?> getProjectTasks(@PathVariable Long id, Authentication auth) {
        try {
            Project project = projectService.getProjectById(id, getCurrentUser(auth));
            List<Task> tasks = taskRepository.findByProjectId(id);
            return ResponseEntity.ok(tasks.stream().map(this::mapTask).collect(Collectors.toList()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Mapping helpers
    private Map<String, Object> mapProject(Project p) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("description", p.getDescription());
        m.put("status", p.getStatus());
        m.put("owner", mapUser(p.getOwner()));
        m.put("memberCount", p.getMembers().size());
        m.put("createdAt", p.getCreatedAt());
        return m;
    }

    private Map<String, Object> mapProjectDetailed(Project p) {
        Map<String, Object> m = mapProject(p);
        m.put("members", p.getMembers().stream().map(this::mapUser).collect(Collectors.toList()));
        m.put("taskCount", taskRepository.findByProjectId(p.getId()).size());
        return m;
    }

    private Map<String, Object> mapUser(User u) {
        return Map.of("id", u.getId(), "name", u.getName(), "email", u.getEmail(), "role", u.getRole());
    }

    private Map<String, Object> mapTask(Task t) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("status", t.getStatus());
        m.put("priority", t.getPriority());
        m.put("dueDate", t.getDueDate());
        if (t.getAssignee() != null) m.put("assignee", mapUser(t.getAssignee()));
        return m;
    }
}