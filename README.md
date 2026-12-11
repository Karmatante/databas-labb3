# Laboration 3 – JDBC och Spring Data JPA

Laboration i kursen Utveckling mot databaser på IT-Högskolan. Projektet består av två fristående Java-applikationer som hanterar personer i samma MySQL-databas. Syftet är att arbeta med databaskommunikation genom både JDBC och Spring Data JPA.

## Del 1 – JDBC

Applikationen använder JDBC, SQL, `PreparedStatement` och try-with-resources. Databasåtkomsten är separerad från användargränssnittet genom DAO-mönstret (Data Access Object).

Funktioner:

- Visa alla personer.
- Söka efter en person med ID.
- Söka efter personer med en inkomst över ett angivet värde.
- Lägga till personer.
- Uppdatera inkomst och personuppgifter.
- Ta bort personer.

## Del 2 – Spring Data JPA

Applikationen använder Spring Boot, Spring Data JPA och Hibernate. Koden är uppdelad i entiteter, repository, service och användargränssnitt.

Funktioner:

- Visa alla personer.
- Lägga till personer.
- Lägga till uppgifter till en person.
- Visa en person och tillhörande uppgifter.
- Ta bort en person tillsammans med dess uppgifter.

En person kan ha noll eller flera uppgifter. Varje uppgift tillhör exakt en person. Relationen är dubbelriktad och hanteras med JPA-annotationer. Serviceklassen ansvarar för validering och transaktioner. JPQL används för att hämta personer med tillhörande uppgifter.

## Projektstruktur

```text
databas-labb3/
├── person-management-jdbc/
│   ├── src/
│   └── pom.xml
├── person-management-jpa/
│   ├── src/
│   └── pom.xml
└── .gitignore
```

## Förutsättningar

- JDK 26 (JDBC-projektet använder Java 26; JPA-projektet har Java 25 som målversion).
- Maven och IntelliJ IDEA.
- En MySQL-server med databasen `jdbc_training` och en användare med nödvändiga behörigheter.
- För JDBC-delen: Maven-beroendet `se.iths.katharina:database-connection:1.1` måste vara tillgängligt, exempelvis i det lokala Maven-repositoryt. Om det saknas behöver biblioteket installeras från sitt eget projekt först.

## Databaskonfiguration

Båda applikationerna använder databasen `jdbc_training`. JDBC-delen förutsätter att tabellen `person` redan finns, med kolumnerna `person_id`, `first_name`, `last_name`, `dob` och `income`. `person_id` är en automatiskt genererad primärnyckel.

JPA-delen använder samma persontabell samt tabellen `task`, där `person_id` är en främmande nyckel till `person`. Hibernate kan skapa eller anpassa tabellerna vid uppstart med `ddl-auto=update`.

Konfigurationsfilerna ingår inte i Git-repositoryt eftersom de innehåller lokala databasuppgifter. Skapa dem enligt exemplen nedan och ersätt `DITT_LÖSENORD` med ditt eget lösenord. Anpassa vid behov databasnamn och användarnamn.

### JDBC

Skapa `person-management-jdbc/src/main/resources/config.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/jdbc_training
db.user=appuser
db.password=DITT_LÖSENORD
```

### Spring Data JPA

Skapa `person-management-jpa/src/main/resources/application.properties`:

```properties
spring.application.name=person-management-jpa
spring.datasource.url=jdbc:mysql://localhost:3306/jdbc_training
spring.datasource.username=appuser
spring.datasource.password=DITT_LÖSENORD
spring.jpa.hibernate.ddl-auto=update
spring.main.banner-mode=off
logging.level.root=WARN
spring.jpa.show-sql=false
```

## Starta applikationerna

1. Klona repositoryt och öppna respektive projekt via dess `pom.xml` i IntelliJ IDEA.
2. Kontrollera att Maven-beroendena är tillgängliga och att MySQL-servern är igång.
3. Skapa respektive konfigurationsfil enligt instruktionerna ovan.
4. Kör `Main.java` i det projekt du vill använda.

Båda applikationerna har en konsolbaserad meny. Ändringar som sparas i persontabellen blir tillgängliga i båda applikationerna. Använd JPA-applikationen för att ta bort en person med tillhörande uppgifter, eftersom dess borttagning hanterar relationen genom JPA-cascade.
