package ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills.instruction;

import ch.thoenluk.ut.Position;

public class DirectInstruction extends Instruction {
    final String positionDescription;

    static DirectInstruction fromDescription(final String[] parts) {
        return new DirectInstruction(parts[0], parts[3]);
    }

    private DirectInstruction(final String label, final String positionDescription) {
        super(label);
        this.positionDescription = positionDescription;
    }

    @Override
    protected Position resolvePosition() {
        return Position.fromString(positionDescription);
    }
}
