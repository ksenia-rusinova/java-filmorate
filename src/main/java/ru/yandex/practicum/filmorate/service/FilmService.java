package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FilmService {
    private static final LocalDate FIRST_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    @Autowired
    public FilmService(FilmStorage filmStorage, UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
    }

    public Collection<Film> getFilms() {
        return filmStorage.getAllFilms();
    }

    public Film getFilmById(long filmId) {
        return filmStorage.getFilm(filmId)
                .orElseThrow(() -> {
                    log.warn("film с id = {} НЕ найден, сгенерировано исключение NotFoundException", filmId);
                    return new NotFoundException("film с id = " + filmId + " НЕ найден в системе хранения films.");
                });
    }

    public Film postFilm(Film film) {
        validate(film);
        return filmStorage.addFilm(film);
    }

    public Film putFilm(Film film) {
        Long id = film.getId();
        filmStorage.getFilm(id)
                .orElseThrow(() -> {
                    log.warn("film НЕ найден в HashMap films по id = {}", film.getId());
                    return new NotFoundException("id = null или НЕ найден в HashMap films");
                });

        validate(film);
        return filmStorage.updateFilm(film);
    }

    public void giveLike(Long filmId, Long userId) {
        validateIfUserNotFound(userId);

        Film film = filmStorage.getFilm(filmId)
                .orElseThrow(() -> {
                    log.warn("film с id = {} НЕ найден, сгенерировано исключение NotFoundException", filmId);
                    return new NotFoundException("film с id = " + filmId + " НЕ найден в системе хранения films.");
                });

        Set<Long> userIds = film.getUserIds();
        if (userIds == null) {
            userIds = new HashSet<>();
            film.setUserIds(userIds);
        }

        userIds.add(userId);
        log.info("пользователь с id = {} поставил лайк фильму с id = {}", userId, filmId);
    }

    public void removeLike(Long filmId, Long userId) {
        validateIfUserNotFound(userId);

        Film film = filmStorage.getFilm(filmId)
                .orElseThrow(() -> {
                    log.warn("film с id = {} НЕ найден, сгенерировано исключение NotFoundException", filmId);
                    return new NotFoundException("film с id = " + filmId + " НЕ найден в системе хранения films.");
                });

        Set<Long> userIds = film.getUserIds();
        userIds.remove(userId);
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
        Set<Long> usersWhoLikedFilm = film.getUserIds();
        return usersWhoLikedFilm == null ? 0 : usersWhoLikedFilm.size();
    }

    //валидация
    private void validateIfUserNotFound(long id) {
        userStorage.getUser(id)
                .orElseThrow(() -> {
                    log.error("user НЕ найден в HashMap users по id = {}", id);
                    return new NotFoundException("id = null или НЕ найден в HashMap users");
                });
    }

    private void validate(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            log.warn("Название фильма = {}, сгенерировано исключение ValidationException", film.getName());
            throw new ValidationException("Название фильма НЕ может быть пустым");
        }

        if (film.getDescription() != null && film.getDescription().length() > 200) {
            log.warn("Описание = {}, сгенерировано исключение ValidationException", film.getDescription());
            throw new ValidationException("Максимальная длина описания 200 символов");
        }

        if (film.getReleaseDate() != null && film.getReleaseDate().isBefore(FIRST_RELEASE_DATE)) {
            log.warn("Дата релиза = {}, сгенерировано исключение ValidationException", film.getReleaseDate());
            throw new ValidationException("Дата релиза не может быть раньше 28 декабря 1895 года");
        }

        if (film.getDuration() != null && film.getDuration() <= 0) {
            log.warn("Продолжительность фильма = {}, сгенерировано исключение ValidationException", film.getDuration());
            throw new ValidationException("Продолжительность фильма должна != 0 и быть положительным числом");
        }
    }
    //валидация
}
