package examen.demo.controller;

import examen.demo.dto.PokemonResponse;
import examen.demo.exception.PokemonNotFoundException;
import examen.demo.service.PokemonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/pokemon")

public class PokemonController {

    @Autowired
    private PokemonService service;

    @GetMapping("/{nombre}")
    public Mono<ResponseEntity<PokemonResponse>> getPokemon(@PathVariable String nombre) {
        return service.obtenerPokemon(nombre)
                .map(ResponseEntity::ok)
                .onErrorResume(PokemonNotFoundException.class, e -> Mono.just(ResponseEntity.notFound().build()));
    }
}
