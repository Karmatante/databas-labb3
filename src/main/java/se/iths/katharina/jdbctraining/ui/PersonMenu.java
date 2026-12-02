package se.iths.katharina.jdbctraining.ui;

import se.iths.katharina.jdbctraining.dao.PersonDAO;
import se.iths.katharina.jdbctraining.model.Person;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PersonMenu {
    private final PersonDAO personDAO;

    public PersonMenu(PersonDAO personDAO) {
        this.personDAO = personDAO;
    }

    private void displayMenu() {
        IO.println("PERSONREGISTER");
        IO.println("1. Visa alla personer");
        IO.println("2. Sök person efter ID");
        IO.println("3. Sök personer efter inkomst");
        IO.println("4. Lägg till person");
        IO.println("5. Uppdatera inkomst");
        IO.println("6. Uppdatera person");
        IO.println("7. Ta bort person");
        IO.println("0. Avsluta");
    }

    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();

            String input = IO.readln("Ange ditt menyval: ");
            int choice = Integer.parseInt(input);
            switch (choice) {
                case 1 -> showAllPersons();
                case 2 -> findPersonById();
                case 3 -> findPersonByIncome();
                case 4 -> addPerson();
                case 5 -> updateIncome();
                case 6 -> updatePerson();
                case 7 -> deletePerson();
                case 0 -> {
                    IO.println("0. Exit");
                    running = false;
                }
                default -> IO.println("Ogiltigt menyval. Försök igen.");
            }

        }
    }


    private void showAllPersons() {
        List<Person> persons = personDAO.getAllPersons();
        for (Person person : persons) {
            IO.println(person);
            IO.println("__________________________________________");
        }
    }

    private void findPersonById() {
        String idInput = IO.readln("Ange personens ID: ");
        try {
            int personId = Integer.parseInt(idInput);
            if (personId <= 0) {
                IO.println("ID måste vara större än 0.");
                return;
            }
            Person person = personDAO.getPersonById(personId);
            if (person != null) {
                IO.println(person);
            } else {
                IO.println("Ingen person hittades.");
            }
        } catch (NumberFormatException e) {
            IO.println("Ange ett giltigt heltal.");
        }
    }

    private void findPersonByIncome() {
        String incomeInput = IO.readln("Visa personer med en inkomst över: ");
        try {
            double personIncome = Double.parseDouble(incomeInput);
            if (personIncome < 0) {
                IO.println("Inkomsten får inte vara negativ.");
                return;
            }
            List<Person> persons = personDAO.getPersonsByIncome(personIncome);
            if (persons.isEmpty()) {
                IO.println("Inga personer hittades.");
            } else {
                for (Person person : persons) {
                    IO.println(person);
                    IO.println("__________________________________________");
                }
            }
        } catch (NumberFormatException e) {
            IO.println("Ange ett giltigt tal.");
        }
    }

    private void addPerson() {
        String firstName = IO.readln("Ange förnamn: ");
        if (firstName.isBlank()) {
            IO.println("Förnamnet får inte vara tomt.");
            return;
        }
        String lastName = IO.readln("Ange efternamn: ");
        if (lastName.isBlank()) {
            IO.println("Efternamnet får inte vara tomt.");
            return;
        }

        String inputDob = IO.readln("Ange födelsedatum(ÅÅÅÅ-MM-DD): ");
        try {
            LocalDate dob = LocalDate.parse(inputDob);
            if (dob.isAfter(LocalDate.now())) {
                IO.println("Födelsedatumet får inte ligga i framtiden.");
                return;
            }
            String incomeInput = IO.readln("Ange inkomst: ");
            double income = Double.parseDouble(incomeInput);
            if (income < 0 || !Double.isFinite(income)) {
                IO.println("Inkomsten måste vara ett giltigt, icke-negativt tal.");
                return;
            }
            int rows = personDAO.insertPerson(firstName, lastName, dob, income);
            if (rows == 1) {
                IO.println("Personen har lagts till: " + firstName + " " + lastName);
            } else {
                IO.println("Personen kunde inte läggas till.");
            }
        } catch (DateTimeParseException e) {
            IO.println("Ange ett giltigt födelsedatum i format ÅÅÅÅ-MM-DD.");
        } catch (NumberFormatException e) {
            IO.println("Ange en giltig inkomst. Använd punkt som decimaltecken.");
        }
    }

    private void updateIncome() {
        IO.println("OBS! För att uppdatera inkomsten behöver du ha personens ID.");
        String inputId = IO.readln("Ange ID: ");
        try {
            int personId = Integer.parseInt(inputId);
            if (personId <= 0) {
                IO.println("ID måste vara större än 0.");
                return;
            }
            Person person = personDAO.getPersonById(personId);
            if (person == null) {
                IO.println("Ingen person hittades.");
                return;
            }
            IO.println("Person: " + person.getFirstName()
                    + " " + person.getLastName());
            IO.println("Nuvarande inkomst: " + person.getIncome() + " kr.");

            String inputIncome = IO.readln("Den uppdaterade inkomsten är: ");
            double income = Double.parseDouble(inputIncome);
            if (income < 0 || !Double.isFinite(income)) {
                IO.println("Inkomsten måste vara ett giltigt, icke-negativt tal.");
                return;
            }

            int rows = personDAO.updateIncome(personId, income);
            if (rows == 1) {
                IO.println("Personens inkomst har uppdaterats: " + person.getFirstName() + " " + person.getLastName());
                IO.println("Den nya inkomsten är: " + income + " kr.");
            } else {
                IO.println("Personens inkomst kunde inte uppdateras.");
            }

        } catch (NumberFormatException e) {
            IO.println("Ange ett giltigt numeriskt värde.");
        }
    }

    private void deletePerson() {
        IO.println("OBS! För att ta bort en person i databasen behöver du ha personens ID.");
        String inputId = IO.readln("Ange ID: ");
        try {
            int personId = Integer.parseInt(inputId);
            if (personId <= 0) {
                IO.println("ID måste vara större än 0.");
                return;
            }
            Person person = personDAO.getPersonById(personId);
            if (person == null) {
                IO.println("Ingen person hittades.");
                return;
            }
            IO.println(person);
            String confirmation = IO.readln("Vill du verkligen ta bort personen? (J/N)");
            if ("J".equalsIgnoreCase(confirmation)) {
                int rows = personDAO.deletePerson(personId);
                if (rows == 1) {
                    IO.println("Personen har tagits bort från databasen.");
                } else {
                    IO.println("Personen kunde inte tas bort.");
                }
            } else {
                IO.println("Borttagningen har avbrutits.");
            }
        } catch (NumberFormatException e) {
            IO.println("Ange ett giltigt numeriskt värde.");
        }
    }

    private void updatePerson() {
        IO.println("OBS! För att uppdatera personen behöver du ha personens ID.");
        String inputId = IO.readln("Ange ID: ");
        try {
            int personId = Integer.parseInt(inputId);
            if (personId <= 0) {
                IO.println("ID måste vara större än 0.");
                return;
            }
            Person person = personDAO.getPersonById(personId);
            if (person == null) {
                IO.println("Ingen person hittades.");
                return;
            }
            IO.println("Tryck Enter för att behålla nuvarande värde.");

            String firstName = IO.readln("Förnamn ["
                    + person.getFirstName() + "]: ");
            if (firstName.isBlank()) {
                firstName = person.getFirstName();
            }
            String lastName = IO.readln("Efternamn ["
                    + person.getLastName() + "]: ");
            if (lastName.isBlank()) {
                lastName = person.getLastName();
            }
            String inputDob = IO.readln("Födelsedag ["
                    + person.getDob() + "]: ");

            LocalDate dob;

            if (inputDob.isBlank()) {
                dob = person.getDob();
            } else {
                dob = LocalDate.parse(inputDob);
            }
            if (dob.isAfter(LocalDate.now())) {
                IO.println("Födelsedatumet får inte ligga i framtiden.");
                return;
            }
            String inputIncome = IO.readln("Inkomst ["
                    + person.getIncome() + "]: ");

            double income;

            if (inputIncome.isBlank()) {
                income = person.getIncome();
            } else {
                income = Double.parseDouble(inputIncome);
            }

            if (income < 0 || !Double.isFinite(income)) {
                IO.println("Inkomsten måste vara ett giltigt, icke-negativt tal.");
                return;
            }
            int rows = personDAO.updatePerson(
                    personId, firstName, lastName, dob, income);

            if (rows == 1) {
                IO.println("Personuppgifterna har uppdaterats.");
            } else {
                IO.println("Ingen rad uppdaterades.");
            }
        } catch (DateTimeParseException e) {
            IO.println("Ange ett giltigt födelsedatum i format ÅÅÅÅ-MM-DD.");
        } catch (NumberFormatException e) {
            IO.println("Ange ett giltigt numeriskt värde.");
        }
    }
}