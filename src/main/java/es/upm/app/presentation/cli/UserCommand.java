package es.upm.app.presentation.cli;

import es.upm.app.data.model.User;
import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.UserService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

@Component
public class UserCommand {
    private final UserService userService;
    private final ValidationHandler validationHandler;

    public UserCommand(UserService userService, ValidationHandler validationHandler) {
        this.userService = userService;
        this.validationHandler = validationHandler;
    }

    //shell:>help
    //shell:>help create-user
    //shell:>create-user -n Nombre -e uno@gmail.com --age 62 --active true
    //shell:>create-user  --name juan -p 666 -m 123456799  --address adddir
    @Command(name = "create-user", description = "Se crea un usuario")
    public User createUser(@Option(required = true, shortName = 'n') String name,
                           @Option(shortName = 'e') String email,
                           @Option Integer age,
                           @Option(defaultValue = "true") Boolean active) {
        User user = User.builder().name(name).email(email).age(age).active(active).build();
        this.validationHandler.validate(user);
        return this.userService.create(user);
    }

    @Command(name = "list-users", description = "Lista todos los usuarios")
    public String listUsers() {
        return new ReflectiveTableBuilder<>(this.userService.findAll().toList())
                .render();
    }

}