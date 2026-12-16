package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FilmService {
    private final FilmStorage filmStorage;

    @Autowired
    public FilmService(FilmStorage filmStorage) {
        this.filmStorage = filmStorage;
    }

    public void giveALike(Long filmId, Long userId) {
        Film film = filmStorage.getFilm(filmId);

        Set<Long> usersWhoLikedFilm = film.getUsersWhoLikedFilm();
        if (usersWhoLikedFilm == null) {
            usersWhoLikedFilm = new HashSet<>();
            film.setUsersWhoLikedFilm(usersWhoLikedFilm);
        }

        usersWhoLikedFilm.add(userId);
        log.info("пользователь с id = {} поставил лайк фильму с id = {}", userId, filmId);
    }

    public void removeLike(Long filmId, Long userId) {
        Film film = filmStorage.getFilm(filmId);

        Set<Long> usersWhoLikedFilm = film.getUsersWhoLikedFilm();
        usersWhoLikedFilm.remove(userId);
        log.info("пользователь с id = {} удалил лайк поставленный фильму с id = {}", userId, filmId);
    }

    public List<Film> getPopularFilms(Integer count) {
        int limit = count == null ? 10 : count;

        return filmStorage.getAllFilms().stream()
                .sorted(Comparator.comparingInt(this::getLikeCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private int getLikeCount(Film film) {
        Set<Long> usersWhoLikedFilm = film.getUsersWhoLikedFilm();
        return usersWhoLikedFilm == null ? 0 : usersWhoLikedFilm.size();
    }
}
