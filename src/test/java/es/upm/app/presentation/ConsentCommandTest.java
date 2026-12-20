package es.upm.app.presentation;

import es.upm.app.data.model.Consent;
import es.upm.app.data.model.ConsentPurpose;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.presentation.cli.ConsentCommand;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ConsentCommandTest {
    @Autowired
    private ConsentCommand consentCommand;
    @Autowired
    private ConsentRepository consentRepository;
    @Autowired
    private UserRepository userRepository;

    private User persistUser(String email) {
        return userRepository.saveAndFlush(User.builder()
                .name("consent-command-user")
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE)
                .active(true)
                .build());
    }

    @Test
    void testCreateConsentOk() {
        User user = persistUser("consent-command@upm.es");
        LocalDateTime revokedAt = LocalDateTime.of(2025, 2, 1, 12, 0);

        Consent created = consentCommand.createConsent(user.getId(), "web", ConsentPurpose.BASIC, revokedAt);

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals(user.getId(), created.getUser().getId()),
                () -> assertEquals("web", created.getSource()),
                () -> assertEquals(ConsentPurpose.BASIC, created.getPurpose()),
                () -> assertEquals(revokedAt, created.getRevokedAt()),
                () -> assertNotNull(created.getGrantedAt()),
                () -> assertTrue(consentRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateConsentWithNullRevokedAt() {
        User user = persistUser("consent-command-null-revoked@upm.es");

        Consent created = consentCommand.createConsent(user.getId(), "mobile", ConsentPurpose.MARKETING, null);

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertNull(created.getRevokedAt()),
                () -> assertNotNull(created.getGrantedAt()),
                () -> assertTrue(consentRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateConsentValidationFails() {
        User user = persistUser("consent-command-invalid@upm.es");
        long consentCount = consentRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> consentCommand.createConsent(user.getId(), null, ConsentPurpose.BASIC, null));
        assertEquals(consentCount, consentRepository.count());
    }

    @Test
    void testCreateConsentUserNotFound() {
        assertThrows(NotFoundException.class,
                () -> consentCommand.createConsent(-1L, "web", ConsentPurpose.BASIC, null));
    }
}
