package team_task_manager.Ethara.controller;

import team_task_manager.Ethara.entity.Task;
import team_task_manager.Ethara.entity.User;
import team_task_manager.Ethara.repository.ProjectRepository;
import team_task_manager.Ethara.repository.TaskRepository;
import team_task_manager.Ethara.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow();
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(Authentication auth) {
        User user = getCurrentUser(auth);

        List<Task> allTasks;
        long totalProjects;

        if (user.getRole() == User.Role.ADMIN) {
            allTasks = taskRepository.findAll();
            totalProjects = projectRepository.count();
        } else {
            allTasks = taskRepository.findTasksInUserProjects(user);
            totalProjects = projectRepository.countProjectsForUser(user);
        }

        long totalTasks = allTasks.size();
        long doneTasks = allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.DONE).count();
        long inProgressTasks = allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.IN_PROGRESS).count();
        long todoTasks = allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.TODO).count();
        long overdueTasks = allTasks.stream()
                .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()) && t.getStatus() != Task.TaskStatus.DONE)
                .count();

        // Task status breakdown
        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        statusBreakdown.put("TODO", todoTasks);
        statusBreakdown.put("IN_PROGRESS", inProgressTasks);
        statusBreakdown.put("IN_REVIEW", allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.IN_REVIEW).count());
        statusBreakdown.put("DONE", doneTasks);

        // Priority breakdown
        Map<String, Long> priorityBreakdown = new LinkedHashMap<>();
        for (Task.Priority p : Task.Priority.values()) {
            long count = allTasks.stream().filter(t -> t.getPriority() == p).count();
            priorityBreakdown.put(p.name(), count);
        }

        // Recent tasks (last 5)
        List<Map<String, Object>> recentTasks = allTasks.stream()
                .sorted(Comparator.comparing(Task::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(this::mapTask)
                .collect(Collectors.toList());

        // Overdue tasks
        List<Map<String, Object>> overdueList = allTasks.stream()
                .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()) && t.getStatus() != Task.TaskStatus.DONE)
                .map(this::mapTask)
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProjects", totalProjects);
        stats.put("totalTasks", totalTasks);
        stats.put("completedTasks", doneTasks);
        stats.put("inProgressTasks", inProgressTasks);
        stats.put("overdueTasks", overdueTasks);
        stats.put("todoTasks", todoTasks);
        stats.put("completionRate", totalTasks > 0 ? (doneTasks * 100.0 / totalTasks) : 0);
        stats.put("statusBreakdown", statusBreakdown);
        stats.put("priorityBreakdown", priorityBreakdown);
        stats.put("recentTasks", recentTasks);
        stats.put("overdueTasksList", overdueList);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users.stream().map(u -> Map.of(
                "id", u.getId(),
                "name", u.getName(),
                "email", u.getEmail(),
                "role", u.getRole(),
                "createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : ""
        )).collect(Collectors.toList()));
    }

    @GetMapping("/users/all")
    public ResponseEntity<?> getAllUsersBasic() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users.stream().map(u -> Map.of(
                "id", u.getId(),
                "name", u.getName(),
                "email", u.getEmail(),
                "role", u.getRole()
        )).collect(Collectors.toList()));
    }

    private Map<String, Object> mapTask(Task t) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("status", t.getStatus());
        m.put("priority", t.getPriority());
        m.put("dueDate", t.getDueDate());
        m.put("overdue", t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()) && t.getStatus() != Task.TaskStatus.DONE);
        m.put("project", Map.of("id", t.getProject().getId(), "name", t.getProject().getName()));
        if (t.getAssignee() != null) {
            m.put("assignee", Map.of("id", t.getAssignee().getId(), "name", t.getAssignee().getName()));
        }
        return m;
    }
}