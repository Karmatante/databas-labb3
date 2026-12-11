package se.iths.katharina.personmanagement.ui;

import se.iths.katharina.personmanagement.dao.PersonDAO;
import se.iths.katharina.personmanagement.model.Person;
import se.iths.katharina.personmanagement.utility.Ansi;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PersonMenu {

    private final PersonDAO personDAO;

    public PersonMenu(PersonDAO personDAO) {
        this.personDAO = personDAO;
    }

    private void displayMenu() {
        IO.println("\n" + Ansi.BRIGHT_CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + Ansi.RESET);
        IO.println(Ansi.BOLD + Ansi.BRIGHT_CYAN + "              PERSONREGISTER" + Ansi.RESET);
        IO.println(Ansi.BRIGHT_CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + Ansi.RESET);

        printMenuOption(1, "Visa alla personer");
        printMenuOption(2, "Sök person efter ID");
        printMenuOption(3, "Sök personer efter inkomst");
        IO.println("");
        printMenuOption(4, "Lägg till person");
        printMenuOption(5, "Uppdatera inkomst");
        printMenuOption(6, "Uppdatera personuppgifter");
        printMenuOption(7, "Ta bort person");
        IO.println("");
        printMenuOption(0, "Avsluta");
        IO.println(Ansi.BRIGHT_CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + Ansi.RESET);
    }

    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();

            try {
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
                        printInfo("Applikationen avslutas.");
                        running = false;
                    }
                    default -> printError("Ogiltigt menyval. Försök igen.");
                }

            } catch (NumberFormatException e) {
                printError("Fel inmatning. Försök igen.");
            }
        }
    }

    private void showAllPersons() {
        printHeading("VISA ALLA PERSONER");

        List<Person> persons = personDAO.getAllPersons();

        if (!persons.isEmpty()) {
            printInfo("Antal registrerade personer: "
                    + persons.size());
            IO.println("");
        }

        printPersons(persons);
    }

    private void findPersonById() {
        printOperationHeading("SÖK PERSON EFTER ID");

        Person person = readPerson();

        if (person == null) {
            return;
        }

        printPersonDetails(person);
    }

    private void findPersonByIncome() {
        printOperationHeading("SÖK PERSONER EFTER INKOMST");

        while (true) {
            Double income = readIncome(
                    "Visa personer med en inkomst över: ",
                    null, false);

            if (income == null) {
                return;
            }

            List<Person> persons = personDAO.getPersonsByIncome(income);

            if (printPersons(persons)) {
                break;
            }
        }
    }

    private void addPerson() {
        printOperationHeading("LÄGG TILL PERSON");

        String firstName = readName("Förnamn", null);

        if (firstName == null) {
            return;
        }

        String lastName = readName("Efternamn", null);

        if (lastName == null) {
            return;
        }

        LocalDate dob = readDob(null);

        if (dob == null) {
            return;
        }

        Double income = readIncome("Ange inkomst: ", null, true);

        if (income == null) {
            return;
        }

        int rows = personDAO.insertPerson(
                firstName, lastName, dob, income);

        if (rows == 1) {
            printSuccess("Personen har lagts till: "
                    + firstName + " " + lastName);
        } else {
            printError("Personen kunde inte läggas till.");
        }
    }

    private void updateIncome() {
        printOperationHeading("UPPDATERA INKOMST");

        Person person = readPerson();

        if (person == null) {
            return;
        }

        printPersonDetails(person);

        Double income = readIncome(
                "Den uppdaterade inkomsten är: ", null, true);

        if (income == null) {
            return;
        }

        int rows = personDAO.updateIncome(person.getId(), income);

        if (rows == 1) {
            printSuccess("Personens inkomst har uppdaterats: "
                    + person.getFirstName() + " "
                    + person.getLastName());

            IO.println("Den nya inkomsten är: "
                    + Person.formatIncome(income));
        } else {
            printError("Personens inkomst kunde inte uppdateras.");
        }
    }

    private void updatePerson() {
        printOperationHeading("UPPDATERA PERSONUPPGIFTER");

        Person person = readPerson();

        if (person == null) {
            return;
        }

        printInfo("Tryck Enter för att behålla nuvarande värde.");

        String firstName = readName(
                "Förnamn", person.getFirstName());

        if (firstName == null) {
            return;
        }

        String lastName = readName(
                "Efternamn", person.getLastName());

        if (lastName == null) {
            return;
        }

        LocalDate dob = readDob(person.getDob());

        if (dob == null) {
            return;
        }

        Double income = readIncome(
                "Inkomst [" + Person.formatIncome(person.getIncome()) + "]: ",
                person.getIncome(), true);

        if (income == null) {
            return;
        }

        int rows = personDAO.updatePerson(
                person.getId(), firstName, lastName, dob, income);

        if (rows == 1) {
            printSuccess("Personuppgifterna har uppdaterats.");
        } else {
            printError("Ingen rad uppdaterades.");
        }
    }

    private void deletePerson() {
        printOperationHeading("TA BORT PERSON");

        Person person = readPerson();

        if (person == null) {
            return;
        }

        printPersonDetails(person);

        while (true) {
            String confirmation = IO.readln(
                    "Vill du verkligen ta bort personen? (J/N): ");

            if (isCancelled(confirmation)
                    || confirmation.equalsIgnoreCase("N")) {
                printInfo("Borttagningen har avbrutits.");
                return;
            }

            if (confirmation.equalsIgnoreCase("J")) {
                break;
            }

            printError("Ange J eller N.");
        }

        int rows = personDAO.deletePerson(person.getId());

        if (rows == 1) {
            printSuccess("Personen har tagits bort från databasen.");
        } else {
            printError("Personen kunde inte tas bort.");
        }
    }

    private Person readPerson() {
        while (true) {
            String inputId = IO.readln("Ange ID: ");

            if (isCancelled(inputId)) {
                return null;
            }

            try {
                int personId = Integer.parseInt(inputId);

                if (personId <= 0) {
                    printError("ID måste vara större än 0.");
                    continue;
                }

                Person person = personDAO.getPersonById(personId);

                if (person == null) {
                    printInfo("Ingen person hittades.");
                    continue;
                }

                return person;

            } catch (NumberFormatException e) {
                printError("Ange ett giltigt ID.");
            }
        }
    }

    private String readName(String label, String currentValue) {
        while (true) {
            String prompt;

            if (currentValue == null) {
                prompt = "Ange " + label.toLowerCase() + ": ";
            } else {
                prompt = label + " [" + currentValue + "]: ";
            }

            String name = IO.readln(prompt);

            if (isCancelled(name)) {
                return null;
            }

            if (name.isBlank()) {
                if (currentValue != null) {
                    return currentValue;
                }

                printError(label + " får inte vara tomt.");
                continue;
            }

            return name;
        }
    }

    private LocalDate readDob(LocalDate currentValue) {
        while (true) {
            String prompt;

            if (currentValue == null) {
                prompt = "Ange födelsedatum (ÅÅÅÅ-MM-DD): ";
            } else {
                prompt = "Födelsedatum [" + currentValue + "]: ";
            }

            String inputDob = IO.readln(prompt);

            if (isCancelled(inputDob)) {
                return null;
            }

            try {
                LocalDate dob;

                if (inputDob.isBlank() && currentValue != null) {
                    dob = currentValue;
                } else {
                    dob = LocalDate.parse(inputDob);
                }

                if (dob.isAfter(LocalDate.now())) {
                    printError("Födelsedatumet får inte ligga i framtiden.");
                    continue;
                }

                return dob;

            } catch (DateTimeParseException e) {
                printError("Ange ett giltigt födelsedatum i format ÅÅÅÅ-MM-DD.");
            }
        }
    }

    private Double readIncome(String prompt, Double currentValue,
                              boolean requireFinite) {
        while (true) {
            String inputIncome = IO.readln(prompt);

            if (isCancelled(inputIncome)) {
                return null;
            }

            try {
                double income;

                if (inputIncome.isBlank() && currentValue != null) {
                    income = currentValue;
                } else {
                    income = Double.parseDouble(inputIncome);
                }

                if (income < 0) {
                    printError("Inkomsten får inte vara negativ.");
                    continue;
                }

                if (requireFinite && !Double.isFinite(income)) {
                    printError("Ange ett giltigt tal.");
                    continue;
                }

                return income;

            } catch (NumberFormatException e) {
                printError("Ange en giltig inkomst. Använd punkt som decimaltecken.");
            }
        }
    }

    private boolean isCancelled(String input) {
        return "Q".equalsIgnoreCase(input);
    }

    private boolean printPersons(List<Person> persons) {
        if (persons.isEmpty()) {
            printInfo("Inga personer hittades.");
            return false;
        }

        for (Person person : persons) {
            IO.println(Ansi.BRIGHT_CYAN + "#" + person.getId()
                    + Ansi.RESET + " " + Ansi.BOLD
                    + person.getFirstName() + " "
                    + person.getLastName() + Ansi.RESET);

            IO.println(Ansi.BRIGHT_BLACK
                    + "   Födelsedatum    Inkomst"
                    + Ansi.RESET);

            IO.println(String.format("   %-15s %s",
                    person.getDob(),
                    Person.formatIncome(person.getIncome())));

            IO.println("");
        }

        IO.println(Ansi.BRIGHT_BLACK
                + "────────────────────────────────────────────"
                + Ansi.RESET);

        return true;
    }

    private void printPersonDetails(Person person) {
        IO.println("");

        IO.println(Ansi.BOLD + Ansi.BRIGHT_CYAN
                + "PERSONUPPGIFTER" + Ansi.RESET);

        IO.println(Ansi.BRIGHT_BLACK
                + "────────────────────────────────────────────"
                + Ansi.RESET);

        IO.println("ID:              " + person.getId());
        IO.println("Namn:            " + person.getFirstName()
                + " " + person.getLastName());
        IO.println("Födelsedatum:    " + person.getDob());
        IO.println("Inkomst:         "
                + Person.formatIncome(person.getIncome()));

        IO.println(Ansi.BRIGHT_BLACK
                + "────────────────────────────────────────────"
                + Ansi.RESET);
    }

    private void printMenuOption(int number, String text) {
        String color = number == 0 ? Ansi.BRIGHT_YELLOW : Ansi.BRIGHT_CYAN;
        IO.println(color + "[" + number + "] " + Ansi.RESET + text);
    }

    private void printHeading(String title) {
        IO.println("\n" + Ansi.BOLD + Ansi.BRIGHT_CYAN
                + "━━━ " + title + " ━━━" + Ansi.RESET);
        IO.println("");
    }

    private void printOperationHeading(String title) {
        printHeading(title);
        printInfo("[Q] Återgå till huvudmenyn");
        IO.println("");
    }

    private void printError(String message) {
        IO.println(Ansi.BRIGHT_RED + message + Ansi.RESET);
    }

    private void printSuccess(String message) {
        IO.println(Ansi.BRIGHT_GREEN + "✓ " + message + Ansi.RESET);
    }

    private void printInfo(String message) {
        IO.println(Ansi.BRIGHT_YELLOW + message + Ansi.RESET);
    }
}
