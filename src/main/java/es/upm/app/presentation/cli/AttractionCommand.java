package es.upm.app.presentation.cli;

import es.upm.app.data.model.Attraction;
import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.AttractionService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

@Component
public class AttractionCommand {
    private final AttractionService attractionService;
    private final ValidationHandler validationHandler;

    public AttractionCommand(AttractionService attractionService, ValidationHandler validationHandler) {
        this.attractionService = attractionService;
        this.validationHandler = validationHandler;
    }

    //shell:>create-attraction --name "Montaña rusa" --minHeightCm 120 --capacity 24
    @Command(name = "create-attraction", description = "Se crea una atracción")
    public Attraction createAttraction(@Option(required = true) String name,
                                       @Option Integer minHeightCm,
                                       @Option(required = true) Integer capacity) {
        Attraction attraction = Attraction.builder()
                .name(name)
                .minHeightCm(minHeightCm)
                .capacity(capacity)
                .build();
        this.validationHandler.validate(attraction);
        return this.attractionService.create(attraction);
    }

    @Command(name = "list-attractions", description = "Lista todas las atracciones")
    public String listAttractions() {
        return new ReflectiveTableBuilder<>(this.attractionService.findAll().toList())
                .render();
    }
}
