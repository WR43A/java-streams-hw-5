import java.math.BigInteger;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class StreamTasks {

    public static String oddIndexNames(List<String> names) {
        // Індекси списку починаються з нуля.
        return IntStream.range(0, names.size())
                .filter(i -> i % 2 == 1)
                .mapToObj(i -> i + ". " + names.get(i))
                .collect(Collectors.joining(", "));
    }

    public static List<String> upperCaseDescending(List<String> words) {
        return words.stream()
                .map(word -> word.toUpperCase(Locale.ROOT))
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    public static String sortedNumbers(String[] groups) {
        return Arrays.stream(groups)
                .flatMap(group -> Arrays.stream(group.split(",")))
                .map(String::trim)
                .mapToInt(Integer::parseInt)
                .sorted()
                .mapToObj(Integer::toString)
                .collect(Collectors.joining(", "));
    }

    public static Stream<Long> generate(long a, long c, long m) {
        return generate(a, c, m, 1L);
    }

    public static Stream<Long> generate(long a, long c, long m, long seed) {
        if (m <= 0) {
            throw new IllegalArgumentException("Модуль має бути додатним");
        }

        // Добуток a * x може вийти за межі long ще до обчислення остачі.
        BigInteger multiplier = BigInteger.valueOf(a);
        BigInteger increment = BigInteger.valueOf(c);
        BigInteger modulus = BigInteger.valueOf(m);

        return Stream.iterate(seed, x -> multiplier.multiply(BigInteger.valueOf(x))
                .add(increment)
                .mod(modulus)
                .longValueExact());
    }

    public static <T> Stream<T> zip(Stream<T> first, Stream<T> second) {
        Iterator<T> left = first.iterator();
        Iterator<T> right = second.iterator();

        Iterator<T> alternating = new Iterator<>() {
            private boolean takeSecond;

            @Override
            public boolean hasNext() {
                // Нову пару починаємо лише тоді, коли є обидва елементи.
                return takeSecond || (left.hasNext() && right.hasNext());
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                T value = takeSecond ? right.next() : left.next();
                takeSecond = !takeSecond;
                return value;
            }
        };

        Spliterator<T> items = Spliterators.spliteratorUnknownSize(alternating, Spliterator.ORDERED);
        return StreamSupport.stream(items, false)
                .onClose(first::close)
                .onClose(second::close);
    }

    public static void main(String[] args) {
        List<String> names = List.of("Anna", "Ivan", "Maria", "Peter", "Olena");
        System.out.println(oddIndexNames(names));
        System.out.println(upperCaseDescending(names));
        System.out.println(sortedNumbers(new String[]{"1, 2, 0", "4, 5"}));
        System.out.println(generate(25214903917L, 11L, 1L << 48).limit(5).toList());
        System.out.println(zip(Stream.of("A", "B", "C"), Stream.of("1", "2")).toList());
    }
}
