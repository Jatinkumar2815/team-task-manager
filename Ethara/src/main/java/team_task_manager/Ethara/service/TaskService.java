package team_task_manager.Ethara.service;

import team_task_manager.Ethara.dto.TaskRequest;
import team_task_manager.Ethara.entity.Project;
import team_task_manager.Ethara.entity.Task;
import team_task_manager.Ethara.entity.User;
import team_task_manager.Ethara.repository.ProjectRepository;
import team_task_manager.Ethara.repository.TaskRepository;
import team_task_manager.Ethara.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    public Task createTask(TaskRequest request, User currentUser) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new NoSuchElementException("Project not found"));

        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new NoSuchElementException("Assignee not found"));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : Task.TaskStatus.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : Task.Priority.MEDIUM)
                .dueDate(request.getDueDate())
                .project(project)
                .assignee(assignee)
                .createdBy(currentUser)
                .build();

        return taskRepository.save(task);
    }

    public List<Task> getTasksByProject(Long projectId, User currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found"));
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getTasksForUser(User user) {
        if (user.getRole() == User.Role.ADMIN) {
            return taskRepository.findAll();
        }
        return taskRepository.findTasksInUserProjects(user);
    }

    public Task getTaskById(Long id, User currentUser) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + id));
    }

    public Task updateTask(Long id, TaskRequest request, User currentUser) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new NoSuchElementException("Assignee not found"));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        return taskRepository.save(task);
    }

    public Task updateTaskStatus(Long id, Task.TaskStatus status, User currentUser) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));

        // Member can only update tasks assigned to them
        if (currentUser.getRole() == User.Role.MEMBER) {
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId())) {
                if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
                    throw new AccessDeniedException("You can only update tasks assigned to you or created by you");
                }
            }
        }

        task.setStatus(status);
        return taskRepository.save(task);
    }

    public void deleteTask(Long id, User currentUser) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));

        if (currentUser.getRole() != User.Role.ADMIN
                && !task.getCreatedBy().getId().equals(currentUser.getId())
                && !task.getProject().getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You don't have permission to delete this task");
        }

        taskRepository.delete(task);
    }

    public List<Task> getOverdueTasksForUser(User user) {
        if (user.getRole() == User.Role.ADMIN) {
            return taskRepository.findAllOverdueTasks(LocalDate.now());
        }
        return taskRepository.findOverdueTasksForUser(user, LocalDate.now());
    }
}