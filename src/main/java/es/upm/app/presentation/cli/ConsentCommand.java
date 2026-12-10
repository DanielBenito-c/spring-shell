package es.upm.app.presentation.cli;

import es.upm.app.data.model.Consent;
import es.upm.app.data.model.ConsentPurpose;
import es.upm.app.data.model.User;
import es.upm.app.services.ConsentService;
import es.upm.app.services.UserService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

@Component
public class ConsentCommand {
    private final ConsentService consentService;
    private final UserService userService;
    private final ValidationHandler validationHandler;

    public ConsentCommand(ConsentService consentService, UserService userService, ValidationHandler validationHandler) {
        this.consentService = consentService;
        this.userService = userService;
        this.validationHandler = validationHandler;
    }

    //shell:>help
    //shell:>help create-consent
    //shell:>create-consent -u 1 -s web --purpose BASIC
    @Command(name = "create-consent", description = "Se crea un consentimiento para un usuario")
    public Consent createConsent(@Option(required = true, shortName = 'u') Long userId,
                                 @Option(required = true, shortName = 's') String source,
                                 @Option(required = true) ConsentPurpose purpose) {
        User user = this.userService.readUser(userId);
        Consent consent = Consent.builder().user(user).source(source).purpose(purpose).build();
        this.validationHandler.validate(consent);
        return this.consentService.create(consent);
    }
}
