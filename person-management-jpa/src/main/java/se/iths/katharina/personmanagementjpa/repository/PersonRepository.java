package se.iths.katharina.personmanagementjpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.iths.katharina.personmanagementjpa.model.Person;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Integer> {

    // Find a person by ID and load all their tasks.
    // Also return the person if they have no tasks.
    @Query("""
            SELECT p FROM Person p
            LEFT JOIN FETCH p.taskList
            WHERE p.id = :id
            """)
    Optional<Person> findByIdWithTasks(@Param("id") Integer id);

}
