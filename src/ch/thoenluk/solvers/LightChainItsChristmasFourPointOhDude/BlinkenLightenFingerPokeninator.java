package ch.thoenluk.solvers.LightChainItsChristmasFourPointOhDude;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;
import ch.thoenluk.ut.Position;
import ch.thoenluk.ut.UtParsing;

import java.util.*;
import java.util.stream.Stream;

@Day(6)
@InputFormat(InputParser.STREAMED_LINES)
public class BlinkenLightenFingerPokeninator implements ChristmasSaver<Stream<String>> {
    private static final ScopedValue<Map<Integer, BlinkenLighten>> NETWORK = ScopedValue.newInstance();

    @Override
    public String saveChristmas(Stream<String> input) {
        return ScopedValue.where(NETWORK, new HashMap<>()).call(() -> doTheThing(input));
    }

    @Override
    public String saveChristmasAgain(Stream<String> input) {
        return ScopedValue.where(NETWORK, new HashMap<>()).call(() -> doTheOtherThing(input));
    }

    private String doTheThing(final Stream<String> input) {
        final List<BlinkenLighten> corners = buildNetworkAndLocateCorners(input);
        final BlinkenLighten topLeft = corners.getFirst();
        final Map<BlinkenLighten, Integer> distancesFromTopLeft = topLeft.mapDistances();
        final List<BlinkenLighten> cornersByDistanceFromTopLeft = corners.stream()
                .sorted(Comparator.comparing(distancesFromTopLeft::get))
                .toList();
        final BlinkenLighten topRight = cornersByDistanceFromTopLeft.get(1);
        final BlinkenLighten bottomRight = cornersByDistanceFromTopLeft.getLast();
        final Map<BlinkenLighten, Integer> distancesFromTopRight = topRight.mapDistances();
        final Map<BlinkenLighten, Integer> distancesFromBottomRight = bottomRight.mapDistances();
        // The idea being: Two opposite corners have a list of lights that are equidistant from them, that is, the diagonal
        // line between them. Two adjacent corners also have such a list, the straight line through the middle between them.
        // The middle must be equidistant from three corners at the same time.
        final BlinkenLighten middle = distancesFromTopLeft.entrySet().stream()
                .filter(entry -> Objects.equals(distancesFromTopRight.get(entry.getKey()), entry.getValue()))
                .filter(entry -> Objects.equals(distancesFromBottomRight.get(entry.getKey()), entry.getValue()))
                .findFirst()
                .map(Map.Entry::getKey)
                .orElseThrow();
        return Integer.toString(middle.id());
    }

    private static List<BlinkenLighten> buildNetworkAndLocateCorners(Stream<String> input) {
        input.forEach(BlinkenLighten::addToNetwork);
        return NETWORK.get().values().stream()
                .filter(light -> light.connectedLights().size() == 2)
                .toList();
    }

