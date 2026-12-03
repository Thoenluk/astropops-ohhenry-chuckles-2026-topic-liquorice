package ch.thoenluk.solvers.OneMustImagineTheBeaverBusy;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;
import ch.thoenluk.ut.UtStrings;

import java.util.Map;
import java.util.stream.IntStream;

@Day(2)
@InputFormat(InputParser.AS_IS)
public class CandyLandinator implements ChristmasSaver<String> {
    private final Map<Integer, Integer> POSITION_IN_CYCLE = Map.ofEntries(
            Map.entry((int) 'r', 0),
            Map.entry((int) 'o', 1),
            Map.entry((int) 'y', 2),
            Map.entry((int) 'g', 3),
            Map.entry((int) 'b', 4),
            Map.entry((int) 'v', 5)
    );

    @Override
    public String saveChristmas(String input) {
        final int[] cyclePositions = cleanUpInput(input)
                .toArray();
        return doTheThing(cyclePositions);
    }

    @Override
    public String saveChristmasAgain(String input) {
        final int[] cyclePositions = cleanUpInput(input)
                .boxed()
                .sorted(CandyLandinator::zerosFirstThenReversed)
                .mapToInt(i -> i)
                .toArray();
        return doTheThing(cyclePositions);
    }

    private IntStream cleanUpInput(final String input) {
        return input.replaceAll(UtStrings.WHITE_SPACE_REGEX, "")
                .chars()
                .map(POSITION_IN_CYCLE::get);
    }

    private String doTheThing(int[] cyclePositions) {
        int distance = move(POSITION_IN_CYCLE.get((int) 'r'), cyclePositions[0]);
        for (int i = 1; i < cyclePositions.length; i++) {
            final int position = cyclePositions[i - 1];
            final int target = cyclePositions[i];
            distance += move(position, target);
        }
        return Integer.toString(distance);
    }

    private static int move(int position, int target) {
        final int travelled = target - position;
        return travelled > 0 ? travelled : travelled + 6;
    }

    private static int zerosFirstThenReversed(final int first, final int second) {
        if (first == 0) {
            return -1;
        }
        if (second == 0) {
            return 1;
        }
        return second - first;
    }
}
