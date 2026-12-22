package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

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

    public void addAsFriend(Long userId, Long friendId) {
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
        User user = userStorage.getUser(userId);
        return user.getFriends() != null ? user.getFriends() : Collections.emptySet();
    }

    public Set<Long> getCommonFriends(Long userId, Long otherId) {
        User user = userStorage.getUser(userId);
        User otherUser = userStorage.getUser(otherId);

        Set<Long> commonFriends = new HashSet<>(user.getFriends());
        commonFriends.retainAll(otherUser.getFriends());

        return commonFriends;
    }
}
