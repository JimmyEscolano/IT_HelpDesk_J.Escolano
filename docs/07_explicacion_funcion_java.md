
# Función save() - Guardado de incidencias

## Descripción

La función `save()` se encarga de almacenar las incidencias del
HelpDesk en un archivo de texto llamado `tickets.tsv`.

Su objetivo es garantizar la persistencia de los datos, evitando
que las incidencias se pierdan al cerrar la aplicación.

## Código de la función

```java
static void save(Map<String, Ticket> next) throws IOException {
    Files.createDirectories(DATA.getParent());
    List<String> lines = new ArrayList<>();
    for (Ticket t : next.values()) lines.add(String.join("\t", t.id(), encode(t.title()), encode(t.description()), t.priority(), t.status()));
    Path temp = DATA.resolveSibling("tickets.tmp");
    Files.write(temp, lines);
    Files.move(temp, DATA, StandardCopyOption.REPLACE_EXISTING);
    tickets.clear(); tickets.putAll(next);
}
```

## Funcionamiento

1. Crea el directorio donde se almacenan las incidencias,
   en caso de que no exista.

2. Crea una lista para almacenar los datos de las incidencias.

3. Recorre todas las incidencias y convierte sus datos en
   líneas de texto separadas por tabulaciones.

4. Codifica el título y la descripción en Base64 para evitar
   problemas con caracteres especiales y saltos de línea.

5. Guarda los datos en un archivo temporal llamado `tickets.tmp`.

6. Sustituye el archivo original `tickets.tsv` por el archivo
   temporal, reduciendo el riesgo de perder datos durante
   la escritura.

7. Actualiza el mapa de incidencias almacenado en memoria.

## Parámetros

- `next`: mapa que contiene las incidencias que se deben guardar.

## Excepciones

La función puede lanzar una excepción `IOException` si ocurre
algún error durante la creación, escritura o movimiento
de los archivos.

## Conclusión

Esta función permite mantener las incidencias almacenadas
de forma persistente y sincronizar los datos del archivo
con los datos de la aplicación.
