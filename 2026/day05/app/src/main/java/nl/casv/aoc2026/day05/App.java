package nl.casv.aoc2026.day05;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class App {
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            throw new IllegalArgumentException("Usage: App <filename> <part>");

        // parse input file
        String rawInput = Files.readAllLines(Path.of(args[0])).get(0);
        Pattern pattern = Pattern.compile("\\[(.*?)\\]");
        Matcher matcher = pattern.matcher(rawInput);

        List<String> keys = new ArrayList<>();
        while (matcher.find())
            keys.add(matcher.group(1));
        
        int part = Integer.parseInt(args[1]);

        switch (part) {
            case 1 -> part1(keys);
            case 2 -> part2(keys);
            default -> throw new IllegalArgumentException("Part must be 1 or 2: " + part);
        }
    }

    private static void part1(List<String> keys) {

        System.out.println("Part 1: " + keys);

        class Magnetron {
            int value = 0;

            public void add(int a) {
                value = value * 10 + a;
            }

            public void mul(int a) {
                value *= a;
            }

            public void div(int a) {
                value /= a;
            }

            public void replace(int a, int b) {
                value = Integer.parseInt(String.valueOf(value).replace(String.valueOf(a), String.valueOf(b)));
            }

            public void oct() {
                value = Integer.parseInt(Integer.toOctalString(value));
            }

            public void bksp() {
                value /= 10;
            }

            public int pressKey(String key) {
                if (key.equals("bksp")) {
                    bksp();
                } else if (key.equals("oct")) {
                    oct();
                } else {
                    List<Integer> numbers = Pattern.compile("\\d+").matcher(key).results()
                        .map(m -> Integer.parseInt(m.group()))
                        .toList();

                    if (key.contains("->"))
                        replace(numbers.get(0), numbers.get(1));
                    else if (key.contains("/"))
                        div(numbers.get(0));
                    else if (key.contains("*"))
                        mul(numbers.get(0));
                    else
                        add(numbers.get(0));
                }
                return value;
            }
        }

        Magnetron magnetron = new Magnetron();
        Set<Integer> seen = new HashSet<>();
        seen.add(0);

        for (String aKey : keys) {
            magnetron.value = 0;
            int aValue = magnetron.pressKey(aKey);
            seen.add(aValue);

            for (String bKey : keys) {
                magnetron.value = aValue;
                int bValue = magnetron.pressKey(bKey);
                seen.add(bValue);

                for (String cKey : keys) {
                    magnetron.value = bValue;
                    seen.add(magnetron.pressKey(cKey));
                }
            }
        }

        int sum = seen.stream().mapToInt(Integer::intValue).sum();
        System.out.println(sum);
    }


    private static void part2(List<String> keys) {

        System.out.println("Part 2: " + keys);

        class Magnetron {
            int value = 0;
            Set<Integer> seen = new HashSet<>(List.of(0));
            List<String> keys;

            public Magnetron(List<String> keys) {
                this.keys = keys;
            }

            public void add(int a) {
                this.value = this.value * 10 + a;
            }

            public void mul(int a) {
                this.value *= a;
            }

            public void div(int a) {
                this.value /= a;
            }

            public void replace(int a, int b) {
                this.value = Integer.parseInt(String.valueOf(this.value).replace(String.valueOf(a), String.valueOf(b)));
            }

            public void oct() {
                this.value = Integer.parseInt(Integer.toOctalString(this.value));
            }

            public void bksp() {
                this.value /= 10;
            }

            public int pressKey(String key) {
                if (key.equals("bksp")) {
                    bksp();
                } else if (key.equals("oct")) {
                    oct();
                } else {
                    List<Integer> numbers = Pattern.compile("\\d+").matcher(key).results()
                        .map(m -> Integer.parseInt(m.group()))
                        .toList();

                    if (key.contains("->"))
                        replace(numbers.get(0), numbers.get(1));
                    else if (key.contains("/"))
                        div(numbers.get(0));
                    else if (key.contains("*"))
                        mul(numbers.get(0));
                    else
                        add(numbers.get(0));
                }
                return this.value;
            }

            public int depthFirstSearch() {
                int oldValue = value;
                for (String key : this.keys) {
                    this.value = oldValue;
                    int newValue = pressKey(key);
                    if (newValue < 10000 && !seen.contains(newValue)) {
                        seen.add(newValue);
                        depthFirstSearch();                    
                    }
                }
                return seen.stream().mapToInt(Integer::intValue).sum();
            }
        }

        Magnetron magnetron = new Magnetron(keys);
        System.out.println(magnetron.depthFirstSearch());

    }
}