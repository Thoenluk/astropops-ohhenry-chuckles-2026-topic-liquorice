package ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills.instruction;

import ch.thoenluk.ut.Position;

public class MidwayInstruction extends Instruction {
    private final String firstReferenceLabel;
    private final String secondReferenceLabel;

    static MidwayInstruction fromDescription(final String[] parts) {
        return new MidwayInstruction(parts[0], parts[3], parts[5]);
    }

    private MidwayInstruction(final String label, final String firstReferenceLabel, final String secondReferenceLabel) {
        super(label);
        this.firstReferenceLabel = firstReferenceLabel;
        this.secondReferenceLabel = secondReferenceLabel;
    }

    @Override
    protected Position resolvePosition() {
        final Position firstReference = NETWORK.get().get(firstReferenceLabel).locate();
        final Position secondReference = NETWORK.get().get(secondReferenceLabel).locate();
        return firstReference.goHalfwayTo(secondReference);
    }
}
