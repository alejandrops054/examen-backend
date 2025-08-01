package examen.demo.handler;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import examen.demo.service.PokemonService;

@Component
public class PokemonHandler {
    @Autowired
    private PokemonService pokemonService;

    public Mono<ServerResponse> getPokemon(ServerRequest request) {
        String nombre = request.pathVariable("nombre");
        return pokemonService.obtenerPokemon(nombre)
                .flatMap(pokemonData -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(pokemonData))
                .onErrorResume(error -> ServerResponse.badRequest().bodyValue(error.getMessage()));
    }
}
