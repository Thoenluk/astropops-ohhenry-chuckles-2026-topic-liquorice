package ch.thoenluk.solvers.StartingToThinkTheElvesAreNotGreatAtInventoryManagement;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;
import ch.thoenluk.ut.UtMath;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Day(1)
@InputFormat(InputParser.MULTILINE_INTEGER_LIST)
public class LiteralBaseMethodCallinator implements ChristmasSaver<List<Integer>> {
    @Override
    public String saveChristmas(List<Integer> input) {
        return doTheThing(input, Comparator.reverseOrder());
    }

    @Override
    public String saveChristmasAgain(List<Integer> input) {
        return doTheThing(input, Comparator.naturalOrder());
    }

    private static String doTheThing(final List<Integer> input, final Comparator<Long> order) {
        return input.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(order))
                .limit(3)
                .map(Map.Entry::getKey)
                .reduce(UtMath::overflowSafeProduct)
                .orElseThrow()
                .toString();
    }
}
