package com.jws.task.repository;

import com.jws.task.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {

    // 根据邮箱查找用户
    Optional<Person> findByEmail(String email);

    // 根据状态查找用户
    List<Person> findByStatus(String status);

    // 根据状态查找用户（分页）
    Page<Person> findByStatus(String status, Pageable pageable);

    // 根据姓名查找用户（模糊查询）
    List<Person> findByPersonNameContainingIgnoreCase(String name);

    // 根据姓名和状态查找用户
    List<Person> findByPersonNameContainingIgnoreCaseAndStatus(String name, String status);

    // 检查邮箱是否存在
    boolean existsByEmail(String email);

    // 自定义查询：查找创建时间在某个时间段内的用户
    @Query("SELECT p FROM Person p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    List<Person> findPersonsCreatedBetween(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    // 自定义查询：统计不同状态的用户数量
    @Query("SELECT p.status, COUNT(p) FROM Person p GROUP BY p.status")
    List<Object[]> countPersonsByStatus();

    // 自定义查询：根据邮箱后缀查找用户
    @Query("SELECT p FROM Person p WHERE p.email LIKE %:domain")
    List<Person> findByEmailDomain(@Param("domain") String domain);
}