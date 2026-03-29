import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * DetectStack — identifies the tech stack of a GitHub repository.
 *
 * Can be called standalone via stdin or directly via detect() method.
 * Standalone: echo "content" | java -cp scripts DetectStack
 * Programmatic: DetectStack.detect(content)
 */
public class DetectStack {

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line.toLowerCase()).append("\n");
        }
        detect(sb.toString());
    }

    public static void detect(String rawContent) {
        String content = rawContent.toLowerCase();
        List<String> stacks = new ArrayList<>();

        // JavaScript / TypeScript
        if (content.contains("package.json")) {
            if (content.contains("\"react\""))       stacks.add("React");
            if (content.contains("\"next\""))        stacks.add("Next.js");
            if (content.contains("\"vue\""))         stacks.add("Vue.js");
            if (content.contains("\"angular\""))     stacks.add("Angular");
            if (content.contains("\"express\""))     stacks.add("Express.js");
            if (content.contains("\"nestjs\"") ||
                content.contains("\"@nestjs\""))     stacks.add("NestJS");
            if (content.contains("typescript"))      stacks.add("TypeScript");
            boolean hasJsFramework = stacks.stream().anyMatch(s ->
                List.of("React","Next.js","Vue.js","Angular",
                        "Express.js","NestJS").contains(s));
            if (!hasJsFramework)                     stacks.add("Node.js");
        }

        // Python
        if (content.contains("requirements.txt") ||
            content.contains("pyproject.toml")) {
            if (content.contains("fastapi"))         stacks.add("FastAPI");
            if (content.contains("flask"))           stacks.add("Flask");
            if (content.contains("django"))          stacks.add("Django");
            if (content.contains("langchain"))       stacks.add("LangChain");
            if (content.contains("anthropic"))       stacks.add("Anthropic SDK");
            if (content.contains("pytorch") ||
                content.contains("torch"))           stacks.add("PyTorch");
            if (content.contains("tensorflow"))      stacks.add("TensorFlow");
            boolean hasPyFramework = stacks.stream().anyMatch(s ->
                List.of("FastAPI","Flask","Django",
                        "PyTorch","TensorFlow").contains(s));
            if (!hasPyFramework)                     stacks.add("Python");
        }

        // Java / JVM
        if (content.contains("pom.xml")) {
            stacks.add("Java/Maven");
            if (content.contains("spring-boot"))     stacks.add("Spring Boot");
            if (content.contains("quarkus"))         stacks.add("Quarkus");
        }
        if (content.contains("build.gradle")) {
            stacks.add("Java/Gradle");
            if (content.contains("kotlin"))          stacks.add("Kotlin");
            if (content.contains("spring-boot"))     stacks.add("Spring Boot");
        }

        // Other languages
        if (content.contains("go.mod"))              stacks.add("Go");
        if (content.contains("cargo.toml"))          stacks.add("Rust");
        if (content.contains("gemfile"))             stacks.add("Ruby");
        if (content.contains("composer.json"))       stacks.add("PHP");
        if (content.contains("mix.exs"))             stacks.add("Elixir");
        if (content.contains("pubspec.yaml"))        stacks.add("Dart/Flutter");

        // Infrastructure
        if (content.contains("dockerfile"))          stacks.add("Docker");
        if (content.contains("docker-compose"))      stacks.add("Docker Compose");
        if (content.contains(".github/workflows"))   stacks.add("GitHub Actions");
        if (content.contains("terraform"))           stacks.add("Terraform");
        if (content.contains("kubernetes") ||
            content.contains("k8s"))                 stacks.add("Kubernetes");

        // Databases
        if (content.contains("postgres") ||
            content.contains("postgresql"))          stacks.add("PostgreSQL");
        if (content.contains("mongodb") ||
            content.contains("mongoose"))            stacks.add("MongoDB");
        if (content.contains("mysql"))               stacks.add("MySQL");
        if (content.contains("redis"))               stacks.add("Redis");
        if (content.contains("sqlite"))              stacks.add("SQLite");

        if (stacks.isEmpty()) {
            stacks.add("Unknown — review root structure manually");
        }

        System.out.println("Detected stack: " + String.join(" · ", stacks));
    }
}