    /*
        Well at this point, "TL has a meltdown about a challenge that lies by omission about very important details and
        whose example requires running an entirely different algorithm than the full input" is as much a Christmas tradition
        as the tree and cookies.

        This challenge was so. So. Close. There are many ways of going about orienting the grid. What I imagine you did
        was to use the distances from the three points to establish each light's x and y directional offsets from those
        points. Works, but requires orienting the entire grid, and it's quite messy as how to interpret each distance changes
        depending on where a point actually is.

        Another method is what I'd call knitting the grid. Set an arbitrary corner as top left and one of its closer corners
        as top right as shown here. Among topLeft's two neighbours, the one that is closer to topRight must be x=1,y=0.
        The one that is further must be x=0, y=1. You can then repeat this in many different styles of recursion, knitting
        coordinates either one row at a time, two rows, or diagonally for each light with distance n from topLeft. Better,
        but still requires traversing the entire grid.

        My approach, if I may feel so clever, skips all of that. For y=0, with topLeft being x=0,y=0 and topRight x=n,y=0,
        for each point, its distance from topLeft plus its distance from topRight must equal n. In other words, the distance
        from the left and right edges combined equal the width of the grid.

        This means if the combined distance from a point is greater than n, any leftover expresses the y coordinate. This
        distance is twice the y coordinate as we combine the distance from both top corners. We can further find the x
        coordinate by subtracting the y coordinate from its distance from topLeft. Thus do we find the formulae in locateLight().

        This gives us an O(1) way to locate any light we want in our arbitrary rotated and flipped coordinates. Then we
        need only work out how to rotate the points that 1 is at 47,30. Apply the same operations to 2026 and we are done.

        So all of that is cute, and feels good, and is not in fact the accursed beacons challenge again. Why I hate the
        challenge: You cannot simply locate 1 at 47,30. You need an arbitrary offset for the entire grid such that its
        top left corner is not at 0,0. Okay fine, beacons taught us to look at offsets instead. Reorient such that the
        offset between 1 and 2 is equal to the offset between 47,30 and 29,59, being x=-18,y=29. Then don't forget to
        calculate and re-apply the arbitrary offset to 2026.

        This detail hides in the text, for it repeatedly explains how to orient the grid, but never that it must also be
        repositioned. And why would you think of it? After all, *it only speaks of flipping and rotating the grid to orient
        it properly.* A word that means, as per Merriam-Webster, to set or arrange in any determinate position especially
        in relation to the points of the compass. Location is not important, only direction.

        The only hints that position must be considered are, well, the coordinates that are larger than the grid (but you
        would have no real way of knowing they ARE for the full input, sight unseen and all that) and the single word
        positioned at the end of the description, immediately before the important and bolded question.

        I think I've made my point the description sucks. This would be bad, but a test would at least help you avoid wrong
        guesses. I'm sorry to anyone who needs to be told this: In our profession, there is no guessing. There is no
        "good enough". There is "Correct and I can prove it with certainty" or "I don't know and will not give an answer."
        The latter must be accepted, for you cannot always give the former. But, when you give "Wrong and I do not realise it",
        if you're lucky, you have created ten times the work for others around you. A time will come when your confidently
        wrong answer costs people their situation or their life entirely, for they entrusted it in you as the expert.

        In other words, a challenge whose test example does not run on the EXACT same algorithm, unmodified input and all,
        as the production code, is no challenge at all. It is untestable code. It is a canned apology letter waiting to
        be sent to a widow.
     */
    private String doTheOtherThing(final Stream<String> input) {
        final List<BlinkenLighten> corners = buildNetworkAndLocateCorners(input);
        final BlinkenLighten topLeft = corners.getFirst();
        final Map<BlinkenLighten, Integer> distancesFromTopLeft = topLeft.mapDistances();
        final BlinkenLighten topRight = corners.stream()
                .sorted(Comparator.comparing(distancesFromTopLeft::get))
                .skip(1)
                .findFirst()
                .orElseThrow();
        final Map<BlinkenLighten, Integer> distancesFromTopRight = topRight.mapDistances();
        final int width = distancesFromTopLeft.get(topRight);
        final Position believedOnePosition = locateLight(1, width, distancesFromTopLeft, distancesFromTopRight);
        final Position believedTwoPosition = locateLight(2, width, distancesFromTopLeft, distancesFromTopRight);
        final Reorientation reorientation = findReorientation(believedOnePosition, believedTwoPosition, width);
        final Position targetPosition = findTargetPosition(width, distancesFromTopLeft, distancesFromTopRight, reorientation);
        return String.format("%d,%d", targetPosition.x(), targetPosition.y());
    }

