package team_task_manager.Ethara.repository;

import team_task_manager.Ethara.entity.Project;
import team_task_manager.Ethara.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwner(User owner);

    @Query("SELECT p FROM Project p WHERE p.owner = :user OR :user MEMBER OF p.members")
    List<Project> findAllProjectsForUser(@Param("user") User user);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.owner = :user OR :user MEMBER OF p.members")
    long countProjectsForUser(@Param("user") User user);
}