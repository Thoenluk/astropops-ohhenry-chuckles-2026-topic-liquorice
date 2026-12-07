package ch.thoenluk.solvers.TharsHyperintelligenceInThemThereHills.instruction;

import ch.thoenluk.ut.Position;

import java.util.Map;

public abstract class Instruction {
    public static final ScopedValue<Map<String, Instruction>> NETWORK = ScopedValue.newInstance();

    private final String label;
    private final StableValue<Position> position = StableValue.of();

    public static Instruction fromDescription(final String description) {
        final String[] parts = description.split(" ");
        return switch (parts.length) {
            case 4 -> DirectInstruction.fromDescription(parts);
            case 5 -> OffsetInstruction.fromDescription(parts);
            case 6 -> MidwayInstruction.fromDescription(parts);
            default -> throw new IllegalArgumentException(description);
        };
    }

    Instruction(final String label) {
        this.label = label;
    }

    public Position locate() {
        return position.orElseSet(this::resolvePosition);
    }

    protected abstract Position resolvePosition();

    public String getLabel() {
        return label;
    }
}
