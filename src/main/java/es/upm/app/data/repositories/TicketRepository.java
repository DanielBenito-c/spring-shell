package es.upm.app.data.repositories;

import es.upm.app.data.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserNameAndParkNameAndType(String userName, String parkName, Ticket.TicketType type);
}
