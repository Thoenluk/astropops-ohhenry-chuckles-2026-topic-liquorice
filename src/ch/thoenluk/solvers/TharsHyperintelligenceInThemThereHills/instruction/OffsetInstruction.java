package ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills.instruction;

import ch.thoenluk.ut.Position;

public class OffsetInstruction extends Instruction {
    private final String offsetDescription;
    private final String referenceLabel;

    static OffsetInstruction fromDescription(final String[] parts) {
        return new OffsetInstruction(parts[0], parts[2], parts[4]);
    }

    private OffsetInstruction(final String label, final String offsetDescription, final String referenceLabel) {
        super(label);
        this.offsetDescription = offsetDescription;
        this.referenceLabel = referenceLabel;
    }

    @Override
    protected Position resolvePosition() {
        final Position reference = NETWORK.get().get(referenceLabel).locate();
        return reference.offsetBy(Position.fromString(offsetDescription));
    }
}
