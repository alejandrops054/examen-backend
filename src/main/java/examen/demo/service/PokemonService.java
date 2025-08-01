package examen.demo.service;

import examen.demo.dto.PokemonResponse;
import examen.demo.dto.PokemonResponse.Estadistica;
import examen.demo.entity.SearchLog;
import examen.demo.exception.PokemonNotFoundException;
import examen.demo.repository.SearchLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PokemonService {

    private final WebClient webClient;
    private final SearchLogRepository searchLogRepository;

    public PokemonService(WebClient webClient, SearchLogRepository searchLogRepository) {
        this.webClient = webClient;
        this.searchLogRepository = searchLogRepository;
    }

    public Mono<PokemonResponse> obtenerPokemon(String nombre) {
        guardarBusqueda(nombre);
        return webClient.get()
                .uri("/pokemon/{nombre}", nombre.toLowerCase())
                .retrieve()
                .bodyToMono(Map.class)
                .map(this::convertirRespuesta)
                .onErrorMap(excepcion -> new PokemonNotFoundException(nombre));
    }

    private PokemonResponse convertirRespuesta(Map<String, Object> respuestaApi) {
        PokemonResponse respuesta = new PokemonResponse();

        respuesta.nombre = (String) respuestaApi.get("name");

        Map<String, Object> especie = obtenerObjeto(respuestaApi, "species");
        respuesta.especie = obtenerTexto(especie, "name");

        respuesta.tipos = obtenerLista(respuestaApi, "types").stream()
                .map(tipo -> obtenerTexto((Map<?, ?>) tipo.get("type"), "name"))
                .collect(Collectors.toList());

        respuesta.habilidades = obtenerLista(respuestaApi, "abilities").stream()
                .map(habilidad -> obtenerTexto((Map<?, ?>) habilidad.get("ability"), "name"))
                .collect(Collectors.toList());

        respuesta.ataques = obtenerLista(respuestaApi, "moves").stream()
                .map(ataque -> obtenerTexto((Map<?, ?>) ataque.get("move"), "name"))
                .collect(Collectors.toList());

        respuesta.estadisticas = obtenerLista(respuestaApi, "stats").stream()
                .map(stat -> {
                    Estadistica estadistica = new Estadistica();
                    estadistica.nombre = obtenerTexto((Map<?, ?>) stat.get("stat"), "name");
                    estadistica.valor = obtenerEntero(stat.get("base_stat"));
                    return estadistica;
                })
                .collect(Collectors.toList());

        Map<String, Object> sprites = obtenerObjeto(respuestaApi, "sprites");
        String urlImagen = obtenerTexto(sprites, "front_default");
        respuesta.imagenBase64 = urlImagen != null ? convertirImagenABase64(urlImagen) : null;

        return respuesta;
    }

    private String convertirImagenABase64(String url) {
        try (InputStream inputStream = new URL(url).openStream()) {
            byte[] imagen = inputStream.readAllBytes();
            return Base64.getEncoder().encodeToString(imagen);
        } catch (Exception e) {
            return null;
        }
    }

    private void guardarBusqueda(String nombrePokemon) {
        SearchLog busqueda = new SearchLog();
        busqueda.setNombre(nombrePokemon.toLowerCase());
        busqueda.setFechaBusqueda(LocalDateTime.now());
        searchLogRepository.save(busqueda);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> obtenerObjeto(Map<String, Object> origen, String clave) {
        return (Map<String, Object>) origen.getOrDefault(clave, null);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> obtenerLista(Map<String, Object> origen, String clave) {
        return (List<Map<String, Object>>) origen.getOrDefault(clave, List.of());
    }

    private String obtenerTexto(Map<?, ?> origen, String clave) {
        return origen != null ? (String) origen.getOrDefault(clave, null) : null;
    }

    private int obtenerEntero(Object valor) {
        if (valor instanceof Integer) {
            return (Integer) valor;
        } else if (valor instanceof Number) {
            return ((Number) valor).intValue();
        } else {
            return 0;
        }
    }
}
