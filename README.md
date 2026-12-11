# Laboration 3 – JDBC och Spring Data JPA

## Om projektet

Laboration inom kursen Utveckling mot databaser på IT-Högskolan, Javautvecklarprogrammet.

Projektet består av två fristående konsolbaserade Java-applikationer som kommunicerar med samma MySQL-databas genom två olika tekniker: JDBC och Spring Data JPA.

Båda applikationerna hanterar personer. JPA-applikationen hanterar dessutom uppgifter som kan kopplas till en person.

## Syfte

Syftet med laborationen är att utveckla en förståelse för databaskommunikation i Java genom att arbeta med både direkt SQL-baserad databashantering och objektbaserad databashantering.

Projektet omfattar bland annat:

- Databasanslutningar i Java.
- CRUD-operationer.
- SQL och JPQL.
- Objektorienterad programmering.
- ORM (Object-Relational Mapping).
- Relationer mellan entiteter.
- Dependency Injection.
- Transaktionshantering.
- Inkapsling.
- Validering och undantagshantering.
- Separation av ansvarsområden.

## Teknologier

| Teknologi | Användningsområde |
|---|---|
| Java 26 | Programmeringsspråk och utvecklingsmiljö |
| MySQL | Relationsdatabas |
| JDBC | Direkt databaskommunikation |
| MySQL Connector/J | JDBC-drivrutin |
| Spring Boot | Konfiguration och uppstart |
| Spring Data JPA | Repositorybaserad databashantering |
| Hibernate | Implementation av JPA |
| JPQL | Objektbaserade databasfrågor |
| Maven | Byggverktyg och beroendehantering |
| Git | Versionshantering |
| IntelliJ IDEA | Utvecklingsmiljö |

JPA-projektet har Java 25 som konfigurerad målversion. JDBC-projektet använder Java 26.

---

## Del 1 – JDBC

JDBC-applikationen kommunicerar med MySQL genom SQL-satser som skrivs direkt i Java-koden.

Databasåtkomsten är separerad från användargränssnittet genom DAO-mönstret (Data Access Object).

### Funktionalitet

- Visa alla personer.
- Söka efter en person med ID.
- Söka efter personer med en inkomst över ett angivet värde.
- Lägga till en person.
- Uppdatera en persons inkomst.
- Uppdatera personuppgifter.
- Ta bort en person.
- Avsluta applikationen.

### Programarkitektur

```text
Användare
    |
PersonMenu
    |
PersonDAO / PersonDaoImpl
    |
DatabaseManager
    |
JDBC / MySQL Connector/J
    |
MySQL
```

### Klassernas ansvar

| Klass / Interface | Ansvar |
|---|---|
| Main | Startar applikationen och kopplar samman dess delar. |
| Person | Representerar en person. |
| PersonDAO | Definierar vilka databasoperationer som kan utföras. |
| PersonDaoImpl | Implementerar databasoperationerna med JDBC och SQL. |
| PersonMenu | Hanterar användarinteraktion och presentation. |
| Ansi | Innehåller konstanter för färger och formatering i konsolen. |

### Tekniska lösningar

- DAO-mönstret för att separera databasåtkomst från användargränssnittet.
- PreparedStatement för parametriserade SQL-satser.
- Try-with-resources för automatisk stängning av databasresurser.
- ResultSet för att läsa resultat från databasen.
- Omvandling av databasrader till Person-objekt.
- Extern konfiguration av databasanslutningen.
- Återanvändning av biblioteket database-connection.

### CRUD-operationer

| Operation | Funktion | SQL |
|---|---|---|
| Create | Lägga till person | INSERT |
| Read | Hämta och söka personer | SELECT |
| Update | Uppdatera personuppgifter | UPDATE |
| Delete | Ta bort person | DELETE |

---

## Del 2 – Spring Data JPA

JPA-applikationen använder Spring Boot, Spring Data JPA och Hibernate för databashantering.

I stället för att själv hantera JDBC-anslutningar och skriva SQL för varje operation arbetar applikationen med Java-objekt som är kopplade till databasens tabeller genom JPA.

### Funktionalitet

