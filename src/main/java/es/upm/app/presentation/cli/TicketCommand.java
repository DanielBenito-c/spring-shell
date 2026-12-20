package es.upm.app.presentation.cli;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.TicketService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class TicketCommand {
    private final TicketService ticketService;
    private final ValidationHandler validationHandler;

    public TicketCommand(TicketService ticketService, ValidationHandler validationHandler) {
        this.ticketService = ticketService;
        this.validationHandler = validationHandler;
    }

    //shell:>create-ticket -u 1 -p 1 --type STANDARD --price 25.00 --validDate 2026-07-15
    @Command(name = "create-ticket", description = "Se crea un ticket que pertenece a un usuario y da accesso a un parque")
    public Ticket createTicket(@Option(required = true, shortName = 'u') Long userId,
                               @Option(required = true, shortName = 'p') Long parkId,
                               @Option(required = true) Ticket.TicketType type,
                               @Option(required = true) BigDecimal price,
                               @Option(required = true) String validDate) {

        Park park = Park.builder().build();
        park.setId(parkId);
        Ticket ticket = Ticket.builder()
                .user(User.builder().id(userId).build())
                .park(park)
                .type(type)
                .price(price)
                .validDate(LocalDate.parse(validDate))
                .build();
        this.validationHandler.validate(ticket);
        return this.ticketService.create(ticket);
    }

    @Command(name = "list-tickets", description = "Lista todos los tickets")
    public String listTickets() {
        return new ReflectiveTableBuilder<>(this.ticketService.findAll().toList())
                .render();
    }
}
