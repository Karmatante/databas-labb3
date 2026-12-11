package se.iths.katharina.personmanagementjpa.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.iths.katharina.personmanagementjpa.model.Person;
import se.iths.katharina.personmanagementjpa.model.Task;
import se.iths.katharina.personmanagementjpa.repository.PersonRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Handles the application logic and database operations.
@Service
public class PersonService {
    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }


    @Transactional(readOnly = true)
    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    @Transactional
    public void addPerson(Person person) {
        validatePerson(person);
        personRepository.save(person);
    }

    // Find the person, create a task and save the changes within the same transaction.
    @Transactional
    public boolean addTaskToPerson(int inputId, String inputTask) {
        if (inputTask == null || inputTask.isBlank()) {
            throw new IllegalArgumentException("Uppgiften får inte vara tom.");
        }
        if (inputTask.length() > 255) {
            throw new IllegalArgumentException("Uppgiften får inte ha mer än 255 tecken.");

        }
        Optional<Person> optionalPerson = personRepository.findById(inputId);
        if (optionalPerson.isEmpty()) {
            return false;
        } else {
            Person person = optionalPerson.get();
            Task task = new Task(inputTask);
            person.addTask(task);
            personRepository.save(person);
            return true;
        }
    }

    // Find a person by ID without loading their tasks.
    @Transactional(readOnly = true)
    public Optional<Person> findPersonById(int inputId) {
        return personRepository.findById(inputId);
    }

    // Load the person and their tasks before returning to the menu.
    @Transactional(readOnly = true)
    public Optional<Person> findPersonWithTasks(int inputId) {
        return personRepository.findByIdWithTasks(inputId);
    }

    // Delete the person and all tasks belonging to that person.
    @Transactional
    public boolean deletePerson(int inputId) {
        Optional<Person> optionalPerson = personRepository.findById(inputId);
        if (optionalPerson.isEmpty()) {
            return false;
        } else {
            Person person = optionalPerson.get();
            personRepository.delete(person);
            return true;
        }
    }

    // Check that the person's data is valid before saving it.
    private void validatePerson(Person person) {

        if (person == null) {
            throw new IllegalArgumentException("Personen får inte vara null.");
        }
        String firstName = person.getFirstName();
        String lastName = person.getLastName();

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Personen måste ha ett förnamn.");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Personen måste ha ett efternamn.");
        }
        if (firstName.length() > 30) {
            throw new IllegalArgumentException("Personens förnamn kan enbart innehålla 30 tecken.");
        }
        if (lastName.length() > 30) {
            throw new IllegalArgumentException("Personens efternamn kan enbart innehålla 30 tecken.");
        }

        if (person.getDob() == null) {
            throw new IllegalArgumentException("Födelsedatum måste anges.");
        }
        if (person.getDob().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Födelsedatumet får inte ligga i framtiden.");
        }
        Double income = person.getIncome();
        if (income == null) {
            throw new IllegalArgumentException("Inkomsten måste anges.");
        }
        if (income < 0) {
            throw new IllegalArgumentException("Inkomsten får inte vara negativ.");
        }

    }

}
