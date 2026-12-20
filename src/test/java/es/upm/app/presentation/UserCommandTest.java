package es.upm.app.presentation;

import es.upm.app.data.model.User;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.presentation.cli.UserCommand;
import es.upm.app.services.exceptions.ConflictException;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserCommandTest {
    @Autowired
    private UserCommand userCommand;
    @Autowired
    private UserRepository userRepository;

    @Test
    void testListUsersOk() {
        String table = assertDoesNotThrow(() -> userCommand.listUsers());
        assertNotNull(table);
        assertFalse(table.isBlank());
    }

    @Test
    void testCreateUserOk() {
        User user = userCommand.createUser(
                "new-user",
                "new-user@upm.es",
                "2000-01-01",
                User.Gender.MALE,
                true
        );

        assertAll(
                () -> assertNotNull(user.getId()),
                () -> assertEquals("new-user", user.getName()),
                () -> assertEquals("new-user@upm.es", user.getEmail()),
                () -> assertEquals(LocalDate.of(2000, 1, 1), user.getDateOfBirth()),
                () -> assertEquals(User.Gender.MALE, user.getGender()),
                () -> assertTrue(user.getActive()),
                () -> assertTrue(userRepository.findByEmail("new-user@upm.es").isPresent())
        );
    }

    @Test
    void testCreateUserDefaultsActiveToTrue() {
        User user = userCommand.createUser(
                "default-active",
                "default-active@upm.es",
                "2000-01-01",
                User.Gender.FEMALE,
                null
        );

        assertTrue(user.getActive());
    }

    @Test
    void testCreateUserPreservesInactive() {
        User user = userCommand.createUser(
                "inactive-user",
                "inactive-user@upm.es",
                "2000-01-01",
                User.Gender.OTHER,
                false
        );

        assertFalse(user.getActive());
    }

    @Test
    void testCreateUserValidationFails() {
        assertThrows(IllegalArgumentException.class, () -> userCommand.createUser(
                " ",
                "invalid-user@upm.es",
                "2000-01-01",
                User.Gender.MALE,
                true
        ));
        assertTrue(userRepository.findByEmail("invalid-user@upm.es").isEmpty());
    }

    @Test
    void testCreateUserInvalidDateOfBirth() {
        assertThrows(DateTimeParseException.class, () -> userCommand.createUser(
                "invalid-date",
                "invalid-date@upm.es",
                "not-a-date",
                User.Gender.MALE,
                true
        ));
        assertTrue(userRepository.findByEmail("invalid-date@upm.es").isEmpty());
    }

    @Test
    void testCreateUserDuplicateEmail() {
        assertThrows(ConflictException.class, () -> userCommand.createUser(
                "duplicate-user",
                "user1@upm.es",
                "2000-01-01",
                User.Gender.MALE,
                true
        ));
    }

    @Test
    void testReadUserOk() {
        User created = userCommand.createUser(
                "read-user",
                "read-user@upm.es",
                "2000-01-01",
                User.Gender.NON_BINARY,
                true
        );

        User read = userCommand.readUser(created.getId());

        assertEquals(created.getId(), read.getId());
        assertEquals("read-user@upm.es", read.getEmail());
        assertEquals("read-user", read.getName());
    }

    @Test
    void testReadUserNotFound() {
        assertThrows(NotFoundException.class, () -> userCommand.readUser(-1L));
    }

    @Test
    void testDeleteUserOk() {
        User created = userCommand.createUser(
                "delete-user",
                "delete-user@upm.es",
                "2000-01-01",
                User.Gender.PREFER_NOT_TO_SAY,
                true
        );
        assertTrue(userRepository.findById(created.getId()).isPresent());

        userCommand.deleteUser(created.getId());

        assertTrue(userRepository.findById(created.getId()).isEmpty());
    }

    @Test
    void testDeleteUserNotFound() {
        assertThrows(NotFoundException.class, () -> userCommand.deleteUser(-1L));
    }
}
