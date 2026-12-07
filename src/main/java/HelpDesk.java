
import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;

public class HelpDesk {

    record Ticket(String id, String title, String description, String priority, String status) {}

    static final Path DATA = Path.of("data", "tickets.tsv");
    static final Path WEB = Path.of("src/main/resources/web");
    static final Map<String, Ticket> tickets = new LinkedHashMap<>();
    static final Set<String> priorities = Set.of("Reducida", "Moderada", "Elevada");
    static final Set<String> statuses = Set.of("Abierta", "En curso", "Resuelta");

    public static void main(String[] args) throws IOException {
        System.out.println("Esta es la nueva función");
        int n1 = 5;
        System.out.println("La nueva función imprime 'n1' -> " + n1);
        load();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/api/tickets", HelpDesk::api);
        server.createContext("/", HelpDesk::web);
        server.start();
        System.out.println("IT HelpDesk: http://localhost:8080 (Ctrl+C para detener)");
    }

    static String encode(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    static String decode(String s) {
        return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8);
    }

    // Esta función recupera las incidencias guardadas anteriormente
    // y las carga en memoria al iniciar la aplicación.
    static void load() throws IOException {

        // Comprueba si existe el archivo de incidencias.
        // Si no existe, termina la función.
        if (!Files.exists(DATA)) return;

        // Lee todas las líneas del archivo y las recorre.
        for (String line : Files.readAllLines(DATA)) {

            // Divide cada línea en campos separados por tabulaciones.
            // El -1 permite conservar los campos vacíos.
            String[] a = line.split("\t", -1);

            // Comprueba que existen los cinco campos necesarios
            // para reconstruir una incidencia.
            if (a.length == 5) {

                // Crea una incidencia y la almacena en el mapa.
                // decode() recupera los textos codificados en Base64.
                tickets.put(a[0], new Ticket(
                    a[0],          // Identificador
                    decode(a[1]),  // Título
                    decode(a[2]),  // Descripción
                    a[3],          // Prioridad
                    a[4]           // Estado
                ));
            }
        }
    }

    static void save(Map<String, Ticket> next) throws IOException {
        Files.createDirectories(DATA.getParent());
        List<String> lines = new ArrayList<>();

        for (Ticket t : next.values()) {
            lines.add(String.join("\t", t.id(), encode(t.title()),
                    encode(t.description()), t.priority(), t.status()));
        }

        Path temp = DATA.resolveSibling("tickets.tmp");
        Files.write(temp, lines);
        Files.move(temp, DATA, StandardCopyOption.REPLACE_EXISTING);
        tickets.clear();
        tickets.putAll(next);
    }

    static String q(String s) {
        StringBuilder b = new StringBuilder("\"");

        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 32) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }

        return b.append('"').toString();