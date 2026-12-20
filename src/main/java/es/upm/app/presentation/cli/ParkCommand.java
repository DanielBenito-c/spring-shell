package es.upm.app.presentation.cli;

import es.upm.app.data.model.Park;
import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.ParkService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class ParkCommand {
    private final ParkService parkService;
    private final ValidationHandler validationHandler;

    public ParkCommand(ParkService parkService, ValidationHandler validationHandler) {
        this.parkService = parkService;
        this.validationHandler = validationHandler;
    }

    //shell:>create-park -n Parque -a "Calle 1" --openingTime 09:00 --closingTime 21:00 --zoneName "Zona fantástica" --zoneTheme FANTASY
    @Command(name = "create-park", description = "Se crea un parque con su zona inicial")
    public Park createPark(@Option(required = true, shortName = 'n') String name,
                           @Option(required = true, shortName = 'a') String address,
                           @Option(required = true) String openingTime,
                           @Option(required = true) String closingTime,
                           @Option(required = true) String zoneName,
                           @Option(required = true) String zoneTheme) {
        Park park = new Park(
                name,
                address,
                LocalTime.parse(openingTime),
                LocalTime.parse(closingTime),
                zoneName,
                zoneTheme
        );
        this.validationHandler.validate(park);
        return this.parkService.create(park);
    }

    @Command(name = "list-parks", description = "Lista todos los parques")
    public String listParks() {
        return new ReflectiveTableBuilder<>(this.parkService.findAll().toList())
                .render();
    }
}
