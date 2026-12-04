package ch.thoenluk.solvers.TodoWriteWittyPackageName;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;
import ch.thoenluk.ut.Position;
import ch.thoenluk.ut.UtCollections;
import ch.thoenluk.ut.UtMath;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.lang.Math.max;

@Day(3)
@InputFormat(InputParser.MULTILINE_POSITION_CHARACTER_MAP)
public class ForestFengshuinator implements ChristmasSaver<Map<Position, Character>> {
    @Override
    public String saveChristmas(Map<Position, Character> input) {
        final Set<Position> treePositions = disregardGround(input);
        final int gridSize = treePositions.stream().mapToInt(Position::x).max().orElseThrow();
        return UtMath.restOfTheLongOwl(treePositions.stream()
                .mapToLong(topLeft -> countSquaresWithTopLeft(topLeft, treePositions, gridSize))
        );
    }

    @Override
    public String saveChristmasAgain(Map<Position, Character> input) {
        final Set<Position> treePositions = disregardGround(input);
        return UtMath.restOfTheLongOwl(treePositions.stream()
                .mapToLong(topLeft -> countRotatedSquares(topLeft, treePositions)));
    }

    private long countSquaresWithTopLeft(final Position topLeft, final Set<Position> treePositions, final int gridSize) {
        final int closerCoordinateToEdge = max(topLeft.y(), topLeft.x());
        return IntStream.rangeClosed(1, gridSize - closerCoordinateToEdge)
                .filter(otherCoordinate -> hasTreesInOtherCorners(otherCoordinate, topLeft, treePositions))
                .count();
    }

    private boolean hasTreesInOtherCorners(final int otherCoordinate, final Position topLeft, final Set<Position> treePositions) {
        return treePositions.contains(new Position(topLeft.y(), topLeft.x() + otherCoordinate))
                && treePositions.contains(new Position(topLeft.y() + otherCoordinate, topLeft.x()))
                && treePositions.contains(new Position(topLeft.y() + otherCoordinate, topLeft.x() + otherCoordinate));
    }

    private Set<Position> disregardGround(final Map<Position, Character> input) {
        return UtCollections.findPositionsWithValueInMap(input, '#').collect(Collectors.toSet());
    }

    private long countRotatedSquares(final Position topLeft, final Set<Position> treePositions) {
        return treePositions.stream()
                .filter(other -> isDownRightish(topLeft, other))
                .filter(rightwards -> hasSquareAroundTopCorners(topLeft, rightwards, treePositions))
                .count();
    }

    private boolean hasSquareAroundTopCorners(final Position topLeft, final Position rightwards, final Set<Position> treePositions) {
        final Position offset = topLeft.getOffsetTo(rightwards);
        final Position offsetToOtherCorners = new Position(offset.x(), -offset.y());
        return treePositions.contains(topLeft.offsetBy(offsetToOtherCorners))
                && treePositions.contains(rightwards.offsetBy(offsetToOtherCorners));
    }

    // To avoid counting the same square twice, we want to only start from the top left corner.
    // x must be strictly greater. Else, in a grid-aligned square, we'd count it again from the top right corner (to bottom right).
    // Likewise, however, y must be greater or equal, else we'd miss a grid-aligned square
    // You can swap x and y if you like. One must be greater, the other must be greater or equal, is the idea.
    private static boolean isDownRightish(final Position origin, final Position other) {
        return origin.x() < other.x() && origin.y() <= other.y();
    }
}
