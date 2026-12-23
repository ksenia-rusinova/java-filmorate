package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.FilmService;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {
    private static final LocalDate FIRST_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private final FilmStorage filmStorage;
    private final FilmService filmService;
    private final UserStorage userStorage;

    @Autowired
    public FilmController(FilmStorage filmStorage, FilmService filmService, UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.filmService = filmService;
        this.userStorage = userStorage;
    }

    @GetMapping
    public Collection<Film> getFilms() {
        return filmStorage.getAllFilms();
    }

    @GetMapping("/{id}")
    public Film getFilmById(@PathVariable("id") long filmId) {
        validateIfFilmNotFound(filmId);
        return filmStorage.getFilm(filmId);
    }

    @PostMapping
    public Film postFilm(@RequestBody Film film) {
        validate(film);
        return filmStorage.addFilm(film);
    }

    @PutMapping
    public Film putFilm(@RequestBody Film film) {
        filmStorage.findFilm(film);
        validate(film);
        return filmStorage.updateFilm(film);
    }

    @PutMapping("/{id}/like/{userId}")
    public void giveALike(@PathVariable("id") long filmId,
                          @PathVariable("userId") long userId) {
        validateIfFilmNotFound(filmId);
        validateIfUserNotFound(userId);
        filmService.giveALike(filmId, userId);
    }

    @DeleteMapping("/{id}/like/{userId}")
    public void removeLike(@PathVariable("id") long filmId,
                           @PathVariable("userId") long userId) {
        validateIfFilmNotFound(filmId);
        validateIfUserNotFound(userId);
        validateIfSetUsersWhoLikedFilmEqualsNull(filmId);
        filmService.removeLike(filmId, userId);
    }

    @GetMapping("/popular")
    public List<Film> getPopularFilms(@RequestParam(required = false) Integer count) {
        return filmService.getPopularFilms(count);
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

    private void validateIfFilmNotFound(long id) {
        if (filmStorage.getFilm(id) == null) {
            log.warn("film с id = {} НЕ найден, сгенерировано исключение NotFoundException", id);
            throw new NotFoundException("film с id = " + id + " НЕ найден в системе хранения films.");
        }
    }

    private void validateIfUserNotFound(long id) {
        if (userStorage.getUser(id) == null) {
            log.warn("user с id = {} НЕ найден, сгенерировано исключение NotFoundException", id);
            throw new NotFoundException("user с id = " + id + " НЕ найден в системе хранения users.");
        }
    }

    private void validateIfSetUsersWhoLikedFilmEqualsNull(long id) {
        Film film = filmStorage.getFilm(id);
        if (film.getUsersWhoLikedFilm() == null) {
            log.warn("Set usersWhoLikedFilm = null для фильма с id = {}, сгенерировано исключение IllegalStateException", id);
            throw new IllegalStateException("Set usersWhoLikedFilm = null для фильма с id = " + id);
        }
    }
}