    private Reorientation findReorientation(final Position believedOnePosition, final Position believedTwoPosition, final int width) {
        final Position correctOffset = new Position(29, -18); // Flipped because I use the superior y,x order.
        final Position correctOnePosition = new Position(30, 47);
        Position orientedOnePosition = believedOnePosition;
        Position orientedTwoPosition = believedTwoPosition;
        for (int rotations = 0; rotations <= 3; rotations++) {
            for (int flipState = 0; flipState < 2; flipState++) {
                final Position offset = orientedOnePosition.getOffsetTo(orientedTwoPosition);
                if (offset.equals(correctOffset)) {
                    return new Reorientation(rotations, flipState == 1, orientedOnePosition.getOffsetTo(correctOnePosition));
                }
                orientedOnePosition = orientedOnePosition.flipAlongYAxis(width);
                orientedTwoPosition = orientedTwoPosition.flipAlongYAxis(width);
            }
            orientedOnePosition = orientedOnePosition.turnRight(width);
            orientedTwoPosition = orientedTwoPosition.turnRight(width);
        }
        throw new IllegalStateException("Could not reorient?");
    }

    private Position findTargetPosition(int width, Map<BlinkenLighten, Integer> distancesFromTopLeft, Map<BlinkenLighten, Integer> distancesFromTopRight, Reorientation reorientation) {
        Position targetPosition = locateLight(2026, width, distancesFromTopLeft, distancesFromTopRight);
        for (int rotation = 0; rotation < reorientation.rotations(); rotation++) {
            targetPosition = targetPosition.turnRight(width);
        }
        if (reorientation.flipped()) {
            targetPosition = targetPosition.flipAlongYAxis(width);
        }
        return targetPosition.offsetBy(reorientation.extraOffsetHiddenInTextRuiningAnOtherwiseExcellentChallenge());
    }

    private Position locateLight(
            final int id,
            final int width,
            final Map<BlinkenLighten, Integer> distancesFromTopLeft,
            final Map<BlinkenLighten, Integer> distancesFromTopRight
    ) {
        final BlinkenLighten light = BlinkenLighten.findBlinkenLighten(id);
        final int totalDistance = distancesFromTopLeft.get(light) + distancesFromTopRight.get(light);
        final int y = (totalDistance - width) / 2;
        final int x = distancesFromTopLeft.get(light) - y;
        return new Position(y, x);
    }

    private record Reorientation(int rotations, boolean flipped, Position extraOffsetHiddenInTextRuiningAnOtherwiseExcellentChallenge) {
    }

    private record BlinkenLighten(int id, List<BlinkenLighten> connectedLights) {
        public static void addToNetwork(final String description) {
            final String[] parts = description.split("-");
            final int id = UtParsing.cachedParseInt(parts[0]);
            final BlinkenLighten light = findBlinkenLighten(id);
            final List<Integer> connections = Arrays.stream(parts[1].split(","))
                    .map(UtParsing::cachedParseInt)
                    .toList();
            for (final int otherId : connections) {
                final BlinkenLighten other = findBlinkenLighten(otherId);
                light.connectTo(other);
                other.connectTo(light);
            }
        }

        public static BlinkenLighten findBlinkenLighten(final int id) {
            return NETWORK.get().computeIfAbsent(id, BlinkenLighten::new);
        }

        private BlinkenLighten(final int id) {
            this(id, new LinkedList<>());
        }

        public Map<BlinkenLighten, Integer> mapDistances() {
            final Map<BlinkenLighten, Integer> distances = new HashMap<>();
            distances.put(this, 0);
            Set<BlinkenLighten> lightsToExplore = Set.of(this);
            Set<BlinkenLighten> lightsToExploreNextCycle;
            int distance = 0;
            while (!lightsToExplore.isEmpty()) {
                lightsToExploreNextCycle = new HashSet<>();
                distance++;
                for (final BlinkenLighten next : lightsToExplore) {
                    for (final BlinkenLighten neighbour : next.connectedLights) {
                        if (!distances.containsKey(neighbour)) {
                            distances.put(neighbour, distance);
                            lightsToExploreNextCycle.add(neighbour);
                        }
                    }
                }
                lightsToExplore = lightsToExploreNextCycle;
            }
            return distances;
        }

        private void connectTo(final BlinkenLighten other) {
            connectedLights.add(other);
        }

        @Override
        public int hashCode() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof BlinkenLighten that)) return false;
            return id() == that.id();
        }

        @Override
        public String toString() {
            return "BlinkenLighten{" +
                    "id=" + id +
                    '}';
        }
    }
}
