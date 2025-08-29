package com.jws.task.service;

import com.jws.task.model.Person;
import com.jws.task.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PersonService {

    @Autowired
    private PersonRepository personRepository;

    @Transactional(readOnly = true)
    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Person> getAllPersons(Pageable pageable) {
        return personRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Person> getPersonById(Long id) {
        return personRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Person> getPersonByEmail(String email) {
        return personRepository.findByEmail(email);
    }

    public Person createPerson(Person person) {
        // 检查邮箱是否已存在
        if (personRepository.existsByEmail(person.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + person.getEmail());
        }

        // 设置默认状态（如果未提供）
        if (person.getStatus() == null || person.getStatus().trim().isEmpty()) {
            person.setStatus("ACTIVE");
        }

        return personRepository.save(person);
    }

    public Person updatePerson(Long id, Person personDetails) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Person not found with id: " + id));

        // 检查邮箱是否已被其他人使用
        if (personDetails.getEmail() != null &&
                !personDetails.getEmail().equals(person.getEmail()) &&
                personRepository.existsByEmail(personDetails.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + personDetails.getEmail());
        }

        // 更新字段
        if (personDetails.getPersonName() != null) {
            person.setPersonName(personDetails.getPersonName());
        }

        if (personDetails.getEmail() != null) {
            person.setEmail(personDetails.getEmail());
        }

        if (personDetails.getStatus() != null) {
            person.setStatus(personDetails.getStatus());
        }

        return personRepository.save(person);
    }

    public void deletePerson(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Person not found with id: " + id));

        personRepository.delete(person);
    }

    @Transactional(readOnly = true)
    public List<Person> getPersonsByStatus(String status) {
        return personRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public Page<Person> getPersonsByStatus(String status, Pageable pageable) {
        return personRepository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public List<Person> searchPersonsByName(String name) {
        return personRepository.findByPersonNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Person> searchPersonsByNameAndStatus(String name, String status) {
        return personRepository.findByPersonNameContainingIgnoreCaseAndStatus(name, status);
    }

    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return personRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<Person> getPersonsCreatedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return personRepository.findPersonsCreatedBetween(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return personRepository.findByStatus(status).size();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getPersonStatusStats() {
        return personRepository.countPersonsByStatus();
    }
}