package com.jws.task.controller;

import com.jws.task.dto.PersonRequest;
import com.jws.task.dto.PersonResponse;
import com.jws.task.model.Person;
import com.jws.task.service.PersonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PersonControllerTest {

    @InjectMocks
    private PersonController personController;

    @Mock
    private PersonService personService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private Person getPerson(Long id) {
        Person p = new Person();
        p.setId(id);
        p.setPersonName("John Doe");
        p.setEmail("john@example.com");
        p.setStatus("ACTIVE");
        p.setCreatedAt(new Timestamp(LocalDateTime.now().minusDays(1).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()));
        p.setUpdatedAt(new Timestamp(LocalDateTime.now().minusDays(1).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()));
        return p;
    }

    @Test
    void testGetAllPersons() {
        Person person = getPerson(1L);
        Page<Person> page = new PageImpl<>(List.of(person));
        when(personService.getAllPersons(any())).thenReturn(page);

        ResponseEntity<Page<PersonResponse>> response = personController.getAllPersons(0, 10, "id");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().getTotalElements());
    }

    @Test
    void testGetPersonById_Found() {
        Person person = getPerson(1L);
        when(personService.getPersonById(1L)).thenReturn(Optional.of(person));

        ResponseEntity<PersonResponse> response = personController.getPersonById(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("John Doe", response.getBody().personName());
    }

    @Test
    void testGetPersonById_NotFound() {
        when(personService.getPersonById(2L)).thenReturn(Optional.empty());

        ResponseEntity<PersonResponse> response = personController.getPersonById(2L);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testGetPersonByEmail_Found() {
        Person person = getPerson(1L);
        when(personService.getPersonByEmail("john@example.com")).thenReturn(Optional.of(person));

        ResponseEntity<PersonResponse> response = personController.getPersonByEmail("john@example.com");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("john@example.com", response.getBody().email());
    }

    @Test
    void testGetPersonByEmail_NotFound() {
        when(personService.getPersonByEmail("notfound@example.com")).thenReturn(Optional.empty());

        ResponseEntity<PersonResponse> response = personController.getPersonByEmail("notfound@example.com");
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testCreatePerson() {
        PersonRequest req = new PersonRequest("Jane Doe", "jane@example.com", "ACTIVE");
        Person person = getPerson(2L);
        when(personService.createPerson(any())).thenReturn(person);

        ResponseEntity<PersonResponse> response = personController.createPerson(req);
        assertEquals(201, response.getStatusCodeValue());
        assertEquals("Jane Doe", response.getBody().personName());
    }

    @Test
    void testUpdatePerson() {
        PersonRequest req = new PersonRequest("Jane Doe", "jane@example.com", "ACTIVE");
        Person person = getPerson(2L);
        when(personService.updatePerson(eq(2L), any())).thenReturn(person);

        ResponseEntity<PersonResponse> response = personController.updatePerson(2L, req);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Jane Doe", response.getBody().personName());
    }

    @Test
    void testDeletePerson() {
        doNothing().when(personService).deletePerson(1L);

        ResponseEntity<Void> response = personController.deletePerson(1L);
        assertEquals(204, response.getStatusCodeValue());
    }

    @Test
    void testGetPersonsByStatus() {
        Person person = getPerson(1L);
        Page<Person> page = new PageImpl<>(List.of(person));
        when(personService.getPersonsByStatus(eq("ACTIVE"), any())).thenReturn(page);

        ResponseEntity<List<PersonResponse>> response = personController.getPersonsByStatus("ACTIVE", 0, 10);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testSearchPersonsByName() {
        Person person = getPerson(1L);
        when(personService.searchPersonsByName("John")).thenReturn(List.of(person));

        ResponseEntity<List<PersonResponse>> response = personController.searchPersonsByName("John");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("John Doe", response.getBody().get(0).personName());
    }

    @Test
    void testGetPersonStatusStats() {
        List<Object[]> stats = List.of(new Object[][]{new Object[]{"ACTIVE", 5L}});
        when(personService.getPersonStatusStats()).thenReturn(stats);

        ResponseEntity<List<Object[]>> response = personController.getPersonStatusStats();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetPersonsCreatedBetween_ValidDates() {
        Person person = getPerson(1L);
        when(personService.getPersonsCreatedBetween(any(), any())).thenReturn(List.of(person));

        String start = LocalDateTime.now().minusDays(2).toString();
        String end = LocalDateTime.now().toString();

        ResponseEntity<List<PersonResponse>> response = personController.getPersonsCreatedBetween(start, end);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetPersonsCreatedBetween_InvalidDates() {
        ResponseEntity<List<PersonResponse>> response = personController.getPersonsCreatedBetween("invalid", "invalid");
        assertEquals(400, response.getStatusCodeValue());
    }
}