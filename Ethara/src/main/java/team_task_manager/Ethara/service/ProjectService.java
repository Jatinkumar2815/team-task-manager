package team_task_manager.Ethara.service;

import team_task_manager.Ethara.dto.ProjectRequest;
import team_task_manager.Ethara.entity.Project;
import team_task_manager.Ethara.entity.User;
import team_task_manager.Ethara.repository.ProjectRepository;
import team_task_manager.Ethara.repository.TaskRepository;
import team_task_manager.Ethara.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    public Project createProject(ProjectRequest request, User currentUser) {
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : Project.ProjectStatus.ACTIVE)
                .owner(currentUser)
                .members(new ArrayList<>())
                .build();

        // Add members if specified
        if (request.getMemberIds() != null && !request.getMemberIds().isEmpty()) {
            List<User> members = userRepository.findAllById(request.getMemberIds());
            project.setMembers(members);
        }

        return projectRepository.save(project);
    }

    public List<Project> getProjectsForUser(User user) {
        if (user.getRole() == User.Role.ADMIN) {
            return projectRepository.findAll();
        }
        return projectRepository.findAllProjectsForUser(user);
    }

    public Project getProjectById(Long id, User currentUser) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + id));

        if (!canAccessProject(project, currentUser)) {
            throw new AccessDeniedException("You don't have access to this project");
        }
        return project;
    }

    public Project updateProject(Long id, ProjectRequest request, User currentUser) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Project not found"));

        if (!project.getOwner().getId().equals(currentUser.getId())
                && currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Only the project owner or Admin can update this project");
        }

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }

        if (request.getMemberIds() != null) {
            List<User> members = userRepository.findAllById(request.getMemberIds());
            project.setMembers(members);
        }

        return projectRepository.save(project);
    }

    public void deleteProject(Long id, User currentUser) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Project not found"));

        if (!project.getOwner().getId().equals(currentUser.getId())
                && currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Only the project owner or Admin can delete this project");
        }

        projectRepository.delete(project);
    }

    public Project addMember(Long projectId, Long userId, User currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found"));

        if (!project.getOwner().getId().equals(currentUser.getId())
                && currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Only project owner or Admin can add members");
        }

        User newMember = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!project.getMembers().contains(newMember)) {
            project.getMembers().add(newMember);
        }

        return projectRepository.save(project);
    }

    public Project removeMember(Long projectId, Long userId, User currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found"));

        if (!project.getOwner().getId().equals(currentUser.getId())
                && currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Only project owner or Admin can remove members");
        }

        project.getMembers().removeIf(m -> m.getId().equals(userId));
        return projectRepository.save(project);
    }

    private boolean canAccessProject(Project project, User user) {
        if (user.getRole() == User.Role.ADMIN) return true;
        if (project.getOwner().getId().equals(user.getId())) return true;
        return project.getMembers().stream().anyMatch(m -> m.getId().equals(user.getId()));
    }
}