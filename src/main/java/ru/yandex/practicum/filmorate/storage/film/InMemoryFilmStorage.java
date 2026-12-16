package ru.yandex.practicum.filmorate.storage.film;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Long, Film> films = new HashMap<>();
    private long nextId = 1;

    @Override
    public Film addFilm(Film film) {
        film.setId(nextId++);
        films.put(film.getId(), film);
        log.info("film добавлен в HashMap films, id = {}", film.getId());
        return film;
    }

    @Override
    public void findFilm(Film film) {
        if (film.getId() == null || !films.containsKey(film.getId())) {
            log.error("film НЕ найден в HashMap films по id = {}", film.getId());
            throw new ValidationException(HttpStatus.NOT_FOUND, "id = null или НЕ найден в HashMap films");
        }
    }

    @Override
    public Film updateFilm(Film film) {
        films.put(film.getId(), film);
        log.info("film обновлен в HashMap films по id = {}", film.getId());
        return film;
    }

    @Override
    public Collection<Film> getAllFilms() {
        return films.values();
    }

    @Override
    public Film getFilm(Long id) {
        return films.get(id);
    }
}
