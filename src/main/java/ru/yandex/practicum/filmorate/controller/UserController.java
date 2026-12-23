package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.FriendResponse;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
        validateIfSetFriendsEqualsNull(userId);
        validateIfSetFriendsEqualsNull(friendId);
        userService.removeFromFriends(userId, friendId);
    }

    @GetMapping("/{id}/friends")
    public List<FriendResponse> getFriendsForUser(@PathVariable("id") long userId) {
        validateIfUserNotFound(userId);

        Set<Long> friendIds = userService.getFriendsForUser(userId);
        return friendIds.stream()
                .map(FriendResponse::new)
                .collect(Collectors.toList());
    }

    //список друзей, общих с другим пользователем
    @GetMapping("/{id}/friends/common/{otherId}")
    public List<FriendResponse> getCommonFriends(@PathVariable("id") long userId,
                                                 @PathVariable("otherId") long otherId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(otherId);
        validateIfSetFriendsEqualsNull(userId);
        validateIfSetFriendsEqualsNull(otherId);

        Set<Long> commonFriends = userService.getCommonFriends(userId, otherId);
        return commonFriends.stream()
                .map(FriendResponse::new)
                .collect(Collectors.toList());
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

    private void validateIfSetFriendsEqualsNull(long id) {
        User user = userStorage.getUser(id);
        if (user.getFriends() == null) {
            log.warn("Set friends = null для user с id = {}, сгенерировано исключение IllegalStateException", id);
            throw new IllegalStateException("Set friends = null для user с id = " + id);
        }
    }
}
