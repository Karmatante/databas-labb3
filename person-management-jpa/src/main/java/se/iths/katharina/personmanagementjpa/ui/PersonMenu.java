package se.iths.katharina.personmanagementjpa.ui;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;
import se.iths.katharina.personmanagementjpa.model.Person;
import se.iths.katharina.personmanagementjpa.model.Task;
import se.iths.katharina.personmanagementjpa.service.PersonService;
import se.iths.katharina.personmanagementjpa.utility.Ansi;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
public class PersonMenu {

    private static final String MENU_BORDER = "━".repeat(44);
    private static final String DIVIDER = "─".repeat(44);

    private final PersonService personService;

    public PersonMenu(PersonService personService) {
        this.personService = personService;
    }

    // region Main menu
    // Display the menu until the user chooses to exit.
    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();
            // Handle errors so the user can return to the main menu.
            try {
                String input = IO.readln("Ange ditt menyval: ").strip();
                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1 -> showAllPersons();
                    case 2 -> addPerson();
                    case 3 -> addTaskToPerson();
                    case 4 -> showPersonWithTasks();
                    case 5 -> deletePerson();
                    case 0 -> {
                        printInfo("Applikationen avslutas.");
                        running = false;
                    }
                    default -> printError(
                            "Ogiltigt menyval. Försök igen.");
                }

            } catch (NumberFormatException e) {
                printError("Ange ett giltigt menyval.");
            } catch (IllegalArgumentException e) {
                printError(e.getMessage());
            }
            // Handle database errors after Spring has handled the transaction.
            catch (DataAccessException e) {
                printError("Ett databasfel har uppstått. Försök igen.");
            } catch (TransactionException e) {
                printError("Databasoperationen kunde inte slutföras.");
            }
        }
    }

    private void displayMenu() {
        IO.println("\n" + Ansi.BRIGHT_CYAN
                + MENU_BORDER + Ansi.RESET);

        IO.println(Ansi.BOLD + Ansi.BRIGHT_CYAN
                + "              PERSONREGISTER"
                + Ansi.RESET);

        IO.println(Ansi.BRIGHT_CYAN
                + MENU_BORDER + Ansi.RESET);

        printMenuOption(1, "Visa alla personer");
        printMenuOption(2, "Lägg till person");

        IO.println("");

        printMenuOption(3, "Lägg till uppgift till person");
        printMenuOption(4, "Visa person och uppgifter");

        IO.println("");

        printMenuOption(5, "Ta bort person");

        IO.println("");

        printMenuOption(0, "Avsluta");

        IO.println(Ansi.BRIGHT_CYAN
                + MENU_BORDER + Ansi.RESET);
    }

    private void printMenuOption(int number, String text) {
        String color = number == 0
                ? Ansi.BRIGHT_YELLOW
                : Ansi.BRIGHT_CYAN;

        IO.println(color + "[" + number + "] "
                + Ansi.RESET + text);
    }
