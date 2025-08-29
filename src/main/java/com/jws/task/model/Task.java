package com.jws.task.model;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "task")
@Cacheable
@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString
@AllArgsConstructor
public class Task extends Base {

    @Column
    private Long personId;

    @Column
    private String description;

    @Column
    private Long priority;

    @Column
    private String status;

    @Column
    private LocalDate dueDate;

}