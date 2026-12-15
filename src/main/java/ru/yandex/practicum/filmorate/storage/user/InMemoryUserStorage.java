package ru.yandex.practicum.filmorate.storage.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Long, User> users = new HashMap<>();
    private long nextId = 1;

    @Override
    public User addUser(User user) {
        user.setId(nextId++);
        users.put(user.getId(), user);
        log.info("user добавлен в HashMap users, id = {}", user.getId());
        return user;
    }

    @Override
    public void findUser(User user) {
        if (user.getId() == null || !users.containsKey(user.getId())) {
            log.error("user НЕ найден в HashMap users по id = {}", user.getId());
            throw new ValidationException(HttpStatus.NOT_FOUND, "id = null или НЕ найден в HashMap users");
        }
    }

    @Override
    public User updateUser(User user) {
        users.put(user.getId(), user);
        log.info("user обновлен в HashMap users по id = {}", user.getId());
        return user;
    }

    @Override
    public Collection<User> findAllUsers() {
        return users.values();
    }

    @Override
    public User getUser(Long id) {
        return users.get(id);
    }
}
