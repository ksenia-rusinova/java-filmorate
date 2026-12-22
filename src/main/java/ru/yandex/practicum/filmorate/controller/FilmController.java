package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;

import java.time.LocalDate;
import java.util.Collection;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {
    private static final LocalDate FIRST_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private final FilmStorage filmStorage;

    @Autowired
    public FilmController(FilmStorage filmStorage) {
        this.filmStorage = filmStorage;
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
}
