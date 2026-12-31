import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class StreamTasksTest {
    private static int checks;

    private static void check(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Очікувалося " + expected + ", отримано " + actual);
        }
        checks++;
    }

    private static void testNames() {
        check("1. Ivan, 3. Peter",
                StreamTasks.oddIndexNames(List.of("Anna", "Ivan", "Maria", "Peter")));
        check("", StreamTasks.oddIndexNames(List.of()));
        check("", StreamTasks.oddIndexNames(List.of("Anna")));
        check("1. Ivan, 3. Ivan",
                StreamTasks.oddIndexNames(List.of("Anna", "Ivan", "Oleh", "Ivan")));
    }

    private static void testOrder() {
        check(List.of("ZOE", "IVAN", "ANNA", "ANNA"),
                StreamTasks.upperCaseDescending(List.of("Anna", "ivan", "zoe", "ANNA")));
        check(List.of(), StreamTasks.upperCaseDescending(List.of()));
    }

    private static void testNumbers() {
        check("0, 1, 2, 4, 5", StreamTasks.sortedNumbers(new String[]{"1, 2, 0", "4, 5"}));
        check("-3, 2, 2, 10", StreamTasks.sortedNumbers(new String[]{"10,2", " -3, 2 "}));
        check("", StreamTasks.sortedNumbers(new String[0]));
    }

    private static void testGenerator() {
        check(List.of(1L, 25214903928L, 206026503483683L, 245470556921330L, 105707381795861L),
                StreamTasks.generate(25214903917L, 11L, 1L << 48).limit(5).toList());
        check(List.of(0L, 1L, 4L, 3L, 0L), StreamTasks.generate(3, 1, 5, 0).limit(5).toList());
        check(List.of(2L, 13L, 10L),
                StreamTasks.generate(Long.MAX_VALUE, Long.MAX_VALUE, 19, 2).limit(3).toList());
        try {
            StreamTasks.generate(1, 1, 0);
            throw new AssertionError("Модуль не може бути нулем");
        } catch (IllegalArgumentException expected) {
            checks++;
        }
    }

    private static void testZip() {
        check(List.of("A", "1", "B", "2"),
                StreamTasks.zip(Stream.of("A", "B", "C"), Stream.of("1", "2")).toList());
        check(List.of(1, 4), StreamTasks.zip(Stream.of(1), Stream.of(4, 5)).toList());
        check(List.of(), StreamTasks.zip(Stream.empty(), Stream.of(1)).toList());
        check(List.of(), StreamTasks.zip(Stream.of(1), Stream.empty()).toList());
        check(List.of(1, 10, 2, 20, 3), StreamTasks.zip(
                Stream.iterate(1, i -> i + 1), Stream.iterate(10, i -> i + 10)).limit(5).toList());

        List<String> closed = new ArrayList<>();
        try (Stream<Integer> result = StreamTasks.zip(
                Stream.of(1).onClose(() -> closed.add("first")),
                Stream.of(2).onClose(() -> closed.add("second")))) {
            check(List.of(1, 2), result.toList());
        }
        check(List.of("first", "second"), closed);
    }

    public static void main(String[] args) {
        testNames();
        testOrder();
        testNumbers();
        testGenerator();
        testZip();
        System.out.println("Перевірок пройдено: " + checks);
    }
}
