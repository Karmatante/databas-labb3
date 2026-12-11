package se.iths.katharina.personmanagement;

import se.iths.katharina.personmanagement.dao.PersonDAO;
import se.iths.katharina.personmanagement.dao.PersonDaoImpl;
import se.iths.katharina.personmanagement.ui.PersonMenu;


public class Main {
    static void main() {
        PersonDAO personDAO = new PersonDaoImpl();

        PersonMenu personMenu = new PersonMenu(personDAO);
        personMenu.start();
    }
}
