package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.InMemoryUserStorage;

import java.time.LocalDate;
import java.util.Collection;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private final InMemoryUserStorage inMemoryUserStorage;

    @Autowired
    public UserController(InMemoryUserStorage inMemoryUserStorage) {
        this.inMemoryUserStorage = inMemoryUserStorage;
    }

    @GetMapping
    public Collection<User> getUsers() {
        return inMemoryUserStorage.findAllUsers();
    }

    @PostMapping
    public User postUser(@RequestBody User user) {
        validate(user);
        return inMemoryUserStorage.addUser(user);
    }

    @PutMapping
    public User putUser(@RequestBody User user) {
        inMemoryUserStorage.findUser(user);
        validate(user);
        return inMemoryUserStorage.updateUser(user);
    }

    private void validate(User user) {
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            log.warn("Электронная почта = {}, сгенерировано исключение ValidationException", user.getEmail());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Электронная почта НЕ может быть пустой и должна содержать символ @");
        }

        if (user.getLogin() == null || user.getLogin().isBlank()) {
            log.warn("Логин = {}, сгенерировано исключение ValidationException", user.getLogin());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Логин НЕ может быть пустым и содержать пробелы");
        }

        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
            log.info("если name = null или состоит из пробелов, в поле name записали значение из поля login = {}", user.getLogin());
        }

        if (user.getBirthday() != null && user.getBirthday().isAfter(LocalDate.now())) {
            log.warn("Дата рождения = {}, сгенерировано исключение ValidationException", user.getBirthday());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Дата рождения не может быть в будущем");
        }
    }
}
