package examen.demo.router;

import examen.demo.handler.PokemonHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.*;

@Configuration
public class PokemonRouter {
    @Bean
    public RouterFunction<ServerResponse> route(PokemonHandler handler) {
        return RouterFunctions
                .route(RequestPredicates.GET("/pokemon/{nombre}"), handler::getPokemon);
    }
}
