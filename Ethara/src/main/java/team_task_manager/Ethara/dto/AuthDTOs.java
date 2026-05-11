package team_task_manager.Ethara.dto;



import team_task_manager.Ethara.entity.Project;
import team_task_manager.Ethara.entity.Task;
import team_task_manager.Ethara.entity.User;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ========== AUTH DTOs ==========

public class AuthDTOs {

    @Data
    public static class SignupRequest {
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 50, message = "Password must be 6-50 characters")
        private String password;

        private User.Role role = User.Role.MEMBER;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String type = "Bearer";
        private Long id;
        private String name;
        private String email;
        private String role;

        public AuthResponse(String token, Long id, String name, String email, String role) {
            this.token = token;
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }
}

// ========== PROJECT DTOs ==========

class ProjectDTOs {

    @Data
    public static class ProjectRequest {
        @NotBlank(message = "Project name is required")
        @Size(max = 200)
        private String name;

        @Size(max = 1000)
        private String description;

        private Project.ProjectStatus status = Project.ProjectStatus.ACTIVE;

        private List<Long> memberIds;
    }

    @Data
    public static class ProjectResponse {
        private Long id;
        private String name;
        private String description;
        private String status;
        private UserSummary owner;
        private List<UserSummary> members;
        private int taskCount;
        private LocalDateTime createdAt;
    }
}

// ========== TASK DTOs ==========

class TaskDTOs {

    @Data
    public static class TaskRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 300)
        private String title;

        @Size(max = 2000)
        private String description;

        private Task.TaskStatus status = Task.TaskStatus.TODO;

        private Task.Priority priority = Task.Priority.MEDIUM;

        private LocalDate dueDate;

        private Long assigneeId;

        @NotNull(message = "Project ID is required")
        private Long projectId;
    }

    @Data
    public static class TaskResponse {
        private Long id;
        private String title;
        private String description;
        private String status;
        private String priority;
        private LocalDate dueDate;
        private boolean overdue;
        private UserSummary assignee;
        private UserSummary createdBy;
        private ProjectSummary project;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}

// ========== SHARED SUMMARIES ==========

@Data
class UserSummary {
    private Long id;
    private String name;
    private String email;
    private String role;
}

@Data
class ProjectSummary {
    private Long id;
    private String name;
    private String status;
}

// ========== DASHBOARD ==========

@Data
class DashboardStats {
    private long totalProjects;
    private long totalTasks;
    private long openTasks;
    private long overdueTasks;
    private long completedTasks;
    private List<TaskDTOs.TaskResponse> recentTasks;
    private List<TaskDTOs.TaskResponse> overduedTasksList;
}