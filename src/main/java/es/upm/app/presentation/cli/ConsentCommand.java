package es.upm.app.presentation.cli;

import es.upm.app.data.model.Consent;
import es.upm.app.data.model.ConsentPurpose;
import es.upm.app.data.model.User;
import es.upm.app.services.ConsentService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ConsentCommand {
    private final ConsentService consentService;
    private final ValidationHandler validationHandler;

    public ConsentCommand(ConsentService consentService, ValidationHandler validationHandler) {
        this.consentService = consentService;
        this.validationHandler = validationHandler;
    }

    //shell:>help
    //shell:>help create-consent
    //shell:>create-consent -u 1 -s web --purpose BASIC --revokedAt 2028-03-03T10:00:00
    @Command(name = "create-consent", description = "Se crea un consentimiento para un usuario")
    public Consent createConsent(@Option(required = true, shortName = 'u') Long userId,
                                 @Option(required = true, shortName = 's') String source,
                                 @Option(required = true) ConsentPurpose purpose,
                                 @Option(required = false) LocalDateTime revokedAt) {

        Consent consent = Consent.builder()
                .user(User.builder().id(userId).build())
                .source(source)
                .purpose(purpose)
                .revokedAt(revokedAt)
                .build();
        this.validationHandler.validate(consent);
        return this.consentService.create(consent);
    }
}
