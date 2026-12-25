package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.model.FriendResponse;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Collection<User> getUsers() {
        return userService.getUsers();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable("id") long userId) {
        return userService.getUserById(userId);
    }

    @PostMapping
    public User postUser(@RequestBody User user) {
        return userService.postUser(user);
    }

    @PutMapping
    public User putUser(@RequestBody User user) {
        return userService.putUser(user);
    }

    @PutMapping("/{id}/friends/{friendId}")
    public void addAsFriend(@PathVariable("id") long userId,
                            @PathVariable("friendId") long friendId) {
        userService.addAsFriend(userId, friendId);
    }

    @DeleteMapping("/{id}/friends/{friendId}")
    public void removeFromFriends(@PathVariable("id") long userId,
                                  @PathVariable("friendId") long friendId) {
        userService.removeFromFriends(userId, friendId);
    }

    @GetMapping("/{id}/friends")
    public List<FriendResponse> getFriendsForUser(@PathVariable("id") long userId) {

        Set<Long> friendIds = userService.getFriendsForUser(userId);
        return friendIds.stream()
                .map(FriendResponse::new)
                .collect(Collectors.toList());
    }

    //список друзей, общих с другим пользователем
    @GetMapping("/{id}/friends/common/{otherId}")
    public List<FriendResponse> getCommonFriends(@PathVariable("id") long userId,
                                                 @PathVariable("otherId") long otherId) {
        Set<Long> commonFriends = userService.getCommonFriends(userId, otherId);
        return commonFriends.stream()
                .map(FriendResponse::new)
                .collect(Collectors.toList());
    }
}
