package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserStorage userStorage;
    private final UserService userService;

    @Autowired
    public UserController(UserStorage userStorage, UserService userService) {
        this.userStorage = userStorage;
        this.userService = userService;
    }

    @GetMapping
    public Collection<User> getUsers() {
        return userStorage.findAllUsers();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable("id") long userId) {
        validateIfUserNotFound(userId);
        return userStorage.getUser(userId);
    }

    @PostMapping
    public User postUser(@RequestBody User user) {
        validate(user);
        return userStorage.addUser(user);
    }

    @PutMapping
    public User putUser(@RequestBody User user) {
        userStorage.findUser(user);
        validate(user);
        return userStorage.updateUser(user);
    }

    @PutMapping("/{id}/friends/{friendId}")
    public void addAsFriend(@PathVariable("id") long userId,
                            @PathVariable("friendId") long friendId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(friendId);
        userService.addAsFriend(userId, friendId);
    }

    @DeleteMapping("/{id}/friends/{friendId}")
    public void removeFromFriends(@PathVariable("id") long userId,
                                  @PathVariable("friendId") long friendId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(friendId);
        userService.removeFromFriends(userId, friendId);
    }

    @GetMapping("/{id}/friends")
    public Set<Long> getFriendsForUser(@PathVariable("id") long userId) {
        validateIfUserNotFound(userId);
        return userService.getFriendsForUser(userId);
    }

    //список друзей, общих с другим пользователем
    @GetMapping("/{id}/friends/common/{otherId}")
    public Set<Long> getCommonFriends(@PathVariable("id") long userId,
                                      @PathVariable("otherId") long otherId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(otherId);
        return userService.getCommonFriends(userId, otherId);
    }

    private void validate(User user) {
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            log.warn("Электронная почта = {}, сгенерировано исключение ValidationException", user.getEmail());
            throw new ValidationException("Электронная почта НЕ может быть пустой и должна содержать символ @");
        }

        if (user.getLogin() == null || user.getLogin().isBlank()) {
            log.warn("Логин = {}, сгенерировано исключение ValidationException", user.getLogin());
            throw new ValidationException("Логин НЕ может быть пустым и содержать пробелы");
        }

        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
            log.info("если name = null или состоит из пробелов, в поле name записали значение из поля login = {}", user.getLogin());
        }

        if (user.getBirthday() != null && user.getBirthday().isAfter(LocalDate.now())) {
            log.warn("Дата рождения = {}, сгенерировано исключение ValidationException", user.getBirthday());
            throw new ValidationException("Дата рождения не может быть в будущем");
        }
    }

    private void validateIfUserNotFound(long id) {
        if (userStorage.getUser(id) == null) {
            log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", id);
            throw new NotFoundException("user с id = " + id + " НЕ найден в системе хранения users.");
        }
    }
}
