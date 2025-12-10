package com.jeuxvideo.jeuxvideo.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.jeuxvideo.jeuxvideo.model.Game;

@Repository
public interface GameRepository extends MongoRepository<Game, String> {
    List<Game> findByGenreIn(List<String> genre);
    List<Game> findByPlateformeIn(List<String> plateforme);
    List<Game> findByFavoriTrue();
}