//endregion

    // region Menu operations
    private void showAllPersons() {
        printHeading("VISA ALLA PERSONER");

        List<Person> persons = personService.getAllPersons();

        if (persons.isEmpty()) {
            printInfo("Inga personer hittades.");
            return;
        }

        printInfo("Antal registrerade personer: " + persons.size());
        IO.println("");

        printPersons(persons);
    }

    private void addPerson() {
        printOperationHeading("LÄGG TILL PERSON");

        String firstName = readText("Förnamn", 30);

        if (firstName == null) {
            return;
        }

        String lastName = readText("Efternamn", 30);

        if (lastName == null) {
            return;
        }

        LocalDate dob = readDob();

        if (dob == null) {
            return;
        }

        Double income = readIncome();

        if (income == null) {
            return;
        }

        Person person = new Person(
                firstName, lastName, dob, income);

        personService.addPerson(person);

        printSuccess("Personen har lagts till: "
                + fullName(person));
    }

    private void addTaskToPerson() {
        printOperationHeading("LÄGG TILL UPPGIFT");

        Integer inputId = readId();

        if (inputId == null) {
            return;
        }

        Optional<Person> optionalPerson =
                personService.findPersonById(inputId);

        if (optionalPerson.isEmpty()) {
            printError("Personen hittades inte.");
            return;
        }

        Person person = optionalPerson.get();

        IO.println("");

        printInfo("Vald person: " + fullName(person));

        IO.println("");

        String inputTask = readText("Uppgiftens titel", 255);

        if (inputTask == null) {
            return;
        }

        boolean success =
                personService.addTaskToPerson(inputId, inputTask);

        if (success) {
            printSuccess("Uppgiften har lagts till.");
        } else {
            printError("Personen hittades inte.");
        }
    }

    private void showPersonWithTasks() {
        printOperationHeading("VISA PERSON OCH UPPGIFTER");

        Integer inputId = readId();

        if (inputId == null) {
            return;
        }

        Optional<Person> optionalPerson =
                personService.findPersonWithTasks(inputId);

        if (optionalPerson.isEmpty()) {
            printError("Personen hittades inte.");
            return;
        }

        Person person = optionalPerson.get();

        printPersonDetails(person);
        printTasks(person.getTaskList());
    }

    private void deletePerson() {
        printOperationHeading("TA BORT PERSON");

        Integer inputId = readId();

        if (inputId == null) {
            return;
        }

        Optional<Person> optionalPerson =
                personService.findPersonWithTasks(inputId);

        if (optionalPerson.isEmpty()) {
            printError("Personen hittades inte.");
            return;
        }

        Person person = optionalPerson.get();

        printPersonDetails(person);

        IO.println("");

        printInfo("Antal tillhörande uppgifter: "
                + person.getTaskList().size());

        printInfo("Personens samtliga uppgifter kommer också att tas bort.");

        IO.println("");

        // Ask for confirmation before deleting the person and their tasks.
        if (!confirmAction("Vill du verkligen ta bort personen?")) {
            printInfo("Borttagningen avbröts.");
            return;
        }

        boolean success = personService.deletePerson(inputId);

        if (success) {
            printSuccess(fullName(person)
                    + " och tillhörande uppgifter har tagits bort.");
        } else {
            printError("Personen hittades inte.");
        }
    }
//endregion

    // region Input and validation
    // Keep asking until the user enters a valid ID or cancels.
    private Integer readId() {
        while (true) {
            String input =
                    IO.readln("Ange personens ID: ").strip();

            if (isCancelled(input)) {
                return null;
            }

            try {
                int id = Integer.parseInt(input);

                if (id <= 0) {
                    printError("ID måste vara ett positivt heltal.");
                    continue;
                }

                return id;

            } catch (NumberFormatException e) {
                printError("Ange ett giltigt ID.");
            }
        }
    }

    // Read text and check that it is not empty or too long.
    private String readText(String label, int maxLength) {
        while (true) {
            String input = IO.readln(
                    "Ange " + label.toLowerCase(Locale.ROOT)
                            + ": ").strip();

            if (isCancelled(input)) {
                return null;
            }

            if (input.isBlank()) {
                printError(label + " får inte vara tomt.");
                continue;
            }

            if (input.length() > maxLength) {
                printError(label + " får innehålla högst "
                        + maxLength + " tecken.");
                continue;
            }

            return input;
        }
    }

    private LocalDate readDob() {
        while (true) {
            String input = IO.readln(
                    "Ange födelsedatum (ÅÅÅÅ-MM-DD): ").strip();

            if (isCancelled(input)) {
                return null;
            }

            try {
                LocalDate dob = LocalDate.parse(input);

                if (dob.isAfter(LocalDate.now())) {
                    printError(
                            "Födelsedatumet får inte ligga i framtiden.");
                    continue;
                }

                return dob;

            } catch (DateTimeParseException e) {
                printError(
                        "Ange ett giltigt födelsedatum i format ÅÅÅÅ-MM-DD.");
            }
        }
    }

    private Double readIncome() {
        while (true) {
            String input = IO.readln("Ange inkomst: ").strip();

            if (isCancelled(input)) {
                return null;
            }

            try {
                double income = Double.parseDouble(input);

                if (!Double.isFinite(income)) {
                    printError("Ange ett giltigt tal.");
                    continue;
                }

                if (income < 0) {
                    printError("Inkomsten får inte vara negativ.");
                    continue;
                }

                return income;

            } catch (NumberFormatException e) {
                printError(
                        "Ange en giltig inkomst. Använd punkt som decimaltecken.");
            }
        }
    }

    private boolean confirmAction(String message) {
        while (true) {
            String input = IO.readln(
                    message + " [J/N]: ").strip();

            if (input.equalsIgnoreCase("J")) {
                return true;
            }

            if (input.equalsIgnoreCase("N")
                    || input.equalsIgnoreCase("Q")) {
                return false;
            }

            printError("Ange J för ja eller N för nej.");
        }
    }

    // Allow the user to cancel an operation by entering Q or q.
    private boolean isCancelled(String input) {
        if ("Q".equalsIgnoreCase(input)) {
            printInfo("Åtgärden har avbrutits.");
            return true;
        }

        return false;
    }
