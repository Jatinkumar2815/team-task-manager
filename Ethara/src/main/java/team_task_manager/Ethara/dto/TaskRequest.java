package team_task_manager.Ethara.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class TaskRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 300)
    private String title;

    @Size(max = 2000)
    private String description;

    private team_task_manager.Ethara.entity.Task.TaskStatus status = team_task_manager.Ethara.entity.Task.TaskStatus.TODO;

    private team_task_manager.Ethara.entity.Task.Priority priority = team_task_manager.Ethara.entity.Task.Priority.MEDIUM;

    private LocalDate dueDate;

    private Long assigneeId;

    @NotNull(message = "Project ID is required")
    private Long projectId;
}