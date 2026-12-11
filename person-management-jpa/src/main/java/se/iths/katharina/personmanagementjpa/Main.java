package se.iths.katharina.personmanagementjpa;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import se.iths.katharina.personmanagementjpa.ui.PersonMenu;

@SpringBootApplication
public class Main implements CommandLineRunner {
    private final PersonMenu personMenu;

    public Main(PersonMenu personMenu) {
        this.personMenu = personMenu;
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    // Start the console menu after Spring Boot has started.
    @Override
    public void run(String... args) {
        personMenu.start();
    }


}