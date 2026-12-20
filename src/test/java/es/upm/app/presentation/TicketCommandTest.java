package es.upm.app.presentation;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.presentation.cli.TicketCommand;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TicketCommandTest {
    @Autowired
    private TicketCommand ticketCommand;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ParkRepository parkRepository;

    private User persistUser(String email) {
        return userRepository.saveAndFlush(User.builder()
                .name("ticket-command-user")
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE)
                .active(true)
                .build());
    }

    private Park persistPark(String name) {
        return parkRepository.saveAndFlush(Park.builder()
                .name(name)
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme")
                .build());
    }

    @Test
    void testCreateTicketOk() {
        User user = persistUser("ticket-command@upm.es");
        Park park = persistPark("Ticket Command Park");
        LocalDate validDate = LocalDate.now().plusDays(1);

        Ticket created = ticketCommand.createTicket(
                user.getId(),
                park.getId(),
                Ticket.TicketType.FAST_PASS,
                new BigDecimal("49.90"),
                validDate.toString()
        );

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals(user.getId(), created.getUser().getId()),
                () -> assertEquals("ticket-command@upm.es", created.getUser().getEmail()),
                () -> assertEquals(park.getId(), created.getPark().getId()),
                () -> assertEquals("Ticket Command Park", created.getPark().getName()),
                () -> assertEquals(Ticket.TicketType.FAST_PASS, created.getType()),
                () -> assertEquals(0, created.getPrice().compareTo(new BigDecimal("49.90"))),
                () -> assertEquals(validDate, created.getValidDate()),
                () -> assertEquals(LocalDate.now(), created.getPurchaseDate()),
                () -> assertTrue(ticketRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateTicketNegativePriceValidationFails() {
        User user = persistUser("ticket-command-invalid-price@upm.es");
        Park park = persistPark("Ticket Command Invalid Price Park");
        long ticketCount = ticketRepository.count();

        assertThrows(IllegalArgumentException.class, () -> ticketCommand.createTicket(
                user.getId(),
                park.getId(),
                Ticket.TicketType.STANDARD,
                new BigDecimal("-1"),
                LocalDate.now().plusDays(1).toString()
        ));
        assertEquals(ticketCount, ticketRepository.count());
    }

    @Test
    void testCreateTicketNullTypeValidationFails() {
        User user = persistUser("ticket-command-invalid-type@upm.es");
        Park park = persistPark("Ticket Command Invalid Type Park");
        long ticketCount = ticketRepository.count();

        assertThrows(IllegalArgumentException.class, () -> ticketCommand.createTicket(
                user.getId(),
                park.getId(),
                null,
                new BigDecimal("29.90"),
                LocalDate.now().plusDays(1).toString()
        ));
        assertEquals(ticketCount, ticketRepository.count());
    }

    @Test
    void testCreateTicketUserNotFound() {
        Park park = persistPark("Ticket Command User Not Found Park");

        assertThrows(NotFoundException.class, () -> ticketCommand.createTicket(
                -1L,
                park.getId(),
                Ticket.TicketType.STANDARD,
                new BigDecimal("29.90"),
                LocalDate.now().plusDays(1).toString()
        ));
    }

    @Test
    void testCreateTicketParkNotFound() {
        User user = persistUser("ticket-command-no-park@upm.es");

        assertThrows(NotFoundException.class, () -> ticketCommand.createTicket(
                user.getId(),
                -1L,
                Ticket.TicketType.STANDARD,
                new BigDecimal("29.90"),
                LocalDate.now().plusDays(1).toString()
        ));
    }

    @Test
    void testListTicketsOk() {
        User user = persistUser("ticket-command-list@upm.es");
        Park park = persistPark("Ticket Command List Park");
        ticketCommand.createTicket(
                user.getId(),
                park.getId(),
                Ticket.TicketType.STANDARD,
                new BigDecimal("29.90"),
                LocalDate.now().plusDays(1).toString()
        );

        String table = assertDoesNotThrow(() -> ticketCommand.listTickets());

        assertNotNull(table);
        assertFalse(table.isBlank());
        assertTrue(table.contains("User(id=" + user.getId() + ")"));
        assertTrue(table.contains("Park(id=" + park.getId() + ")"));
    }

    @Test
    void testFindTicketsByUserParkType() {
        User user = persistUser("ticket-command-filter@upm.es");
        Park park = persistPark("Ticket Command Filter Park");
        ticketCommand.createTicket(user.getId(), park.getId(), Ticket.TicketType.STANDARD,
                new BigDecimal("29.90"), LocalDate.now().plusDays(1).toString());
        ticketCommand.createTicket(user.getId(), park.getId(), Ticket.TicketType.FAST_PASS,
                new BigDecimal("49.90"), LocalDate.now().plusDays(1).toString());

        String table = ticketCommand.findTicketsByUserParkType(
                "ticket-command-user", "Ticket Command Filter Park", Ticket.TicketType.STANDARD);

        assertTrue(table.contains("STANDARD"));
        assertFalse(table.contains("FAST_PASS"));
    }
}
