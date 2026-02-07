import java.io.*;
import java.nio.file.*;
import java.util.stream.Stream;

public class RenomearInteractionClasses {

    public static void main(String[] args) throws IOException {
        // Caminho da raiz do projeto onde estão os arquivos .java
        Path rootPath = Paths.get("C:/UnderWorld Alpha/core/src/main/java");

        try (Stream<Path> paths = Files.walk(rootPath)) {
            paths.filter(Files::isRegularFile)
                 .filter(path -> path.toString().endsWith(".java"))
                 .forEach(RenomearInteractionClasses::processFile);
        }

        System.out.println("Substituições concluídas!");
    }

    private static void processFile(Path filePath) {
        try {
            // Lê o conteúdo do arquivo
            String content = new String(Files.readAllBytes(filePath));

            // Substitui os nomes antigos pelas novas classes
            content = content.replaceAll("\\bInteractionTarget\\b", "InteractionTargetClient");
            content = content.replaceAll("\\bInteractionManager\\b", "InteractionManagerClient");
            content = content.replaceAll("\\bInteractionDetector\\b", "InteractionDetectorClient");

            // Salva de volta no arquivo
            Files.write(filePath, content.getBytes());
            System.out.println("Atualizado: " + filePath);
        } catch (IOException e) {
            System.err.println("Erro processando: " + filePath);
            e.printStackTrace();
        }
    }
}
