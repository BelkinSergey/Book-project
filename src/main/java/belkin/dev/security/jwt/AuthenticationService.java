package belkin.dev.security.jwt;


import belkin.dev.users.SingInRequest;
import belkin.dev.users.User;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;

    private final JwtTokenManager jwtTokenManager;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtTokenManager jwtTokenManager) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenManager = jwtTokenManager;
    }


    public String authenticateUser(SingInRequest singInRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        singInRequest.login(),
                        singInRequest.password()
                )
        );
        return jwtTokenManager.generateToken(singInRequest.login());
    }

    public User getCurrentAuthenticatedUserOrThrow() {

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("Authentication not present");
        }
        return (User) authentication.getPrincipal();
    }

}
