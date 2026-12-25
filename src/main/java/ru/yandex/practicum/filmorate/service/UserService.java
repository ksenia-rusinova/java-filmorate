package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class UserService {
    private final UserStorage userStorage;

    @Autowired
    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public Collection<User> getUsers() {
        return userStorage.findAllUsers();
    }

    public User getUserById(long userId) {
        return userStorage.getUser(userId)
                .orElseThrow(() -> {
                    log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", userId);
                    return new NotFoundException("user с id = " + userId + " НЕ найден в системе хранения users.");
                });
    }

    public User postUser(User user) {
        validate(user);
        return userStorage.addUser(user);
    }

    public User putUser(User user) {
        Long id = user.getId();
        userStorage.getUser(id)
                .orElseThrow(() -> {
                    log.error("user НЕ найден в HashMap users по id = {}", id);
                    return new NotFoundException("id = null или НЕ найден в HashMap users");
                });

        validate(user);
        return userStorage.updateUser(user);
    }

    public void addAsFriend(Long userId, Long friendId) {
        addFriend(userId, friendId);
        addFriend(friendId, userId);
    }

    private void addFriend(Long userId, Long friendId) {
        User user = userStorage.getUser(userId)
                .orElseThrow(() -> {
                    log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", userId);
                    return new NotFoundException("user с id = " + userId + " НЕ найден в системе хранения users.");
                });

        Set<Long> friends = user.getFriends();
        if (friends == null) {
            friends = new HashSet<>();
            user.setFriends(friends);
        }

        friends.add(friendId);
        log.info("для user c id = {} добавлен друг с id = {}", userId, friendId);
    }

    public void removeFromFriends(Long userId, Long friendId) {
        deleteFriend(userId, friendId);
        deleteFriend(friendId, userId);
    }

    private void deleteFriend(Long userId, Long friendId) {
        User user = userStorage.getUser(userId)
                .orElseThrow(() -> {
                    log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", userId);
                    return new NotFoundException("user с id = " + userId + " НЕ найден в системе хранения users.");
                });

        Set<Long> friends = user.getFriends();
        friends.remove(friendId);
        log.info("для user c id = {} удален друг с id = {}", userId, friendId);
    }

    public Set<Long> getFriendsForUser(Long userId) {
        User user = userStorage.getUser(userId)
                .orElseThrow(() -> {
                    log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", userId);
                    return new NotFoundException("user с id = " + userId + " НЕ найден в системе хранения users.");
                });
        return user.getFriends() != null ? user.getFriends() : Collections.emptySet();
    }

    public Set<Long> getCommonFriends(Long userId, Long otherId) {
        User user = userStorage.getUser(userId)
                .orElseThrow(() -> {
                    log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", userId);
                    return new NotFoundException("user с id = " + userId + " НЕ найден в системе хранения users.");
                });
        User otherUser = userStorage.getUser(otherId)
                .orElseThrow(() -> {
                    log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", otherId);
                    return new NotFoundException("user с id = " + otherId + " НЕ найден в системе хранения users.");
                });

        Set<Long> commonFriends = new HashSet<>(user.getFriends());
        commonFriends.retainAll(otherUser.getFriends());

        return commonFriends;
    }

    //валидация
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
    //валидация
}
