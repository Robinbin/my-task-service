package com.jws.task.repository;

import com.jws.task.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t WHERE t.priority = :priority")
    List<Task> findByPriority(@Param("priority") Long priority);

    @Query("SELECT t FROM Task t WHERE LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Task> findByDescriptionContaining(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.id = :id")
    Optional<Task> findByIdWithLock(@Param("id") Long id);

    @Query(value = "SELECT * FROM task WHERE priority > :minPriority ORDER BY priority DESC",
            nativeQuery = true)
    List<Task> findHighPriorityTasks(@Param("minPriority") Long minPriority);

    boolean existsByDescription(String description);
}