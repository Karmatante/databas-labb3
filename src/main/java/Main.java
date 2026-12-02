import se.iths.katharina.jdbctraining.dao.PersonDAO;
import se.iths.katharina.jdbctraining.dao.PersonDaoImpl;
import se.iths.katharina.jdbctraining.ui.PersonMenu;

public class Main {
    static void main() {
        PersonDAO personDAO = new PersonDaoImpl();

        PersonMenu personMenu = new PersonMenu(personDAO);
        personMenu.start();
    }
}
