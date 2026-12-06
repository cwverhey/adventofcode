package nl.casv.aoc2026.day04;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class App {
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            throw new IllegalArgumentException("Usage: App <filename> <part>");

        Path inputFile = Path.of(args[0]);
        List<String> lines = Files.readAllLines(inputFile);

        Map<Character, Byte> charToByte = Map.of(
            '?', (byte) 0,
            'r', (byte) 1,
            'o', (byte) 2,
            'y', (byte) 3,
            'g', (byte) 4,
            'b', (byte) 5,
            'v', (byte) 6
        );

        List<List<Byte>> input = lines.stream()
                .map(line -> line.chars()
                        .mapToObj(c -> charToByte.get((char) c))
                        .toList())
                .toList();

        int part = Integer.parseInt(args[1]);

        switch (part) {
            case 1 -> part1(input);
            case 2 -> part2(input);
            default -> throw new IllegalArgumentException("Part must be 1 or 2: " + part);
        }
    }

    private static void part1(List<List<Byte>> input) {

        int instructionsCount = 0;
        for (List<Byte> barcode : input) {
            //System.out.println(barcode);

            int width;
            widthLoop:
            for (width = 1; width <= barcode.size(); width++) {
                List<Byte> pattern = new ArrayList<>(barcode.subList(0, width));
                //System.out.println("Pattern: " + pattern);
                int patternCur = 0;
                for (int barcodeCur = width; barcodeCur < barcode.size(); barcodeCur++) {
                    if (pattern.get(patternCur) == 0)
                        pattern.set(patternCur, barcode.get(barcodeCur));
                    if (pattern.get(patternCur) != barcode.get(barcodeCur) && barcode.get(barcodeCur) != 0)
                        continue widthLoop;
                    patternCur = (patternCur + 1) % width;
                }
                break;
            }
            instructionsCount += width;
        }
        System.out.println(instructionsCount);
    }


    private static void part2(List<List<Byte>> input) {

        // concat lists
        List<Byte> barcode = input.stream()
            .flatMap(List::stream)
            .toList();
    
        int width;
        widthLoop:
        for (width = 1; width <= barcode.size(); width++) {
            List<Byte> pattern = new ArrayList<>(barcode.subList(0, width));
            //System.out.println("Pattern: " + pattern);
            int patternCur = 0;
            for (int barcodeCur = width; barcodeCur < barcode.size(); barcodeCur++) {
                if (pattern.get(patternCur) == 0)
                    pattern.set(patternCur, barcode.get(barcodeCur));
                if (pattern.get(patternCur) != barcode.get(barcodeCur) && barcode.get(barcodeCur) != 0)
                    continue widthLoop;
                patternCur = (patternCur + 1) % width;
            }
            break;
        }

        System.out.println(width);
    }
}