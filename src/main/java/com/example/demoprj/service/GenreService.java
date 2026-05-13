package com.example.demoprj.service;

import com.example.demoprj.entity.Genre;
import com.example.demoprj.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GenreService {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    public Genre getGenreById(Long id) {
        return genreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Genre not found"));
    }

    @Transactional
    public Genre createGenre(Genre genre) {
        if (genre.getName() == null || genre.getName().trim().isEmpty()) {
            throw new RuntimeException("Tên thể loại không được để trống");
        }

        return genreRepository.save(genre);
    }

    @Transactional
    public Genre updateGenre(Long id, Genre genreData) {
        Genre genre = getGenreById(id);

        if (genreData.getName() != null && !genreData.getName().trim().isEmpty()) {
            genre.setName(genreData.getName());
        }

        return genreRepository.save(genre);
    }

    @Transactional
    public void deleteGenre(Long id) {
        if (!genreRepository.existsById(id)) {
            throw new RuntimeException("Genre not found");
        }
        genreRepository.deleteById(id);
    }
}

