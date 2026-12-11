package se.iths.katharina.personmanagementjpa.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "person")
public class Person {

    // Let the database generate the ID for each new person.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "person_id")
    private Integer id;

    @Column(name = "first_name", nullable = false, length = 30)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 30)
    private String lastName;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "income")
    private Double income;

    // A person can have zero or more tasks.
    // Save and delete the tasks together with the person.
    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL)
    private List<Task> taskList = new ArrayList<>();

    // Empty constructor required by JPA.
    public Person() {
    }

    public Person(String firstName, String lastName, LocalDate dob, Double income) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.income = income;
    }

    public Integer getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getDob() {
        return dob;
    }

    public Double getIncome() {
        return income;
    }

    // Allow other classes to read the task list but not change it.
    public List<Task> getTaskList() {
        return Collections.unmodifiableList(taskList);
    }

    // Add the task to the person and assign the person to the task.
    public void addTask(Task task) {
        taskList.add(task);
        task.setPerson(this);
    }

    // Format the income using Swedish number formatting.
    // Return a message if the income is missing.
    public static String formatIncome(Double income) {
        if (income == null) {
            return "Ej angiven.";
        }
        return String.format(Locale.forLanguageTag("sv-SE"),
                "%,.2f", income) + " kr";
    }

    @Override
    public String toString() {
        return id + ". " + firstName + " " + lastName
                + ", född " + dob
                + ", inkomst: " + formatIncome(income);
    }
}
