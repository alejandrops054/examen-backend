# Prueba Técnica

Aplicación de ejemplo para consultar información de Pokémon utilizando **Spring Boot** y *WebFlux*.

## Ejecución

Puedes ejecutar la aplicación localmente usando Maven:

```bash
mvn spring-boot:run
```

Para un entorno completamente aislado puedes utilizar **Docker Compose**, que compila el proyecto dentro de la imagen y arranca tanto la aplicación como la base de datos PostgreSQL:

```bash
docker-compose up --build
```

El contenedor `db` se inicia con el usuario `root` y la contraseña `pokemon`, permitiendo que la aplicación se conecte automáticamente. Puedes modificar estos valores editando el archivo `docker-compose.yml`. Por defecto, la aplicación establece la propiedad `SPRING_JPA_HIBERNATE_DDL_AUTO=update` para crear o actualizar la estructura de la base de datos, y usa la propiedad `SPRING_JPA_SHOW_SQL` (por defecto `false`) para mostrar las consultas SQL en la consola si se activa.

Si ejecutas la aplicación directamente con Maven, intentará conectarse a `localhost:5432` utilizando las mismas credenciales mencionadas anteriormente. Puedes cambiar estos valores usando variables de entorno:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
spring.jpa.hibernate.ddl-auto=${SPRING_JPA_HIBERNATE_DDL_AUTO}
spring.jpa.show-sql=${SPRING_JPA_SHOW_SQL}
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

La imagen Docker para la aplicación se construye en dos etapas:

- Primero, se compila el proyecto usando Maven.
- Luego, se copia el archivo `.jar` resultante en una imagen ligera basada en Java.

Una vez que el contenedor se inicia, el servicio estará disponible en:

```
http://localhost:8080
```

## Documentación de la API

La API expone un único endpoint para obtener información detallada de un Pokémon:

```
GET /pokemon/{nombre}
```

La respuesta es un objeto `PokemonResponse` que contiene:

- Nombre
- Especie
- Tipos
- Habilidades
- Ataques
- Estadísticas
- Imagen (codificada en Base64)

Al iniciar la aplicación, se activa la interfaz Swagger UI en la siguiente ruta para explorar la documentación interactiva:

```
http://localhost:8080/swagger-ui.html
```

## Registro de consultas

Cada búsqueda realizada en la API se registra automáticamente en la tabla `pokemons_buscados` de la base de datos PostgreSQL. Esta tabla almacena:

- Nombre del Pokémon consultado
- Fecha y hora de la petición

La creación automática de esta tabla se realiza al iniciar la aplicación, gracias a la configuración de Hibernate.

El código encargado del registro de consultas está implementado en el método `registrarBusqueda` de la clase `PokemonService`.

## Tiempo de desarrollo

El desarrollo tomó aproximadamente 4 horas y media, dedicando especial atención a:

- Configuración inicial de la conexión a la base de datos PostgreSQL mediante propiedades de entorno.
- Configuración avanzada del entorno Docker, específicamente estableciendo:

```yaml
SPRING_JPA_SHOW_SQL: 'false'
```

para optimizar el desempeño del contenedor en producción.

