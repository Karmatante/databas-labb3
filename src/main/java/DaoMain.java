import se.iths.katharina.jdbctraining.dao.PersonDAO;
import se.iths.katharina.jdbctraining.dao.PersonDaoImpl;
import se.iths.katharina.jdbctraining.model.Person;

public class DaoMain {
    static void main() {
        PersonDAO personDAO = new PersonDaoImpl();

//        List<Person> persons = personDAO.getAllPersons();
//        for (Person person : persons) {
//            IO.println(person);
//            IO.println("__________________________________________");
//        }

//        List<Person> persons = personDAO.getPersonsByIncome(35000.0);
//        for (Person person : persons) {
//            IO.println(person);
//            IO.println("__________________________________________");
//        }


        Person person = personDAO.getPersonById(99);
        if (person != null) {
            IO.println(person);
        } else {
            IO.println("Ingen person hittades.");
        }

//        int rows = personDAO.insertPerson("Felix", "Testsson", LocalDate.of(1994, 5, 12), 34000.0);
//        IO.println("Infogade rader: " + rows);

//        int rows = personDAO.updateIncome(9, 42000.0);
//        IO.println("Uppdaterade rader: " + rows);

//        int rows = personDAO.deletePerson(9);
//        IO.println("Borttagna rader: " + rows);


    }


}
