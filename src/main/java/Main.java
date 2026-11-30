import se.iths.katharina.dbconnection.DatabaseManager;
import se.iths.katharina.jdbctraining.model.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main() {

        List<Person> persons = getAllPersons();
        for (Person person : persons) {
            IO.println(person);
            IO.println("__________________________________________");
        }
    }

    public static List<Person> getAllPersons() {

        String sql = "SELECT * FROM person";
        List<Person> persons = new ArrayList<>();

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Integer id = rs.getObject("person_id", Integer.class);
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                LocalDate dob = rs.getDate("dob").toLocalDate();
                double income = rs.getDouble("income");
                Person person = new Person(id, firstName, lastName, dob, income);
                persons.add(person);
                // IO.println(connection.getMetaData().getDatabaseProductName());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return persons;
    }
}


// try (Connection connection = DatabaseManager.getInstance().getConnection()) {
/// /            IO.println("Anslutning etablerad.");
/// /            DatabaseMetaData meta = connection.getMetaData();
/// /            IO.println(meta.getDatabaseProductName());
/// /            IO.println(connection.getCatalog());
/// /        } catch (SQLException e) {
/// /            e.printStackTrace();
/// /        }
