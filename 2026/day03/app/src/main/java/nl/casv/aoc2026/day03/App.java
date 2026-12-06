
package nl.casv.aoc2026.day03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

public class App {

    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            throw new IllegalArgumentException("Usage: App <filename> <part>");

        // parse input file
        App app = new App();
        List<String> input = Files.readAllLines(Path.of(args[0]));

        System.out.println("Welcome to the jungle!");
        for (String row : input) System.out.println(row);

        // run the requested part
        int part = Integer.parseInt(args[1]);
        switch (part) {
            case 1 -> app.part1(input);
            case 2 -> app.part2(input);
            default -> throw new IllegalArgumentException("Part must be 1 or 2: " + part);
        }
    }

    private void part1(List<String> input) {

        record Point(int x, int y) {}

        class PointCollection {
            Set<Point> points = new HashSet<>();

            Map<Integer, TreeSet<Integer>> byX = new HashMap<>();
            Map<Integer, TreeSet<Integer>> byY = new HashMap<>();

            void add(Point p) {
                points.add(p);
                byX.computeIfAbsent(p.x(), k -> new TreeSet<>()).add(p.y()); // computeIfAbsent: return key if existing and non-null, otherwise run function
                byY.computeIfAbsent(p.y(), k -> new TreeSet<>()).add(p.x());
            }

            boolean contains(int x, int y) {
                return points.contains(new Point(x, y));
            }

            // Same x, higher y
            SortedSet<Integer> higherY(int x, int y) {
                return byX.getOrDefault(x, new TreeSet<>()).tailSet(y, false);
            }

            // Same y, higher x
            SortedSet<Integer> higherX(int x, int y) {
                return byY.getOrDefault(y, new TreeSet<>()).tailSet(x, false);
            }
        }

        // parse input into points
        PointCollection points = new PointCollection();
        for (int y = 0; y < input.size(); y++) {
            String row = input.get(y);
            for (int x = 0; x < row.length(); x++) {
                if (row.charAt(x) == '#')
                    points.add(new Point(x, y));
            }
        }
        
        // count squares
        int squares = 0;
        for (Point p : points.points) {

            SortedSet<Integer> higherXoffset = new TreeSet<>();
            for (int value : points.higherX(p.x(), p.y()))
                higherXoffset.add(value - p.x());

            SortedSet<Integer> higherYoffset = new TreeSet<>();
            for (int value : points.higherY(p.x(), p.y()))
                higherYoffset.add(value - p.y());

            higherXoffset.retainAll(higherYoffset);
            for (int offset : higherXoffset) {
                if (points.contains(p.x() + offset, p.y() + offset)) {
                    //System.out.printf("Square: (%d, %d) + %d%n", p.x(), p.y(), offset);
                    squares++;
                }
            }
        }
        System.out.println(squares);
    }

    private void part2(List<String> input) {
        
        record Point(int x, int y) {
            Point subtract(Point other) {
                return new Point(this.x() - other.x(), this.y() - other.y());
            }
            Point add(Point other) {
                return new Point(this.x() + other.x(), this.y() + other.y());
            }
        }

        // NavigableSet sorted by Y, then by X
        NavigableSet<Point> points = new TreeSet<>(
            Comparator.comparingInt(Point::y).thenComparingInt(Point::x)
        );

        // parse input into NavigableSet of points
        for (int y = 0; y < input.size(); y++) {
            String row = input.get(y);
            for (int x = 0; x < row.length(); x++)
                if (row.charAt(x) == '#')
                    points.add(new Point(x, y));
        }

        // check if points [p, q, r, s] form a square, clockwise, with p being the top-left corner
        int squares = 0;
        for (Point p : points) {

            // iterate over all points q with higher Y or same Y and higher X
            for (Point q : points.tailSet(p, false)) {

                // calculate r and check if it exists
                Point delta = q.subtract(p);
                Point r = q.add(new Point(-delta.y(), delta.x()));
                if (points.contains(r)) {

                    // calculate s and check if it exists
                    Point s = r.add(new Point(-delta.x(), -delta.y()));
                    if (points.contains(s)) {
                        squares++;
                    }
                }
            }
        }
        System.out.println(squares/2);
    }

}
