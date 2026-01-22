package belkin.dev.users;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//класс для регистрации пользователя
public record SingUpRequest(

        @NotBlank
        @Size(min = 5)
        String login,

        @NotBlank
        @Size(min = 5)
        String password
) {


}
