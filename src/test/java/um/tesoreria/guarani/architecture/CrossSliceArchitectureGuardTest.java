package um.tesoreria.guarani.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guardrail de la política de dependencias entre slices:
 *
 * <ul>
 *   <li>{@code domain/} sólo importa {@code java.*}, Lombok y su propio dominio.</li>
 *   <li>{@code application/} sólo usa su dominio/puertos propios y estereotipos/transacciones Spring;
 *       nunca otro slice, su propia infraestructura ni paquetes raíz ({@code util}, {@code configuration}).</li>
 *   <li>{@code infrastructure/} sólo puede importar otro slice a través de su puerto público
 *       ({@code domain.ports.in}); nunca entidades, modelos, repositorios ni servicios de otro slice.</li>
 *   <li>Los controllers de slices no importan entidades JPA.</li>
 *   <li>No se agregan anotaciones {@code @Query} ni {@code @EntityGraph}.</li>
 * </ul>
 *
 * <p>La deuda previa queda fijada en las allowlists de {@code src/test/resources/architecture/}.
 * Son listas shrink-only: un archivo nuevo que viole la regla rompe el test; cuando un archivo
 * de la lista deja de violar, hay que quitar su entrada (también rompe el test).</p>
 */
class CrossSliceArchitectureGuardTest {

