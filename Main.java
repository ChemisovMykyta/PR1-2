import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;


@FunctionalInterface
interface MyExecutor<T, R> {
    R execute(T t);

    default void logStart() {
        System.out.println("Start execution...");
    }

    static void printStatic(String msg) {
        System.out.println("Static msg: " + msg);
    }
}


public class Main {

    public static void main(String[] args) {
        task1And2();
        System.out.println("----------------");
        task3StreamPipeline();
        System.out.println("----------------");
        task4Composition();
        System.out.println("----------------");
        runUnitTests();
        System.out.println("----------------");
        benchmark();
    }

    private static void task1And2() {
        MyExecutor.printStatic("Interface test");

        MyExecutor<String, Integer> stringToLen = String::length;
        System.out.println("Length of 'Java': " + stringToLen.execute("Java"));

        MyExecutor<Double, Long> rounder = Math::round;
        System.out.println("Round 3.7: " + rounder.execute(3.7));

        MyExecutor<Integer, String> intToString = (i) -> "Number is " + i;
        intToString.logStart();
        System.out.println(intToString.execute(100));
    }

    private static void task3StreamPipeline() {
        List<String> data = Arrays.asList("10", "20", "5", "15", "abc", "30");

        Predicate<String> isNumeric = s -> s.matches("\\d+");
        Function<String, Integer> parser = Integer::parseInt;
        Consumer<Integer> printer = val -> System.out.print(val + " ");

        System.out.print("Stream result: ");
        int sum = data.stream()
                .filter(isNumeric)
                .map(parser)
                .filter(n -> n > 10)
                .peek(printer)
                .reduce(0, Integer::sum);

        System.out.println("\nSum > 10: " + sum);
    }

    private static void task4Composition() {
        Function<Integer, Integer> timesTwo = x -> x * 2;
        Function<Integer, Integer> plusFive = x -> x + 5;

        Function<Integer, Integer> f1 = timesTwo.andThen(plusFive);
        System.out.println("(10 * 2) + 5 = " + f1.apply(10));

        Function<Integer, Integer> f2 = timesTwo.compose(plusFive);
        System.out.println("(10 + 5) * 2 = " + f2.apply(10));
    }

    private static void runUnitTests() {
        System.out.println("Running tests...");
        int passed = 0;

        MyExecutor<String, String> reverser = s -> new StringBuilder(s).reverse().toString();
        if (reverser.execute("abc").equals("cba")) passed++;
        else System.out.println("Test 1 Failed");

        Predicate<Integer> isEven = n -> n % 2 == 0;
        if (isEven.test(4) && !isEven.test(5)) passed++;
        else System.out.println("Test 2 Failed");

        Function<Integer, Integer> f1 = x -> x + 1;
        Function<Integer, Integer> f2 = x -> x * 2;
        if (f1.andThen(f2).apply(3) == 8) passed++;
        else System.out.println("Test 3 Failed");

        if (f1.compose(f2).apply(3) == 7) passed++;
        else System.out.println("Test 4 Failed");

        List<Integer> nums = Arrays.asList(1, 2, 3);
        long count = nums.stream().filter(n -> n > 1).count();
        if (count == 2) passed++;
        else System.out.println("Test 5 Failed");

        System.out.println("Tests passed: " + passed + "/5");
    }

    private static void benchmark() {
        int size = 10000;
        int[] arr = new int[size];
        Random r = new Random();
        for (int i = 0; i < size; i++) arr[i] = r.nextInt(100);

        long start1 = System.nanoTime();
        long sum1 = 0;
        for (int val : arr) {
            if (val % 2 == 0) sum1 += val;
        }
    }
}