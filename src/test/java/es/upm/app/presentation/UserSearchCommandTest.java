package es.upm.app.presentation;

import es.upm.app.data.model.User;
import es.upm.app.presentation.cli.UserCommand;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserSearchCommandTest {
    @Autowired
    private UserCommand userCommand;

    private User createUser(String name, String email) {
        return this.userCommand.createUser(name, email, "2000-01-01", User.Gender.OTHER, true);
    }

    @Test
    void testFindUserByEmailOk() {
        User user = this.userCommand.findUserByEmail("user2@upm.es");

        assertEquals("user2", user.getName());
        assertEquals("user2@upm.es", user.getEmail());
    }

    @Test
    void testFindUserByEmailNotFound() {
        assertThrows(NotFoundException.class,
                () -> this.userCommand.findUserByEmail("missing-user@upm.es"));
    }

    @Test
    void testFindUsersByNameOk() {
        this.createUser("same-search-name", "same-search-first@upm.es");
        this.createUser("same-search-name", "same-search-second@upm.es");

        String table = this.userCommand.findUsersByName("same-search-name");

        assertTrue(table.contains("same-search-first@upm.es"));
        assertTrue(table.contains("same-search-second@upm.es"));
    }

    @Test
    void testFindUsersByNameReturnsEmptyTableWhenNoMatch() {
        String table = this.userCommand.findUsersByName("missing-search-name");

        assertTrue(table.contains("Tabla vacía"));
    }

    @Test
    void testFindUsersEmailByNameOk() {
        this.createUser("email-search-name", "email-search-first@upm.es");
        this.createUser("email-search-name", "email-search-second@upm.es");

        List<String> emails = this.userCommand.findUsersEmailByName("email-search-name");

        assertEquals(2, emails.size());
        assertTrue(emails.contains("email-search-first@upm.es"));
        assertTrue(emails.contains("email-search-second@upm.es"));
    }

    @Test
    void testFindUsersEmailByNameReturnsEmptyWhenNoMatch() {
        assertTrue(this.userCommand.findUsersEmailByName("missing-email-search-name").isEmpty());
    }
}
