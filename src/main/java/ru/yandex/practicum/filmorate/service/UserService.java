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
        validateIfUserNotFound(userId);
        return userStorage.getUser(userId);
    }

    public User postUser(User user) {
        validate(user);
        return userStorage.addUser(user);
    }

    public User putUser(User user) {
        userStorage.userExist(user);
        validate(user);
        return userStorage.updateUser(user);
    }

    public void addAsFriend(Long userId, Long friendId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(friendId);

        addFriend(userId, friendId);
        addFriend(friendId, userId);
    }

    private void addFriend(Long userId, Long friendId) {
        User user = userStorage.getUser(userId);

        Set<Long> friends = user.getFriends();
        if (friends == null) {
            friends = new HashSet<>();
            user.setFriends(friends);
        }

        friends.add(friendId);
        log.info("для user c id = {} добавлен друг с id = {}", userId, friendId);
    }

    public void removeFromFriends(Long userId, Long friendId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(friendId);
        validateIfSetFriendsEqualsNull(userId);
        validateIfSetFriendsEqualsNull(friendId);

        deleteFriend(userId, friendId);
        deleteFriend(friendId, userId);
    }

    private void deleteFriend(Long userId, Long friendId) {
        User user = userStorage.getUser(userId);

        Set<Long> friends = user.getFriends();
        friends.remove(friendId);
        log.info("для user c id = {} удален друг с id = {}", userId, friendId);
    }

    public Set<Long> getFriendsForUser(Long userId) {
        validateIfUserNotFound(userId);

        User user = userStorage.getUser(userId);
        return user.getFriends() != null ? user.getFriends() : Collections.emptySet();
    }

    public Set<Long> getCommonFriends(Long userId, Long otherId) {
        validateIfUserNotFound(userId);
        validateIfUserNotFound(otherId);
        validateIfSetFriendsEqualsNull(userId);
        validateIfSetFriendsEqualsNull(otherId);

        User user = userStorage.getUser(userId);
        User otherUser = userStorage.getUser(otherId);

        Set<Long> commonFriends = new HashSet<>(user.getFriends());
        commonFriends.retainAll(otherUser.getFriends());

        return commonFriends;
    }

    //валидация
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