- Visa alla personer.
- Lägga till en person.
- Lägga till uppgifter till en person.
- Visa en person och tillhörande uppgifter.
- Ta bort en person tillsammans med dess uppgifter.
- Avsluta applikationen.

### Programarkitektur

```text
Användare
    |
PersonMenu
    |
PersonService
    |
PersonRepository
    |
Spring Data JPA
    |
Hibernate
    |
JDBC / MySQL Connector/J
    |
MySQL
```

### Klassernas ansvar

| Klass / Interface | Ansvar |
|---|---|
| Main | Startar Spring Boot och konsolmenyn. |
| Person | JPA-entitet som representerar en person. |
| Task | JPA-entitet som representerar en uppgift. |
| PersonRepository | Tillhandahåller databasoperationer för Person. |
| PersonService | Hanterar programlogik, validering och transaktioner. |
| PersonMenu | Hanterar användarinteraktion, presentation och felmeddelanden. |
| Ansi | Innehåller konstanter för konsolformatering. |

### Tekniska lösningar

- Spring Boots automatiska konfiguration.
- Constructor Injection för beroenden mellan klasser.
- JPA-annotationer för koppling mellan entiteter och databastabeller.
- Spring Data JPA och JpaRepository för databasoperationer.
- Hibernate för ORM och SQL-generering.
- Dubbelriktad relation mellan Person och Task.
- Cascade-operationer för hantering av tillhörande uppgifter.
- JPQL med LEFT JOIN FETCH.
- Transaktionshantering med @Transactional.
- Optional för hantering av sökresultat.
- Validering i användargränssnittet och serviceklassen.
- Skrivskyddad åtkomst till personens uppgiftslista.
- Hantering av service- och databasundantag.

### JPA-annotationer

| Annotation | Användningsområde |
|---|---|
| @Entity | Markerar en klass som JPA-entitet. |
| @Table | Anger vilken databastabell entiteten motsvarar. |
| @Id | Markerar entitetens identifierare. |
| @GeneratedValue | Anger automatisk ID-generering. |
| @Column | Konfigurerar kopplingen till en databaskolumn. |
| @OneToMany | Definierar relationen från Person till Task. |
| @ManyToOne | Definierar relationen från Task till Person. |
| @JoinColumn | Anger kolumnen för den främmande nyckeln. |

### Spring-annotationer

| Annotation | Användningsområde |
|---|---|
| @SpringBootApplication | Aktiverar Spring Boots grundläggande konfiguration. |
| @Component | Gör PersonMenu till en Spring-komponent. |
| @Service | Markerar PersonService som en servicekomponent. |
| @Transactional | Hanterar transaktioner kring serviceoperationer. |
| @Query | Definierar en anpassad JPQL-fråga. |
| @Param | Kopplar en metodparameter till en frågeparameter. |

### Relation mellan Person och Task

En person kan ha noll, en eller flera uppgifter.

Varje uppgift måste tillhöra exakt en person.

Relationen är dubbelriktad:

- Person innehåller en lista med Task-objekt.
- Task innehåller en referens till ett Person-objekt.

Task är relationens ägande sida eftersom tabellen task
innehåller den främmande nyckeln person_id.

Person använder mappedBy för att hänvisa till attributet
person i Task.

Metoden addTask() uppdaterar båda sidorna av relationen.

CascadeType.ALL gör att JPA-operationer på personen kan
föras vidare till personens uppgifter. När en person tas
bort genom JPA tas även dess tillhörande uppgifter bort.

### Hämtning av personer och uppgifter

Applikationen skiljer mellan två typer av hämtning:

- Hämtning av enbart en person.
- Hämtning av en person tillsammans med tillhörande uppgifter.

När endast personuppgifter behövs används findById().

När även uppgifterna behövs används följande JPQL-fråga:

```java
@Query("""
        SELECT p FROM Person p
        LEFT JOIN FETCH p.taskList
        WHERE p.id = :id
        """)
Optional<Person> findByIdWithTasks(@Param("id") Integer id);
```

LEFT JOIN gör att personer utan uppgifter också inkluderas.

FETCH gör att uppgiftslistan läses in som en del av hämtningen
innan serviceklassens transaktion avslutas.

