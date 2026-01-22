package belkin.dev.users;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(SingUpRequest singUpRequest) {
        if (userRepository.existsByLogin(singUpRequest.login())) {
            throw new IllegalArgumentException("username already taken");
        }
        var hashedPass = passwordEncoder.encode(singUpRequest.password());
        var userToSave = new UserEntity(
                null,
                singUpRequest.login(),
                hashedPass,
                UserRole.USER.name()
        );
        var saved = userRepository.save(userToSave);
        return mapToDomain(saved);
    }

    public User findByLogin(String login) {
        var user = userRepository.findByLogin(login)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return mapToDomain(user);
    }

    private static User mapToDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getLogin(),
                UserRole.valueOf(entity.getRole())
        );
    }
}