    private static final Path MAIN_JAVA_ROOT = Path.of(System.getProperty("user.dir"), "src/main/java");
    private static final Path HEXAGONAL_ROOT = MAIN_JAVA_ROOT.resolve("um/tesoreria/guarani/hexagonal/guarani");
    private static final Path BASELINE_DIR = Path.of(System.getProperty("user.dir"), "src/test/resources/architecture");
    private static final String HEXAGONAL_PACKAGE = "um.tesoreria.guarani.hexagonal.guarani.";
    private static final Pattern IMPORT_PATTERN = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.*]+);", Pattern.MULTILINE);
    private static final Set<String> LAYERS = Set.of("domain", "application", "infrastructure");

    @Test
    void noHayDependenciasCruzadasNiImportsLegacyNuevos() throws IOException {
        Set<String> current = crossSliceViolations();
        assertBaseline("cross-slice-baseline.txt", current,
                "Imports cruzados o de capa/paquete raíz no permitidos. Resolvé con un puerto en "
                        + "domain/ports/out y un adaptador que consuma el domain/ports/in del slice dueño, "
                        + "o con modelos/read models propios del slice.");
    }

    @Test
    void todosLosArchivosHexagonalesPertenecenAUnaCapaReconocida() throws IOException {
        Set<String> invalidos = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            if (layerOf(parts(relative)) == null) {
                invalidos.add(relative.toString().replace('\\', '/'));
            }
        }
        assertThat(invalidos)
                .withFailMessage("Archivos bajo hexagonal/guarani fuera de domain/application/infrastructure: %s",
                        invalidos)
                .isEmpty();
    }

    @Test
    void controllersHexagonalesNoImportanEntidades() throws IOException {
        Set<String> current = controllerEntityViolations();
        assertBaseline("controller-entity-baseline.txt", current,
                "Controllers con imports de entidades JPA. Exponé DTOs propios del slice.");
    }

    @Test
    void noSeAgreganAnotacionesQuery() throws IOException {
        Set<String> current = annotatedFiles(MAIN_JAVA_ROOT, "Query");
        assertBaseline("query-annotation-baseline.txt", current,
                "Archivos con @Query. Usá consultas derivadas o Criteria API en un *RepositoryCustomImpl.");
    }

    @Test
    void noSeAgreganAnotacionesEntityGraph() throws IOException {
        Set<String> current = new LinkedHashSet<>();
        for (Path file : javaFiles(MAIN_JAVA_ROOT)) {
            boolean hasAnnotation = Files.readAllLines(file).stream()
                    .anyMatch(line -> line.trim().matches("^@(?:[\\w]+\\.)*EntityGraph\\b.*"));
            if (hasAnnotation) {
                current.add(MAIN_JAVA_ROOT.relativize(file).toString().replace('\\', '/'));
            }
        }
        assertBaseline("entity-graph-baseline.txt", current,
                "No se permiten @EntityGraph: usá consultas derivadas/Criteria explícitos o enriquecimiento por puertos.");
    }

    private void assertBaseline(String baselineFile, Set<String> current, String message) throws IOException {
        Set<String> baseline = readBaseline(baselineFile);

        List<String> nuevos = current.stream()
                .filter(path -> !baseline.contains(path))
                .sorted()
                .toList();
        assertThat(nuevos)
                .withFailMessage(() -> """
                        %s
                        Archivos nuevos:
                        %s
                        Actualizá la implementación; no agregues entradas a %s.""".formatted(
                        message, String.join("\n", nuevos), baselineFile))
                .isEmpty();

        List<String> obsoletos = baseline.stream()
                .filter(path -> !current.contains(path))
                .sorted()
                .toList();
        assertThat(obsoletos)
                .withFailMessage(() -> """
                        La baseline %s tiene entradas que ya no violan la regla (archivo limpio o eliminado):
                        %s
                        Quitalas de src/test/resources/architecture/%s.""".formatted(
                        baselineFile, String.join("\n", obsoletos), baselineFile))
                .isEmpty();
    }

    private Set<String> crossSliceViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            List<String> parts = parts(relative);
            String layer = layerOf(parts);
            if (layer == null) {
                continue;
            }
            String slice = sliceOf(parts);
            String ownPackage = HEXAGONAL_PACKAGE + slice;
            for (String imported : imports(file)) {
                if (isForbiddenImport(layer, ownPackage, imported)) {
                    violations.add(relative.toString().replace('\\', '/'));
                    break;
                }
            }
        }
        return violations;
    }

    private boolean isForbiddenImport(String layer, String ownPackage, String imported) {
        return switch (layer) {
            case "domain" -> !(imported.startsWith("java.")
                    || imported.startsWith("lombok.")
                    || imported.startsWith(ownPackage + ".domain."));
            case "application" -> {
                if (imported.startsWith(ownPackage + ".")) {
                    yield imported.startsWith(ownPackage + ".infrastructure.");
                }
                if (imported.startsWith("java.") || imported.startsWith("javax.") || imported.startsWith("lombok.")) {
                    yield false;
                }
                yield !(imported.startsWith("org.springframework.stereotype.")
                        || imported.startsWith("org.springframework.transaction.annotation."));
            }
            case "infrastructure" -> isForbiddenInfrastructureImport(ownPackage, imported);
            default -> false;
        };
    }

    private boolean isForbiddenInfrastructureImport(String ownPackage, String imported) {
        if (imported.startsWith(ownPackage + ".")) {
            return false;
        }
        if (!imported.startsWith("um.tesoreria.guarani.")) {
            return false;
        }
        if (imported.startsWith("um.tesoreria.guarani.configuration.")) {
            return false;
        }
        if (imported.startsWith(HEXAGONAL_PACKAGE)) {
            String rest = imported.substring(HEXAGONAL_PACKAGE.length());
            return !rest.contains(".domain.ports.in.");
        }
        return true;
    }

    private Set<String> controllerEntityViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            List<String> parts = parts(relative);
            if (!relative.getFileName().toString().endsWith("Controller.java")
                    || !parts.contains("infrastructure")
                    || !parts.contains("web")
                    || !parts.contains("controller")) {
                continue;
            }
            for (String imported : imports(file)) {
                if (imported.contains(".infrastructure.persistence.entity.")
                        || imported.startsWith("um.tesoreria.guarani.model.")) {
                    violations.add(relative.toString().replace('\\', '/'));
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> annotatedFiles(Path root, String annotation) throws IOException {
        Set<String> files = new LinkedHashSet<>();
        Pattern pattern = Pattern.compile("^@(?:[\\w]+\\.)*" + annotation + "\\b.*");
        for (Path file : javaFiles(root)) {
            boolean found = Files.readAllLines(file).stream()
                    .anyMatch(line -> pattern.matcher(line.trim()).matches());
            if (found) {
                files.add(root.relativize(file).toString().replace('\\', '/'));
            }
        }
        return files;
    }

    private Set<String> readBaseline(String file) throws IOException {
        Set<String> entries = new LinkedHashSet<>();
        for (String line : Files.readAllLines(BASELINE_DIR.resolve(file))) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private Set<String> imports(Path file) throws IOException {
        Set<String> imports = new LinkedHashSet<>();
        Matcher matcher = IMPORT_PATTERN.matcher(Files.readString(file));
        while (matcher.find()) {
            imports.add(matcher.group(1));
        }
        return imports;
    }

    private List<Path> javaFiles(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return List.of();
        }
        try (var stream = Files.walk(root)) {
            return stream.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
    }

    private List<String> parts(Path relative) {
        List<String> parts = new ArrayList<>();
        for (Path part : relative) {
            parts.add(part.toString());
        }
        return parts;
    }

    private String sliceOf(List<String> parts) {
        int index = firstLayerIndex(parts);
        if (index > 0) {
            return String.join(".", parts.subList(0, index));
        }
        if (index == 0) {
            return parts.getFirst();
        }
        return String.join(".", parts.subList(0, parts.size() - 1));
    }

    private String layerOf(List<String> parts) {
        for (String layer : LAYERS) {
            if (parts.contains(layer)) {
                return layer;
            }
        }
        return null;
    }

    private int firstLayerIndex(List<String> parts) {
        for (int i = 0; i < parts.size(); i++) {
            if (LAYERS.contains(parts.get(i))) {
                return i;
            }
        }
        return -1;
    }
}
