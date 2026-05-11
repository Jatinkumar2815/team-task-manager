package team_task_manager.Ethara.repository;

import team_task_manager.Ethara.entity.Task;
import team_task_manager.Ethara.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssignee(User assignee);

    @Query("SELECT t FROM Task t WHERE t.assignee = :user OR t.createdBy = :user")
    List<Task> findAllTasksForUser(@Param("user") User user);

    @Query("SELECT t FROM Task t WHERE (t.assignee = :user OR t.createdBy = :user) AND t.dueDate < :today AND t.status != 'DONE'")
    List<Task> findOverdueTasksForUser(@Param("user") User user, @Param("today") LocalDate today);

    @Query("SELECT t FROM Task t WHERE t.dueDate < :today AND t.status != 'DONE'")
    List<Task> findAllOverdueTasks(@Param("today") LocalDate today);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignee = :user AND t.status != 'DONE'")
    long countOpenTasksForUser(@Param("user") User user);

    @Query("SELECT t FROM Task t JOIN t.project p WHERE p.owner = :user OR :user MEMBER OF p.members")
    List<Task> findTasksInUserProjects(@Param("user") User user);
}