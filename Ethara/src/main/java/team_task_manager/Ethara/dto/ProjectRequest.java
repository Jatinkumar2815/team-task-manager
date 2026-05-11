package team_task_manager.Ethara.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import team_task_manager.Ethara.entity.Project;

import java.util.List;

@Data
public class ProjectRequest {
    @NotBlank(message = "Project name is required")
    @Size(max = 200)
    private String name;

    @Size(max = 1000)
    private String description;

    private Project.ProjectStatus status = Project.ProjectStatus.ACTIVE;

    private List<Long> memberIds;
}