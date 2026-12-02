package es.upm.app.presentation;

import es.upm.app.presentation.cli.UserCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
@ActiveProfiles("test")
class UserCommandTest {
    @Autowired
    private UserCommand userCommand;

    @Test
    void testListUsersOk() {
        assertDoesNotThrow(() -> userCommand.listUsers());
    }
}
