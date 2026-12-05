package nl.casv.aoc2026.day01;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class App {
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            throw new IllegalArgumentException("Usage: App <filename> <part>");

        Path inputFile = Path.of(args[0]);
        List<String> lines = Files.readAllLines(inputFile);

        int part = Integer.parseInt(args[1]);

        switch (part) {
            case 1 -> part1(lines);
            case 2 -> part2(lines);
            default -> throw new IllegalArgumentException("Part must be 1 or 2: " + part);
        }
    }

    private static void part1(List<String> lines) {
        Map<Integer, Integer> counts = new TreeMap<>();
        for (String line : lines)
            counts.merge(Integer.parseInt(line), 1, Integer::sum);

        List<Map.Entry<Integer, Integer>> countsByFreqDesc = counts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .toList();

        List<Integer> topThreeKeys = countsByFreqDesc.stream()
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        long product = topThreeKeys.stream()
                .mapToLong(Integer::longValue)
                .reduce(1L, Math::multiplyExact);

        System.out.println(product);
    }

    private static void part2(List<String> lines) {
        Map<Integer, Integer> counts = new TreeMap<>();
        for (String line : lines)
            counts.merge(Integer.parseInt(line), 1, Integer::sum);

        List<Map.Entry<Integer, Integer>> countsByFreqDesc = counts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue())
                .toList();

        List<Integer> topThreeKeys = countsByFreqDesc.stream()
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        long product = topThreeKeys.stream()
                .mapToLong(Integer::longValue)
                .reduce(1L, Math::multiplyExact);

        System.out.println(product);
    }
}
