package se.iths.katharina.personmanagement.dao;

import se.iths.katharina.dbconnection.DatabaseManager;
import se.iths.katharina.personmanagement.model.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PersonDaoImpl implements PersonDAO {

    @Override
    public List<Person> getAllPersons() {
        String sql = "SELECT * FROM person";
        List<Person> persons = new ArrayList<>();

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Person person = mapPerson(rs);
                persons.add(person);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return persons;
    }


    @Override
    public List<Person> getPersonsByIncome(double minIncome) {
        String sql = "SELECT * FROM person WHERE income > ?";
        List<Person> persons = new ArrayList<>();

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, minIncome);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Person person = mapPerson(rs);
                    persons.add(person);

                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return persons;
    }

    @Override
    public Person getPersonById(Integer personId) {
        String sql = "SELECT * FROM person WHERE person_id = ?";

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapPerson(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    public int insertPerson(String firstName, String lastName, LocalDate dob, double income) {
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

    @Override
    public int updateIncome(Integer personId, double income) {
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

    @Override
    public int updatePerson(Integer personId, String firstName, String lastName, LocalDate dob, double income) {
        int rows = 0;
        String sql = "UPDATE person " + "SET first_name = ? , last_name = ?, dob = ?, income = ? " + "WHERE person_id = ? ";

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setDate(3, java.sql.Date.valueOf(dob));
            stmt.setDouble(4, income);
            stmt.setInt(5, personId);

            rows = stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rows;
    }

    @Override
    public int deletePerson(Integer personId) {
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

    private Person mapPerson(ResultSet rs) throws SQLException {
        Integer id = rs.getObject("person_id", Integer.class);
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        LocalDate dob = rs.getDate("dob").toLocalDate();
        double income = rs.getDouble("income");
        Person person = new Person(id, firstName, lastName, dob, income);
        return person;
    }
}
