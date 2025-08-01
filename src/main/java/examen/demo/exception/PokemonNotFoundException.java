package examen.demo.exception;

public class PokemonNotFoundException extends RuntimeException{
    public PokemonNotFoundException(String nombre) {
        super("Pokémon no encontrado: " + nombre);
    }
}