### Transaktionshantering

Databasoperationerna i serviceklassen hanteras med
@Transactional.

Det innebär att Spring hanterar transaktionens start,
commit och eventuell rollback.

Läsande operationer använder:

```java
@Transactional(readOnly = true)
```

Operationer som sparar eller tar bort information använder:

```java
@Transactional
```

### Inkapsling

Personens uppgiftslista är privat.

För att förhindra att andra klasser ändrar listan direkt
returnerar getTaskList() en skrivskyddad vy:

```java
public List<Task> getTaskList() {
    return Collections.unmodifiableList(taskList);
}
```

Nya uppgifter läggs till genom addTask(), som även kopplar
uppgiften till personen.

---

## Databasmodell

Båda applikationerna använder MySQL-databasen jdbc_training.

### Tabellen person

| Kolumn | SQL-datatyp | Beskrivning |
|---|---|---|
| person_id | INT | Primärnyckel |
| first_name | VARCHAR(30) | Förnamn |
| last_name | VARCHAR(30) | Efternamn |
| dob | DATE | Födelsedatum |
| income | DOUBLE | Inkomst |

### Tabellen task

| Kolumn | SQL-datatyp | Beskrivning |
|---|---|---|
| id | INT | Primärnyckel |
| title | VARCHAR(255) | Uppgiftens titel |
| person_id | INT | Främmande nyckel |

Tabellbeskrivningen utgår från applikationens datamodell.

### ER-diagram

```mermaid
erDiagram
    PERSON ||--o{ TASK : has

    PERSON {
        int person_id PK
        varchar first_name
        varchar last_name
        date dob
        double income
    }

    TASK {
        int id PK
        varchar title
        int person_id FK
    }
```

---

## Jämförelse mellan JDBC och JPA

| Område | JDBC | Spring Data JPA |
|---|---|---|
| Databasfrågor | SQL | Repositorymetoder och JPQL |
| Anslutning | DatabaseManager och JDBC | Spring Boot och DataSource |
| SQL-generering | Manuell | Hibernate |
| Objektmappning | Manuell | ORM |
| Databasåtkomst | DAO | Repository |
| Resurshantering | Try-with-resources | Ramverkshanterad |
| Transaktioner | JDBC-baserad | @Transactional |
| Relationer | SQL och främmande nycklar | JPA-annotationer |
| Kodmängd för databasoperationer | Mer omfattande | Mindre omfattande |

---

## Validering och felhantering

Applikationerna innehåller kontroller av användarens inmatning.

JPA-applikationen innehåller bland annat kontroller av:

- Ogiltiga menyval.
- Ogiltiga person-ID.
- Personer som inte finns.
- Tomma textfält.
- För långa namn och uppgiftstitlar.
- Ogiltiga födelsedatum.
- Födelsedatum i framtiden.
- Negativa inkomster.
- Ogiltiga numeriska värden.

Validering sker både i användargränssnittet och, för
centrala programregler, i serviceklassen.

Följande undantag hanteras i JPA-applikationens meny:

- NumberFormatException
- IllegalArgumentException
- DataAccessException
- TransactionException

Användaren får ett felmeddelande och kan återgå till
huvudmenyn efter dessa hanterade undantag.

Borttagning av en person kräver bekräftelse.

---

## Projektstruktur

```text
databas-labb3/
|
|-- person-management-jdbc/
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/
|   |   |   |   |-- dao/
|   |   |   |   |-- model/
|   |   |   |   |-- ui/
|   |   |   |   |-- utility/
|   |   |   |   `-- Main.java
|   |   |   `-- resources/
|   |   `-- test/
|   `-- pom.xml
|
|-- person-management-jpa/
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/
|   |   |   |   |-- model/
|   |   |   |   |-- repository/
|   |   |   |   |-- service/
|   |   |   |   |-- ui/
|   |   |   |   |-- utility/
|   |   |   |   `-- Main.java
|   |   |   `-- resources/
|   |   `-- test/
|   `-- pom.xml
|
|-- .gitignore
`-- README.md
```

Paketstrukturen är förenklad i illustrationen.
Båda projekten har egna Maven-konfigurationer och kan
öppnas och köras oberoende av varandra.

---

## Installation och konfiguration

### Förutsättningar

- JDK 26.
- Maven.
- MySQL Server.
- IntelliJ IDEA eller motsvarande utvecklingsmiljö.
- En MySQL-användare med nödvändiga databasbehörigheter.
- Tillgång till biblioteket database-connection för JDBC-delen.

### Klona repositoryt

```bash
git clone https://github.com/Karmatante/databas-labb3.git
```

### Databas

Skapa databasen om den inte redan finns:

```sql
CREATE DATABASE IF NOT EXISTS jdbc_training;
```

Om tabellen person inte redan finns kan följande
grundstruktur användas:

```sql
USE jdbc_training;

