package se.iths.katharina.personmanagement.dao;

import se.iths.katharina.personmanagement.model.Person;

import java.time.LocalDate;
import java.util.List;

public interface PersonDAO {

    List<Person> getAllPersons();

    List<Person> getPersonsByIncome(double minIncome);

    Person getPersonById(Integer personId);

    int insertPerson(String firstName, String lastName, LocalDate dob, double income);

    int updateIncome(Integer personId, double income);

    int updatePerson(Integer personId, String firstName, String lastName, LocalDate dob, double income);

    int deletePerson(Integer personId);

}
