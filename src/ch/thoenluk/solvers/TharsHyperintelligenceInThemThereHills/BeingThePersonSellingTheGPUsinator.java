package ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills;

import ch.thoenluk.ChristmasSaver;
import ch.thoenluk.Day;
import ch.thoenluk.InputFormat;
import ch.thoenluk.InputParser;
import ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills.instruction.Instruction;
import ch.thoenluk.ut.Position;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills.instruction.Instruction.NETWORK;

@Day(7)
@InputFormat(InputParser.STREAMED_LINES)
public class BeingThePersonSellingTheGPUsinator implements ChristmasSaver<Stream<String>> {
    @Override
    public String saveChristmas(final Stream<String> input) {
        final Map<String, Instruction> network = input.map(Instruction::fromDescription)
                .collect(Collectors.toMap(
                        Instruction::getLabel,
                        Function.identity(),
                        (first, _) -> first)
                );
        return ScopedValue.where(NETWORK, network).call(() -> getShovel(network));
    }

    @Override
    public String saveChristmasAgain(final Stream<String> input) {
        return """
                No.
                
                I will not solve a puzzle that does not respect me.
                
                The conceit of the puzzle is not too difficult. X references RWGT, but RWGT is never specified!
                
                Which means the issue goes back to the analyst and is not worked on until the specification obeys contract.
                
                Well, in this case, the puzzle could be interesting. We do know there is another node, WF, which is between
                RWGT and some other node. WF is unspecified in the same way, requiring us to chase down ANOTHER node that
                is between WF and something else. If I know that's what I have to do, I can make it happen in microseconds.
                
                You'll note the description of this second challenge is seven entire sentences long. At no point, anywhere,
                is it so much as implied that a node would have no line of specification and require tracing backwards from
                other nodes that reference it. You will only discover this when your solver errors out because the node
                was not given. You will then have to read the input file manually and discover the issue, and what you are
                intended to do about it.
                
                I will state as many times as I must: We program against unknown but valid input. The specification is the
                only knowledge we have of the input. Any additional required knowledge means the specification is incomplete
                and must be amended. This specification is not workable.
                
                I think it also a delicious detail that goes unmentioned that we have duplicate instructions for the same
                node. Simply disregarding all but the first instruction works for the first challenge (I am assuming those
                instructions are never called to find the SHOVEL), but again, spec!
                """;
    }

    // IntelliJ recommended this name. We don't deserve this program, we really don't.
    private static String getShovel(final Map<String, Instruction> network) {
        final Position position = network.get("SHOVEL").locate();
        return String.format("%d,%d", position.x(), position.y());
    }
}
