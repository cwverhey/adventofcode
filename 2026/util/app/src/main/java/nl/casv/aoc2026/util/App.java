package nl.casv.aoc2026.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class App {
    private static final String ADVENT_OF_CODE_URL = "https://adventofcode.com/2026";
    private static final Path DEFAULT_SESSION_FILE = Path.of("session.txt");
    private static final int USAGE_ERROR = 2;
    private static final Pattern SUBMISSION_RESULT = Pattern.compile(
            "<main\\b[^>]*>\\s*<article\\b[^>]*>\\s*<p\\b[^>]*>(.*?)</p\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    public static void main(String[] args) throws IOException, InterruptedException {
        int exitCode = run(args);
        if (exitCode != 0) System.exit(exitCode);
    }

    static int run(String[] args) throws IOException, InterruptedException {
        return run(args, System.in);
    }

    static int run(String[] args, InputStream input) throws IOException, InterruptedException {
        String command = args.length > 0 ? args[0] : "";
        return switch (command) {
            case "getInput" -> getInput(args);
            case "submit" -> submit(args, input);
            default -> {
                if (!command.isEmpty()) System.err.println("Unknown command: " + command);
                System.err.println("Usage:");
                System.err.println("  getInput <day> [--session-file <path>]");
                System.err.println("  submit <day> <part> [--session-file <path>]");
                System.err.println("The default session cookie file is session.txt (relative to the current directory).");
                yield USAGE_ERROR;
            }
        };
    }

    private static int getInput(String[] args) throws IOException, InterruptedException {
        CommandOptions options = parseOptions(args, 1);
        int day = Integer.parseInt(options.arguments().get(0));
        String session = readSession(options.sessionFile());

        URI uri = URI.create(ADVENT_OF_CODE_URL + "/day/" + day + "/input");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Cookie", "session=" + session)
                .header("Accept", "text/plain")
                .GET()
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Advent of Code returned HTTP " + response.statusCode()
                    + " while fetching the input.");
            return 1;
        }

        Path inputFile = Path.of("day%02d".formatted(day), "input");
        Files.createDirectories(inputFile.getParent());
        Files.writeString(
                inputFile,
                response.body(),
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);
        System.out.println("Saved day " + day + " input to " + inputFile.toAbsolutePath());
        return 0;
    }

    private static int submit(String[] args, InputStream input) throws IOException, InterruptedException {
        CommandOptions options = parseOptions(args, 2);
        int day = Integer.parseInt(options.arguments().get(0));
        int part = Integer.parseInt(options.arguments().get(1));
        String session = readSession(options.sessionFile());

        String submittedText = new String(input.readAllBytes(), StandardCharsets.UTF_8).strip();
        String answer = submittedText.lines().reduce((previous, current) -> current).orElse("").strip();
        System.out.println("Submitting answer for day " + day + ", part " + part + ": " + answer + "...");
        if (answer.isEmpty()) throw new IllegalArgumentException("No answer provided on standard input.");

        String formBody = "level=" + part + "&answer=" + URLEncoder.encode(answer, StandardCharsets.UTF_8);
        URI uri = URI.create(ADVENT_OF_CODE_URL + "/day/" + day + "/answer");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Cookie", "session=" + session)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "text/html")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Advent of Code returned HTTP " + response.statusCode()
                    + " while submitting the answer.");
            return 1;
        }

        String result = response.body();
        Matcher matcher = SUBMISSION_RESULT.matcher(result);
        System.out.println(matcher.find() ? matcher.group(1) : result);
        return 0;
    }

    private static CommandOptions parseOptions(String[] args, int positionalCount) {
        if (args.length < positionalCount + 1) throw new IllegalArgumentException("Missing command arguments.");

        var positional = new java.util.ArrayList<String>(positionalCount);
        for (int i = 1; i <= positionalCount; i++) positional.add(args[i]);

        Path sessionFile = DEFAULT_SESSION_FILE;
        for (int i = positionalCount + 1; i < args.length; i++) {
            if (!args[i].equals("--session-file")) throw new IllegalArgumentException("Unknown option: " + args[i]);
            if (i + 1 >= args.length) throw new IllegalArgumentException("--session-file requires a path.");
            sessionFile = Path.of(args[++i]);
        }
        return new CommandOptions(positional, sessionFile);
    }

    private static String readSession(Path sessionFile) throws IOException {
        String session = Files.readString(sessionFile).trim();
        if (session.isEmpty() || session.contains("\n") || session.contains("\r"))
            throw new IOException("Session cookie file must contain only the session value on one line: " + sessionFile);
        return session;
    }

    private record CommandOptions(java.util.List<String> arguments, Path sessionFile) {
    }
}