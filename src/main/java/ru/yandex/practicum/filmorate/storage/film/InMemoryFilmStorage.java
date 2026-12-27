package ru.yandex.practicum.filmorate.storage.film;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.*;
import java.util.stream.Collectors;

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
    public Optional<Film> getFilm(Long id) {
        return Optional.ofNullable(films.get(id));
    }

    @Override
    public List<Film> getPopularFilms(Integer count) {
        return getAllFilms().stream()
                .sorted(Comparator.comparingInt(this::getLikeCount).reversed())
                .limit(count)
                .collect(Collectors.toList());
    }

    private int getLikeCount(Film film) {
        Set<Long> userIds = film.getUserIds();
        return userIds.size();
    }
}
