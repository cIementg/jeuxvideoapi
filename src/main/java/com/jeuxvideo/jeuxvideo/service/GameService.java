package com.jeuxvideo.jeuxvideo.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.jeuxvideo.jeuxvideo.model.Game;
import com.jeuxvideo.jeuxvideo.repository.GameRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository repository;

    public Game create(Game game) {
        game.setId(null);
        game.setDate_ajout(Instant.now());
        game.setDate_modification(Instant.now());
        if (game.getFavori() == null) {
            game.setFavori(false);
        }
        return repository.save(game);
    }

    public List<Game> list(Optional<String> genre, Optional<String> plateforme) {
        if (genre.isPresent() && StringUtils.hasText(genre.get()) &&
            plateforme.isPresent() && StringUtils.hasText(plateforme.get())) {
            String genreValue = genre.get();
            String plateformeValue = plateforme.get();
            return repository.findAll().stream()
                    .filter(g -> g.getGenre() != null && g.getGenre().contains(genreValue))
                    .filter(g -> g.getPlateforme() != null && g.getPlateforme().contains(plateformeValue))
                    .collect(Collectors.toList());
        }
        if (genre.isPresent() && StringUtils.hasText(genre.get())) {
            return repository.findByGenreIn(List.of(genre.get()));
        }
        if (plateforme.isPresent() && StringUtils.hasText(plateforme.get())) {
            return repository.findByPlateformeIn(List.of(plateforme.get()));
        }
        return repository.findAll();
    }

    public Optional<Game> get(String id) {
        return repository.findById(id);
    }

    public Optional<Game> update(String id, Game payload) {
        return repository.findById(id).map(existing -> {
            existing.setTitre(payload.getTitre());
            existing.setGenre(payload.getGenre());
            existing.setPlateforme(payload.getPlateforme());
            existing.setEditeur(payload.getEditeur());
            existing.setDeveloppeur(payload.getDeveloppeur());
            existing.setAnnee_sortie(payload.getAnnee_sortie());
            existing.setMetacritic_score(payload.getMetacritic_score());
            existing.setTemps_jeu_heures(payload.getTemps_jeu_heures());
            existing.setTermine(payload.getTermine());
            existing.setFavori(payload.getFavori() != null ? payload.getFavori() : existing.getFavori());
            existing.setDate_modification(Instant.now());
            return repository.save(existing);
        });
    }

    public boolean delete(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Game> favorite(String id, Boolean state) {
        return repository.findById(id).map(game -> {
            if (state != null) {
                game.setFavori(state);
            } else {
                game.setFavori(Boolean.TRUE.equals(game.getFavori()) ? false : true);
            }
            game.setDate_modification(Instant.now());
            return repository.save(game);
        });
    }

    public List<Game> favorites() {
        return repository.findByFavoriTrue();
    }
}

