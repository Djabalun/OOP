package myproject.repository;

import myproject.model.user.User;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    Optional<User> findById(long telegramId);
}
