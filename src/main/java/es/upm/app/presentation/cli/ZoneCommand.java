package es.upm.app.presentation.cli;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.model.Zone;
import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.ZoneService;
import org.springframework.shell.core.command.annotation.Arguments;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class ZoneCommand {
    private final ZoneService zoneService;
    private final ValidationHandler validationHandler;

    public ZoneCommand(ZoneService zoneService, ValidationHandler validationHandler) {
        this.zoneService = zoneService;
        this.validationHandler = validationHandler;
    }

    //shell:>create-zone --parkId 1 2 3 -n "Fantasy Land" -t FANTASY
    @Command(name = "create-zone", description = "Se crea una zona")
    public Zone createZone(@Option(required = true) Long parkId,
                           @Arguments List<Long> attractionIds,
                           @Option(required = true, shortName = 'n') String name,
                           @Option(required = true, shortName = 't') String theme) {

        Zone zone = Zone.builder().name(name).theme(theme).build();
        this.validationHandler.validate(zone);
        return this.zoneService.create(parkId, zone, attractionIds);
    }

    @Command(name = "list-zones", description = "Lista todas las zonas")
    public String listZones() {
        return new ReflectiveTableBuilder<>(this.zoneService.findAll().toList())
                .render();
    }
}