CREATE TABLE IF NOT EXISTS person (
    person_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(30) NOT NULL,
    last_name VARCHAR(30) NOT NULL,
    dob DATE,
    income DOUBLE
);
```

JPA-applikationen kan skapa eller anpassa tabellen task
vid uppstart genom Hibernate.

### JDBC – Maven-beroende

JDBC-applikationen använder följande separata bibliotek:

```xml
<dependency>
    <groupId>se.iths.katharina</groupId>
    <artifactId>database-connection</artifactId>
    <version>1.1</version>
</dependency>
```

Biblioteket måste vara tillgängligt för Maven.
Om det saknas behöver det installeras från sitt
separata Maven-projekt innan JDBC-applikationen kan köras.

### JDBC – Databaskonfiguration

Skapa filen:

person-management-jdbc/src/main/resources/config.properties

```properties
db.url=jdbc:mysql://localhost:3306/jdbc_training
db.user=appuser
db.password=DITT_LÖSENORD
```

### JPA – Databaskonfiguration

Skapa filen:

person-management-jpa/src/main/resources/application.properties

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

Ersätt DITT_LÖSENORD med databasanvändarens lösenord.
Anpassa användarnamn och databasnamn vid behov.

### Starta applikationerna

1. Starta MySQL-servern.
2. Öppna respektive projekts pom.xml i IntelliJ IDEA.
3. Läs in Maven-beroendena.
4. Kontrollera databaskonfigurationen.
5. Kör Main.java.

---

## Säkerhet

Lokala konfigurationsfiler innehåller databasuppgifter
och inkluderas därför inte i Git-repositoryt.

Följande filer ignoreras genom .gitignore:

- config.properties
- application.properties

JDBC-applikationen använder parametriserade SQL-satser
genom PreparedStatement.

JPA-applikationens anpassade JPQL-fråga använder en
namngiven parameter i stället för att sammanfoga
användarens inmatning med frågesträngen.

---

## Testning

Applikationernas funktionalitet har kontrollerats genom
manuella funktionstester.

Testerna har bland annat omfattat:

- Databasanslutning.
- Hämtning av personer.
- Registrering av personer.
- Uppdatering av personuppgifter i JDBC.
- Sökning efter personer.
- Registrering av uppgifter i JPA.
- Visning av personer med och utan uppgifter.
- Hantering av obefintliga personer.
- Borttagning av personer.
- Kaskadborttagning av uppgifter genom JPA.
- Avbruten borttagning.
- Ogiltig användarinmatning.
- Kontroll av att information sparas i MySQL.

Båda applikationerna har även provkörts efter att de
organiserades i ett gemensamt Git-repository.

## Avgränsningar

Projektet är utvecklat som en utbildningslaboration.

- Applikationerna har konsolbaserade användargränssnitt.
- Enskilda uppgifter kan inte uppdateras eller tas bort
  genom JPA-applikationens meny.
- Personer med tillhörande uppgifter bör tas bort genom
  JPA-applikationen, som hanterar kaskadborttagning.
- Användarautentisering och behörighetskontroll på
  applikationsnivå ingår inte.
- Hibernate använder automatisk schemauppdatering i
  stället för ett separat verktyg för databasmigrering.
- Faktiska avbrott i databasanslutningen har inte
  testats separat.

---

## Utvecklare

Katharina Kieven

Javautvecklare – IT-Högskolan

Kurs: Utveckling mot databaser

December 2026
