import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.Base64;

/**
 * FetchRepo — fetches key information from a GitHub repository.
 *
 * Uses the GitHub CLI (gh) under the hood via ProcessBuilder.
 * Usage: java -cp scripts FetchRepo owner/repo
 */
public class FetchRepo {

    static String repo;

    public static void main(String[] args) throws Exception {

        // ── Validate input ─────────────────────────────────────────────────
        if (args.length == 0) {
            System.err.println("Error: No repository specified.");
            System.err.println("Usage: java -cp scripts FetchRepo owner/repo");
            System.exit(1);
        }

        repo = args[0];
        System.out.println("=== REPOSITORY: " + repo + " ===");
        System.out.println();

        // ── Metadata ───────────────────────────────────────────────────────
        System.out.println("--- METADATA ---");
        String metadata = runGh("repo", "view", repo,
            "--json",
            "name,description,primaryLanguage,languages," +
            "stargazerCount,forkCount,createdAt,updatedAt," +
            "isArchived,defaultBranchRef");
        System.out.println(metadata.isEmpty()
            ? "Could not fetch metadata — check repo name and access"
            : metadata);
        System.out.println();

        // ── Root structure ─────────────────────────────────────────────────
        System.out.println("--- ROOT STRUCTURE ---");
        String rootStructure = runGh("api",
            "repos/" + repo + "/contents/",
            "--jq", ".[].name");
        System.out.println(rootStructure.isEmpty()
            ? "Could not fetch root structure"
            : rootStructure);
        System.out.println();

        // ── README ─────────────────────────────────────────────────────────
        System.out.println("--- README ---");
        String readmeRaw = runGh("api",
            "repos/" + repo + "/readme",
            "--jq", ".content");
        if (!readmeRaw.isEmpty()) {
            String decoded = decodeBase64(readmeRaw.trim());
            String[] lines = decoded.split("\n");
            int limit = Math.min(lines.length, 150);
            for (int i = 0; i < limit; i++) {
                System.out.println(lines[i]);
            }
        } else {
            System.out.println("No README found");
        }
        System.out.println();

        // ── Dependency files ───────────────────────────────────────────────
        System.out.println("--- DEPENDENCIES ---");
        String[] depFiles = {
            "package.json", "requirements.txt", "pyproject.toml",
            "pom.xml", "build.gradle", "go.mod", "Cargo.toml",
            "Gemfile", "composer.json", "mix.exs", "pubspec.yaml"
        };
        for (String file : depFiles) {
            String content = runGh("api",
                "repos/" + repo + "/contents/" + file,
                "--jq", ".content");
            if (!content.isEmpty()) {
                String decoded = decodeBase64(content.trim());
                String[] lines = decoded.split("\n");
                int limit = Math.min(lines.length, 60);
                System.out.println("[" + file + "]");
                for (int i = 0; i < limit; i++) {
                    System.out.println(lines[i]);
                }
                System.out.println();
            }
        }

        // ── CI/CD signals ──────────────────────────────────────────────────
        System.out.println("--- CI/CD ---");
        String[] ciPaths = {
            ".github/workflows", "Dockerfile", "docker-compose.yml",
            ".travis.yml", ".circleci/config.yml", "Jenkinsfile"
        };
        for (String path : ciPaths) {
            String result = runGh("api",
                "repos/" + repo + "/contents/" + path);
            if (!result.isEmpty()) {
                System.out.println("Found: " + path);
            }
        }
        System.out.println();

        // ── Source structure ───────────────────────────────────────────────
        System.out.println("--- SOURCE STRUCTURE ---");
        String[] srcDirs = {
            "src", "lib", "app", "cmd", "internal", "pkg", "main"
        };
        for (String dir : srcDirs) {
            String contents = runGh("api",
                "repos/" + repo + "/contents/" + dir,
                "--jq", ".[].name");
            if (!contents.isEmpty()) {
                System.out.println(dir + "/:");
                System.out.println(contents);
                System.out.println();
            }
        }

        // ── Stack detection ────────────────────────────────────────────────
        System.out.println("--- STACK DETECTION ---");
        DetectStack.detect(metadata + rootStructure);
        System.out.println();

        System.out.println("=== END ===");
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    /**
     * Runs a gh command and returns its stdout as a string.
     * Suppresses stderr so errors are handled gracefully.
     */
    static String runGh(String... ghArgs) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add("gh");
        cmd.addAll(Arrays.asList(ghArgs));

        // Disable pager
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.environment().put("GH_PAGER", "cat");
        pb.redirectErrorStream(false);

        Process process = pb.start();

        BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                process.getInputStream(), StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        process.waitFor();
        return sb.toString().trim();
    }

    /**
     * Decodes a base64 string returned by the GitHub API.
     * GitHub adds newlines inside base64 content — strip them first.
     */
    static String decodeBase64(String encoded) {
        try {
            String clean = encoded.replace("\\n", "")
                                  .replace("\n", "")
                                  .replace("\"", "");
            byte[] decoded = Base64.getDecoder().decode(clean);
            return new String(decoded, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }
}