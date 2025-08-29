import com.jws.task.model.Person;
import com.jws.task.repository.PersonRepository;
import com.jws.task.service.PersonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonService personService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllPersons() {
        List<Person> persons = Arrays.asList(new Person(), new Person());
        when(personRepository.findAll()).thenReturn(persons);
        assertEquals(2, personService.getAllPersons().size());
    }

    @Test
    void testGetAllPersonsPageable() {
        Page<Person> page = new PageImpl<>(Arrays.asList(new Person(), new Person()));
        Pageable pageable = PageRequest.of(0, 2);
        when(personRepository.findAll(pageable)).thenReturn(page);
        assertEquals(2, personService.getAllPersons(pageable).getContent().size());
    }

    @Test
    void testGetPersonByIdFound() {
        Person person = new Person();
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        assertTrue(personService.getPersonById(1L).isPresent());
    }

    @Test
    void testGetPersonByIdNotFound() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());
        assertFalse(personService.getPersonById(1L).isPresent());
    }

    @Test
    void testGetPersonByEmailFound() {
        Person person = new Person();
        when(personRepository.findByEmail("test@example.com")).thenReturn(Optional.of(person));
        assertTrue(personService.getPersonByEmail("test@example.com").isPresent());
    }

    @Test
    void testGetPersonByEmailNotFound() {
        when(personRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        assertFalse(personService.getPersonByEmail("test@example.com").isPresent());
    }

    @Test
    void testCreatePersonEmailExists() {
        Person person = new Person();
        person.setEmail("test@example.com");
        when(personRepository.existsByEmail("test@example.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> personService.createPerson(person));
    }

    @Test
    void testCreatePersonWithStatus() {
        Person person = new Person();
        person.setEmail("test@example.com");
        person.setStatus("INACTIVE");
        when(personRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenReturn(person);
        Person saved = personService.createPerson(person);
        assertEquals("INACTIVE", saved.getStatus());
    }

    @Test
    void testCreatePersonWithoutStatus() {
        Person person = new Person();
        person.setEmail("test@example.com");
        person.setStatus(null);
        when(personRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Person saved = personService.createPerson(person);
        assertEquals("ACTIVE", saved.getStatus());
    }

    @Test
    void testUpdatePersonNotFound() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> personService.updatePerson(1L, new Person()));
    }

    @Test
    void testUpdatePersonEmailExistsForOther() {
        Person existing = new Person();
        existing.setId(1L);
        existing.setEmail("old@example.com");
        Person details = new Person();
        details.setEmail("new@example.com");
        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(personRepository.existsByEmail("new@example.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> personService.updatePerson(1L, details));
    }

    @Test
    void testUpdatePersonSuccess() {
        Person existing = new Person();
        existing.setId(1L);
        existing.setEmail("old@example.com");
        existing.setPersonName("Old Name");
        existing.setStatus("ACTIVE");
        Person details = new Person();
        details.setEmail("new@example.com");
        details.setPersonName("New Name");
        details.setStatus("INACTIVE");
        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(personRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Person updated = personService.updatePerson(1L, details);
        assertEquals("new@example.com", updated.getEmail());
        assertEquals("New Name", updated.getPersonName());
        assertEquals("INACTIVE", updated.getStatus());
    }

    @Test
    void testDeletePersonNotFound() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> personService.deletePerson(1L));
    }

    @Test
    void testDeletePersonSuccess() {
        Person person = new Person();
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        doNothing().when(personRepository).delete(person);
        assertDoesNotThrow(() -> personService.deletePerson(1L));
        verify(personRepository).delete(person);
    }

    @Test
    void testGetPersonsByStatus() {
        List<Person> persons = Arrays.asList(new Person(), new Person());
        when(personRepository.findByStatus("ACTIVE")).thenReturn(persons);
        assertEquals(2, personService.getPersonsByStatus("ACTIVE").size());
    }

    @Test
    void testGetPersonsByStatusPageable() {
        Page<Person> page = new PageImpl<>(Arrays.asList(new Person(), new Person()));
        Pageable pageable = PageRequest.of(0, 2);
        when(personRepository.findByStatus("ACTIVE", pageable)).thenReturn(page);
        assertEquals(2, personService.getPersonsByStatus("ACTIVE", pageable).getContent().size());
    }

    @Test
    void testSearchPersonsByName() {
        List<Person> persons = Arrays.asList(new Person());
        when(personRepository.findByPersonNameContainingIgnoreCase("Jack")).thenReturn(persons);
        assertEquals(1, personService.searchPersonsByName("Jack").size());
    }

    @Test
    void testSearchPersonsByNameAndStatus() {
        List<Person> persons = Arrays.asList(new Person());
        when(personRepository.findByPersonNameContainingIgnoreCaseAndStatus("Jack", "ACTIVE")).thenReturn(persons);
        assertEquals(1, personService.searchPersonsByNameAndStatus("Jack", "ACTIVE").size());
    }

    @Test
    void testEmailExistsTrue() {
        when(personRepository.existsByEmail("test@example.com")).thenReturn(true);
        assertTrue(personService.emailExists("test@example.com"));
    }

    @Test
    void testEmailExistsFalse() {
        when(personRepository.existsByEmail("test@example.com")).thenReturn(false);
        assertFalse(personService.emailExists("test@example.com"));
    }

    @Test
    void testGetPersonsCreatedBetween() {
        List<Person> persons = Arrays.asList(new Person());
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();
        when(personRepository.findPersonsCreatedBetween(start, end)).thenReturn(persons);
        assertEquals(1, personService.getPersonsCreatedBetween(start, end).size());
    }

    @Test
    void testCountByStatus() {
        List<Person> persons = Arrays.asList(new Person(), new Person());
        when(personRepository.findByStatus("ACTIVE")).thenReturn(persons);
        assertEquals(2, personService.countByStatus("ACTIVE"));
    }

    @Test
    void testGetPersonStatusStats() {
        List<Object[]> stats = Arrays.asList(new Object[]{"ACTIVE", 5L}, new Object[]{"INACTIVE", 2L});
        when(personRepository.countPersonsByStatus()).thenReturn(stats);
        assertEquals(2, personService.getPersonStatusStats().size());
    }
}