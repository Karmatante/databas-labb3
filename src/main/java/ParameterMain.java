import se.iths.katharina.dbconnection.DatabaseManager;
import se.iths.katharina.jdbctraining.model.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ParameterMain {
    static void main() {
        List<Person> persons = getPersonsByIncome(0.0);
        for (Person person : persons) {
            IO.println(person);
            IO.println("__________________________________________");
        }

        Person person = getPersonById(3);
        if (person != null) {
            IO.println(person);
        } else {
            IO.println("Ingen person hittades.");
        }
    }

    public static List<Person> getPersonsByIncome(double minIncome) {

        String sql = "SELECT * FROM person WHERE income > ?";
        List<Person> persons = new ArrayList<>();

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, minIncome);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer id = rs.getObject("person_id", Integer.class);
                    String firstName = rs.getString("first_name");
                    String lastName = rs.getString("last_name");
                    LocalDate dob = rs.getDate("dob").toLocalDate();
                    double income = rs.getDouble("income");
                    Person person = new Person(id, firstName, lastName, dob, income);

                    persons.add(person);

                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return persons;
    }

    public static Person getPersonById(Integer personId) {
        String sql = "SELECT * FROM person WHERE person_id = ?";

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Integer id = rs.getObject("person_id", Integer.class);
                    String firstName = rs.getString("first_name");
                    String lastName = rs.getString("last_name");
                    LocalDate dob = rs.getDate("dob").toLocalDate();
                    double income = rs.getDouble("income");
                    Person person = new Person(id, firstName, lastName, dob, income);
                    return person;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }
}

