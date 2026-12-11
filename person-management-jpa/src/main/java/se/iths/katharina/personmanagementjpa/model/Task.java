package se.iths.katharina.personmanagementjpa.model;

import jakarta.persistence.*;

@Entity
@Table(name = "task")
public class Task {
    // Let the database generate the ID for each new task.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    // Each task must belong to exactly one person.
    // The connection is stored in the person_id column.
    @ManyToOne(optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    // Empty constructor required by JPA.
    public Task() {
    }

    public Task(String title) {
        this.title = title;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }
}