//endregion

    // region Data presentation
    private void printPersons(List<Person> persons) {
        for (Person person : persons) {
            IO.println(Ansi.BRIGHT_CYAN + "#" + person.getId()
                    + Ansi.RESET + " " + Ansi.BOLD
                    + fullName(person) + Ansi.RESET);

            IO.println(Ansi.BRIGHT_BLACK
                    + "   Födelsedatum    Inkomst"
                    + Ansi.RESET);

            // Align the date of birth and income in separate columns.
            IO.println(String.format("   %-15s %s",
                    birthDateText(person), incomeText(person)));

            IO.println("");
        }

        printDivider();
    }

    private void printPersonDetails(Person person) {
        IO.println("");

        printSubheading("PERSONUPPGIFTER");

        IO.println("ID:              " + person.getId());
        IO.println("Namn:            " + fullName(person));
        IO.println("Födelsedatum:    " + birthDateText(person));
        IO.println("Inkomst:         " + incomeText(person));

        printDivider();
    }

    private void printTasks(List<Task> tasks) {
        IO.println("");

        printSubheading("TILLHÖRANDE UPPGIFTER ("
                + tasks.size() + ")");

        if (tasks.isEmpty()) {
            printInfo("Personen har inga uppgifter.");
        } else {
            int number = 1;

            for (Task task : tasks) {
                IO.println("  " + number + ". " + task.getTitle());
                number++;
            }
        }

        printDivider();
    }

    private String fullName(Person person) {
        return person.getFirstName() + " "
                + person.getLastName();
    }

    private String birthDateText(Person person) {
        if (person.getDob() == null) {
            return "Ej angivet";
        }

        return person.getDob().toString();
    }

    private String incomeText(Person person) {
        if (person.getIncome() == null) {
            return "Ej angiven";
        }

        return Person.formatIncome(person.getIncome());
    }
//endregion

    // region Console formatting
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

    private void printSubheading(String title) {
        IO.println(Ansi.BOLD + Ansi.BRIGHT_CYAN
                + title + Ansi.RESET);

        printDivider();
    }

    private void printDivider() {
        IO.println(Ansi.BRIGHT_BLACK
                + DIVIDER + Ansi.RESET);
    }
//endregion

    // region User feedback
    private void printInfo(String message) {
        IO.println(Ansi.BRIGHT_YELLOW
                + message + Ansi.RESET);
    }

    private void printSuccess(String message) {
        IO.println(Ansi.BRIGHT_GREEN
                + "✓ " + message + Ansi.RESET);
    }

    private void printError(String message) {
        IO.println(Ansi.BRIGHT_RED
                + message + Ansi.RESET);
    }
    //endregion
}
