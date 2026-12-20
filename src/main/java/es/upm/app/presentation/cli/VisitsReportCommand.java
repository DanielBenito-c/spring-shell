package es.upm.app.presentation.cli;

import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.VisitsReportService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

@Component
public class VisitsReportCommand {
    private final VisitsReportService visitsReportService;

    public VisitsReportCommand(VisitsReportService visitsReportService) {
        this.visitsReportService = visitsReportService;
    }

    @Command(name = "find-visits-by-year", description = "Devuelve el número de visitas por email en el año indicado")
    public String findVisitsByYear(@Option(required = true) Integer year) {
        return new ReflectiveTableBuilder<>(this.visitsReportService.findVisitsByYear(year))
                .render();
    }
}
