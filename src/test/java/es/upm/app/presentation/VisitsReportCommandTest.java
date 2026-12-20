package es.upm.app.presentation;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.presentation.cli.VisitsReportCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VisitsReportCommandTest {
    @Autowired
    private VisitsReportCommand visitsReportCommand;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ParkRepository parkRepository;

    @Test
    void testFindVisitsByYearReportsTicketsGroupedByEmail() {
        User user = userRepository.saveAndFlush(User.builder()
                .name("visits-report-user")
                .email("visits-report@upm.es")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE)
                .active(true)
                .build());
        Park park = parkRepository.saveAndFlush(Park.builder()
                .name("Visits Report Park")
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme")
                .build());
        ticketRepository.saveAndFlush(Ticket.builder()
                .user(user)
                .park(park)
                .type(Ticket.TicketType.STANDARD)
                .price(new BigDecimal("29.90"))
                .purchaseDate(LocalDate.of(2025, 6, 1))
                .validDate(LocalDate.of(2025, 6, 2))
                .build());

        String report = visitsReportCommand.findVisitsByYear(2025);

        assertTrue(report.contains("visits-report@upm.es"));
        assertTrue(report.contains("1"));
    }
}
