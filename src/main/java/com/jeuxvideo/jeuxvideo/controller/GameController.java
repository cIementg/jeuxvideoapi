package com.jeuxvideo.jeuxvideo.controller;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeuxvideo.jeuxvideo.dto.GameStats;
import com.jeuxvideo.jeuxvideo.model.Game;
import com.jeuxvideo.jeuxvideo.service.GameService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
@Validated
@RequiredArgsConstructor
public class GameController {

    private final GameService service;
    private final ObjectMapper objectMapper;

    @PostMapping("/games")
    public ResponseEntity<Game> create(@Valid @RequestBody Game game) {
        Game created = service.create(game);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/games")
    public ResponseEntity<List<Game>> list(
            @RequestParam(name = "genre", required = false) String genre,
            @RequestParam(name = "plateforme", required = false) String plateforme) {
        return ResponseEntity.ok(service.list(Optional.ofNullable(genre), Optional.ofNullable(plateforme)));
    }

    @GetMapping("/games/{id}")
    public ResponseEntity<Game> get(@PathVariable String id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/games/{id}")
    public ResponseEntity<Game> update(@PathVariable String id, @Valid @RequestBody Game game) {
        return service.update(id, game)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/games/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        boolean deleted = service.delete(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/games/{id}/favorite")
    public ResponseEntity<Game> favorite(@PathVariable String id,
                                         @RequestParam(name = "state", required = false) Boolean state) {
        return service.favorite(id, state)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/games/favorites")
    public ResponseEntity<List<Game>> favorites() {
        return ResponseEntity.ok(service.favorites());
    }

    @GetMapping("/stats")
    public ResponseEntity<GameStats> stats() {
        List<Game> games = service.list(Optional.empty(), Optional.empty());
        double totalTemps = games.stream()
                .map(Game::getTemps_jeu_heures)
                .filter(v -> v != null)
                .mapToDouble(Integer::doubleValue)
                .sum();
        double moyenneScore = games.stream()
                .map(Game::getMetacritic_score)
                .filter(v -> v != null)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0d);

        long totalTermines = games.stream().filter(g -> Boolean.TRUE.equals(g.getTermine())).count();
        long totalFavoris = games.stream().filter(g -> Boolean.TRUE.equals(g.getFavori())).count();

        GameStats stats = GameStats.builder()
                .totalJeux(games.size())
                .totalTermines(totalTermines)
                .totalFavoris(totalFavoris)
                .tempsJeuTotalHeures(totalTemps)
                .noteMoyenne(moyenneScore)
                .build();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/games/export")
    public ResponseEntity<byte[]> export() throws JsonProcessingException {
        List<Game> games = service.list(Optional.empty(), Optional.empty());
        byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(games)
                .getBytes(StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDispositionFormData("attachment", "games.json");
        return new ResponseEntity<>(json, headers, HttpStatus.OK);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> res = new HashMap<>();
        res.put("status", "ok");
        return res;
    }
}


