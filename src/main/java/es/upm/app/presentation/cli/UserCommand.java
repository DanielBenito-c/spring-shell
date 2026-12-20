package es.upm.app.presentation.cli;

import es.upm.app.data.model.User;
import es.upm.app.presentation.view.ReflectiveTableBuilder;
import es.upm.app.services.UserService;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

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
    //shell:>create-user -n Nombre -e uno@gmail.com --dateOfBirth 2000-01-01 --gender MALE --active true
    @Command(name = "create-user", description = "Se crea un usuario")
    public User createUser(@Option(required = true, shortName = 'n') String name,
                           @Option(required = true, shortName = 'e') String email,
                           @Option(required = true) String dateOfBirth,
                           @Option(required = true) User.Gender gender,
                           @Option(defaultValue = "true") Boolean active) {
        User user = User.builder().name(name).email(email).dateOfBirth(LocalDate.parse(dateOfBirth)).gender(gender).active(active).build();
        this.validationHandler.validate(user);
        return this.userService.create(user);
    }

    @Command(name = "list-users", description = "Lista todos los usuarios")
    public String listUsers() {
        return new ReflectiveTableBuilder<>(this.userService.findAll().toList())
                .render();
    }

    //shell:>read-user -i id
    @Command(name = "read-user", description = "Devuelve un usuario por su id")
    public User readUser(@Option(required = true, shortName = 'i') Long id) {
        return this.userService.readUser(id);
    }

    //shell:>find-user-by-email -e correo
    @Command(name = "find-user-by-email", description = "Devuelve un usuario por su correo electrónico")
    public User findUserByEmail(@Option(required = true, shortName = 'e') String email) {
        return this.userService.findUserByEmail(email);
    }

    //shell:>find-users-by-name -n Nombre
    @Command(name = "find-users-by-name", description = "Lista los usuarios con ese nombre")
    public String findUsersByName(@Option(required = true, shortName = 'n') String name) {
        return new ReflectiveTableBuilder<>(this.userService.findUsersByName(name).toList())
                .render();
    }

    //shell:>find-users-email-by-name -n Nombre
    @Command(name = "find-users-email-by-name", description = "Lista los correos de usuarios con ese nombre")
    public List<String> findUsersEmailByName(@Option(required = true, shortName = 'n') String name) {
        return this.userService.findUsersEmailByName(name);
    }

    //shell:>delete-user -i id
    @Command(name = "delete-user", description = "Borra un usuario por su id")
    public void deleteUser(@Option(required = true, shortName = 'i') Long id) {
        this.userService.deleteUser(id);
    }
}
