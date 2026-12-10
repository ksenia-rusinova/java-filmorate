package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.InMemoryFilmStorage;

import java.time.LocalDate;
import java.util.Collection;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {
    private static final LocalDate FIRST_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private final InMemoryFilmStorage inMemoryFilmStorage;

    @Autowired
    public FilmController(InMemoryFilmStorage inMemoryFilmStorage) {
        this.inMemoryFilmStorage = inMemoryFilmStorage;
    }

    @GetMapping
    public Collection<Film> getFilms() {
        return inMemoryFilmStorage.findAllFilms();
    }

    @PostMapping
    public Film postFilm(@RequestBody Film film) {
        validate(film);
        return inMemoryFilmStorage.addFilm(film);
    }

    @PutMapping
    public Film putFilm(@RequestBody Film film) {
        inMemoryFilmStorage.findFilm(film);
        validate(film);
        return inMemoryFilmStorage.updateFilm(film);
    }

    private void validate(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            log.warn("Название фильма = {}, сгенерировано исключение ValidationException", film.getName());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Название фильма НЕ может быть пустым");
        }

        if (film.getDescription() != null && film.getDescription().length() > 200) {
            log.warn("Описание = {}, сгенерировано исключение ValidationException", film.getDescription());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Максимальная длина описания 200 символов");
        }

        if (film.getReleaseDate() != null && film.getReleaseDate().isBefore(FIRST_RELEASE_DATE)) {
            log.warn("Дата релиза = {}, сгенерировано исключение ValidationException", film.getReleaseDate());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Дата релиза не может быть раньше 28 декабря 1895 года");
        }

        if (film.getDuration() != null && film.getDuration() <= 0) {
            log.warn("Продолжительность фильма = {}, сгенерировано исключение ValidationException", film.getDuration());
            throw new ValidationException(HttpStatus.BAD_REQUEST, "Продолжительность фильма должна != 0 и быть положительным числом");
        }
    }
}
