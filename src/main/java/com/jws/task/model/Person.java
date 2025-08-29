package com.jws.task.model;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "person")
@Cacheable
@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Person extends Base {

    @Column(name = "person_name")
    private String personName;

    @Column(name = "email")
    private String email;

    @Column(name = "status")
    private String status;
}
