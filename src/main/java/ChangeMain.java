import se.iths.katharina.dbconnection.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class ChangeMain {
    static void main() {

        //int rows = insertPerson("Emma", "Testsson", LocalDate.of(1998, 6, 15), 38000.0);
        //IO.println("Infogade rader: " + rows);

        // int rows = updateIncome(99, 45000.0);
        // IO.println("Uppdaterade rader: " + rows);

        // int rows = deletePerson(7);
        // IO.println("Borttagna rader: " + rows);

        //int rows = insertPerson("Max", "Testsson", LocalDate.of(1992, 03, 18), 29000.0);
        //IO.println("Infogade rader: " + rows);
        // int rows = updateIncome(8, 36000.0);
        // IO.println("Uppdaterade rader: " + rows);
        //int rows = deletePerson(8);
        //IO.println("Borttagna rader: " + rows);

    }


    public static int deletePerson(Integer personId) {
        int rows = 0;
        String sql = "DELETE FROM person " + "WHERE person_id = ? ";

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, personId);
            rows = stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rows;
    }

    public static int updateIncome(Integer personId, double income) {
        int rows = 0;
        String sql = "UPDATE person " + "SET income = ? " + "WHERE person_id = ? ";

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setDouble(1, income);

            stmt.setInt(2, personId);

            rows = stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rows;
    }

    public static int insertPerson(String
                                           firstName, String lastName, LocalDate dob, double income) {
        int rows = 0;

        String sql =
                "INSERT INTO person (first_name, last_name, dob, income) " +
                        "VALUES (?, ?, ?, ?)";


        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setDate(3, java.sql.Date.valueOf(dob));
            stmt.setDouble(4, income);

            rows = stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rows;
    }

}
