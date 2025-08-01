package examen.demo.dto;
import java.util.List;

public class PokemonResponse {

    public String nombre;
    public String especie;
    public List<String> tipos;
    public List<String> habilidades;
    public List<String> ataques;
    public List<Estadistica> estadisticas;
    public String imagenBase64;

    public static class Estadistica{
        public String nombre;
        public int valor;
    }
}
