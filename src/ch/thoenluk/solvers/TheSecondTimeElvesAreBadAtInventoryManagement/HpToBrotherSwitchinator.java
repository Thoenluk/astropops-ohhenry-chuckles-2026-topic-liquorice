package ch.thoenluk.solvers.TheSecondTimeElvesAreBadAtInventoryManagement;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;

import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static ch.thoenluk.ut.UtMath.restOfTheOwl;

@Day(4)
@InputFormat(InputParser.STREAMED_LINES)
public class HpToBrotherSwitchinator implements ChristmasSaver<Stream<String>> {
    @Override
    public String saveChristmas(final Stream<String> input) {
        return restOfTheOwl(input.mapToInt(this::findLeastInstructionsToPrint));
    }

    @Override
    public String saveChristmasAgain(Stream<String> input) {
        return Integer.toString(findLeastInstructionsToPrint(input.collect(Collectors.joining())));
    }

    private int findLeastInstructionsToPrint(final String barcode) {
        final char[] chars = barcode.toCharArray();
        return IntStream.rangeClosed(1, barcode.length())
                .filter(instructions -> canPrintBarcodeWithInstructionCount(chars, instructions))
                .findFirst()
                .orElseThrow();
    }

    // Me: I shouldn't do it. It's not the enterprise way.
    // Also me: Nest two IntStreams, it'll be funny lmao.
    private boolean canPrintBarcodeWithInstructionCount(final char[] chars, final int instructionCount) {
        return IntStream.range(0, instructionCount).allMatch(start -> canPrintAllDigitsWithSingleInstruction(chars, instructionCount, start));
    }

    // In the interest of performance, this method became a little ugly. (Trust me, I THOUGHT about making another IntStream.)
    // The idea is this: For an instructionCount of n, check every nth digit of the barcode. Ignore all illegible digits.
    // The first legible digit sets what that digit of the instruction must be. If another legible digit later on conflicts
    // with that instruction, the barcode can't be produced with this number of instructions. Call this method again for
    // digits k*n + 1, k*n + 2, etc.
    // I first visualised this method with a Set of Characters that the instruction must be. But that's ugly overhead when
    // we already know it ain't happening the first time we have a conflict. That version would be fewer lines, but more execution time.
    private boolean canPrintAllDigitsWithSingleInstruction(final char[] chars, final int instructionCount, final int start) {
        char requiredDigit = '?';
        for (int digit = start; digit < chars.length; digit += instructionCount) {
            final char nextDigit = chars[digit];
            if (nextDigit == '?') {
                continue;
            }
            if (requiredDigit == '?') {
                requiredDigit = nextDigit;
            }
            if (requiredDigit != nextDigit) {
                return false;
            }
        }
        return true;
    }
}
