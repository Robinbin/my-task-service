package com.jws.task.controller;

import com.jws.task.dto.PersonRequest;
import com.jws.task.dto.PersonResponse;
import com.jws.task.model.Person;
import com.jws.task.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/persons")
@Tag(name = "Persons", description = "Person management APIs")
public class PersonController {

    @Autowired
    private PersonService personService;

    @GetMapping
    @Operation(summary = "Get all persons with pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved persons"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<Page<PersonResponse>> getAllPersons(
            @Parameter(description = "Page number, starting from 0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size,

            @Parameter(description = "Sort by field (id, personName, email, status, createdAt, updatedAt)")
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Person> persons = personService.getAllPersons(pageable);
        Page<PersonResponse> response = persons.map(this::convertToResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a person by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved person"),
            @ApiResponse(responseCode = "404", description = "Person not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<PersonResponse> getPersonById(
            @Parameter(description = "ID of the person to be retrieved")
            @PathVariable Long id) {

        Optional<Person> person = personService.getPersonById(id);
        return person.map(value -> ResponseEntity.ok(convertToResponse(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get a person by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved person"),
            @ApiResponse(responseCode = "404", description = "Person not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<PersonResponse> getPersonByEmail(
            @Parameter(description = "Email of the person to be retrieved")
            @PathVariable String email) {

        Optional<Person> person = personService.getPersonByEmail(email);
        return person.map(value -> ResponseEntity.ok(convertToResponse(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new person")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Successfully created person"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "409", description = "Email already exists", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<PersonResponse> createPerson(
            @Parameter(description = "Person object to be created")
            @Valid @RequestBody PersonRequest personRequest) {

        Person person = convertToEntity(personRequest);
        Person createdPerson = personService.createPerson(person);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponse(createdPerson));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing person")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated person"),
            @ApiResponse(responseCode = "404", description = "Person not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "409", description = "Email already exists", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<PersonResponse> updatePerson(
            @Parameter(description = "ID of the person to be updated")
            @PathVariable Long id,

            @Parameter(description = "Updated person object")
            @Valid @RequestBody PersonRequest personRequest) {

        Person personDetails = convertToEntity(personRequest);
        Person updatedPerson = personService.updatePerson(id, personDetails);
        return ResponseEntity.ok(convertToResponse(updatedPerson));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a person")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Successfully deleted person"),
            @ApiResponse(responseCode = "404", description = "Person not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<Void> deletePerson(
            @Parameter(description = "ID of the person to be deleted")
            @PathVariable Long id) {

        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get persons by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved persons"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<List<PersonResponse>> getPersonsByStatus(
            @Parameter(description = "Status to filter persons")
            @PathVariable String status,

            @Parameter(description = "Page number, starting from 0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Person> persons = personService.getPersonsByStatus(status, pageable);
        List<PersonResponse> response = persons.map(this::convertToResponse).getContent();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search persons by name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved persons"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<List<PersonResponse>> searchPersonsByName(
            @Parameter(description = "Name to search in person names")
            @RequestParam String name) {

        List<Person> persons = personService.searchPersonsByName(name);
        List<PersonResponse> response = persons.stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats/status")
    @Operation(summary = "Get person statistics by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved statistics"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<List<Object[]>> getPersonStatusStats() {
        List<Object[]> stats = personService.getPersonStatusStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/created-between")
    @Operation(summary = "Get persons created between dates")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved persons"),
            @ApiResponse(responseCode = "400", description = "Invalid date range", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<List<PersonResponse>> getPersonsCreatedBetween(
            @Parameter(description = "Start date (yyyy-MM-ddTHH:mm:ss)")
            @RequestParam String start,

            @Parameter(description = "End date (yyyy-MM-ddTHH:mm:ss)")
            @RequestParam String end) {

        try {
            LocalDateTime startDate = LocalDateTime.parse(start);
            LocalDateTime endDate = LocalDateTime.parse(end);

            List<Person> persons = personService.getPersonsCreatedBetween(startDate, endDate);
            List<PersonResponse> response = persons.stream()
                    .map(this::convertToResponse)
                    .toList();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 辅助方法：将Person实体转换为PersonResponse
    private PersonResponse convertToResponse(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getPersonName(),
                person.getEmail(),
                person.getStatus(),
                person.getCreatedAt(),
                person.getUpdatedAt()
        );
    }

    // 辅助方法：将PersonRequest转换为Person实体
    private Person convertToEntity(PersonRequest personRequest) {
        Person person = new Person();
        person.setPersonName(personRequest.personName());
        person.setEmail(personRequest.email());
        person.setStatus(personRequest.status());
        return person;
    }
}