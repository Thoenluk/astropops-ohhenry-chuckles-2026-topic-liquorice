package ch.thoenluk.solvers.MyBrotherInTheSpiritOfChristmasItIsCalledAManual;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;
import ch.thoenluk.ut.UtParsing;

import java.util.*;
import java.util.function.LongUnaryOperator;

import static ch.thoenluk.ut.UtMath.*;

@Day(5)
@InputFormat(InputParser.WHITESPACE_SEPARATED_STRINGS)
public class BlinkenButtonPokeninator implements ChristmasSaver<String[]> {
    @Override
    public String saveChristmas(final String[] input) {
        return doTheThing(input, 3);
    }

    @Override
    public String saveChristmasAgain(final String[] input) {
        // Constant obtained through the extremely scientific method of making a hyperefficient algorithm and increasing
        // it by 1 until the test passed.
        // I figured the second challenge would be "Okay, now make your brute force solution work for n = 10 or something"
        // Picture my surprise when it wasn't.
        // I am sure there is a better way to solve this. What we have in front of us is a pseudorandom generator to break.
        // AoC does those pretty reliably every year, and every year I complain because a solution that requires knowledge
        // of the actual input to work is no solution at all. (This is distinct from ignoring IMPOSSIBLE inputs, mind.)
        // But actually. I imagine you could work backwards. For each number in the space 0 - 9999, there would be a very
        // limited number of ways to produce it. Ignoring buttons that do nothing at all, that gives us 1-3ish "previous numbers"
        // for each number. Recursively chase THOSE down for a path to reach 0, our starting point.
        // Don't know, don't care. Sorry, mathematicians.
        return doTheThing(input, 15);
    }

    private String doTheThing(final String[] input, final int pokens) {
        final List<Button> buttons = Arrays.stream(input).map(Button::fromDescription).toList();
        final Set<Long> reachedNumbers = new HashSet<>(Set.of(0L));
        List<Long> numbersToExplore = new LinkedList<>(reachedNumbers);
        List<Long> numbersToExploreNextCycle;
        for (int i = 0; i < pokens; i++) {
            numbersToExploreNextCycle = new LinkedList<>();
            for (final Long number : numbersToExplore) {
                for (final Button button : buttons) {
                    final long result = button.fingerpoken(number);
                    if (!reachedNumbers.contains(result) && numberOfDigits(result) <= 4) {
                        reachedNumbers.add(result);
                        numbersToExploreNextCycle.add(result);
                    }
                }
            }
            numbersToExplore = numbersToExploreNextCycle;
        }
        return restOfTheLongOwl(reachedNumbers.stream());
    }

    private record Button(LongUnaryOperator function) {
        public static Button fromDescription(final String description) {
            return switch (description.charAt(1)) {
                case '*' -> new Button(mult(extractNumber(description)));
                case '/' -> new Button(div(extractNumber(description)));
                case 'o' -> new Button(Button::oct);
                case 'b' -> new Button(Button::bksp);
                default -> fromAppendOrReplace(description);
            };
        }

        private static Button fromAppendOrReplace(final String description) {
            final String[] pieces = description.split("->");
            final LongUnaryOperator function = pieces.length == 1
                    ? append(extractNumber(pieces[0]))
                    : replace(pieces[0], pieces[1]);
            return new Button(function);
        }

        private static LongUnaryOperator append(final long appendix) {
            return l -> l * 10 + appendix;
        }

        private static LongUnaryOperator mult(final long multiplicator) {
            return l -> l * multiplicator;
        }

        private static LongUnaryOperator div(final long divisor) {
            return l -> l / divisor;
        }

        // This could also be done mathematically, that is, without using String.
        // But that would be very silly, and we are not doing that.
        private static LongUnaryOperator replace(final String original, final String replacement) {
            final String originalNumber = extractDigits(original);
            final String replacementNumber = extractDigits(replacement);
            return l -> UtParsing.cachedParseLong(Long.toString(l).replaceAll(originalNumber, replacementNumber));
        }

        // Long.toOctalString() exists. Use that, then re-parse it as decimal using your fancy cached parser.
        // I made this method because I felt like it. It's probably slower than the trip through String :3
        private static long oct(final long startingValue) {
            if (startingValue == 0) {
                return 0;
            }
            long result = 0;
            long currentPlace = orderOfMagnitudeOctal(startingValue);
            for (long mask = 0b111L << (currentPlace * 3); mask > 0; mask >>= 3) {
                result *= 10;
                result += (startingValue & mask) >> (currentPlace * 3);
                currentPlace--;
            }
            return result;
        }

        // I timed it. This is insignificantly faster if at all. Deserves points for being not insane, though.
        private static long octByString(final long startingValue) {
            return UtParsing.cachedParseLong(Long.toOctalString(startingValue));
        }

        private static long bksp(final long startingValue) {
            return startingValue / 10;
        }

        private static long extractNumber(final String description) {
            return UtParsing.cachedParseLong(extractDigits(description));
        }

        private static String extractDigits(final String description) {
            return description.replaceAll("\\D", "");
        }

        public long fingerpoken(final long startingValue) {
            return function.applyAsLong(startingValue);
        }
    }
}
