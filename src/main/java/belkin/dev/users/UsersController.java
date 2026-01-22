package belkin.dev.users;


import belkin.dev.security.jwt.AuthenticationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UsersController {

    private static final Logger log = LoggerFactory.getLogger(UsersController.class);

    private final UserService userService;

    private final AuthenticationService authenticationService;

    public UsersController(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }


    @PostMapping
    public ResponseEntity<UserDto> registerUser(
            @RequestBody @Valid SingUpRequest singUpRequest
    ) {
        log.info("get request for sing-up: login={}", singUpRequest.login());
        var user = userService.registerUser(singUpRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserDto(user.id(), user.login()));
    }

    @PostMapping("/auth")
    public ResponseEntity<JwtTokenResponse> authenticate(
            @RequestBody @Valid SingInRequest singInRequest
    ) {
        log.info("get request for sing-ip: login={}", singInRequest.login());
        var token = authenticationService.authenticateUser(singInRequest);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new JwtTokenResponse(token)
                );
    }

}
