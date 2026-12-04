package se.iths.katharina.personmanagement.model;

import java.time.LocalDate;
import java.util.Locale;

public class Person {
    private Integer id;
    private String firstName;
    private String lastName;
    private LocalDate dob;
    private Double income;

    public Person(Integer id, String firstName, String lastName, LocalDate dob, Double income) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.income = income;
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

    @Override
    public String toString() {
        return id + ". " + firstName + " " + lastName
                + ", född " + dob
                + ", inkomst: " + String.format("%.2f", income)
                + " kr";
    }

    public static String formatIncome(double income) {
        return String.format(Locale.forLanguageTag("sv-SE"),
                "%,.2f", income) + " kr";
    }
}
