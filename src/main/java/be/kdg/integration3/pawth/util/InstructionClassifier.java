package be.kdg.integration3.pawth.util;

import java.util.Set;

public class InstructionClassifier {

    private static final Set<String> ROAD_KEYWORDS = Set.of(
        "depart", "arrive", "straat", "vest", "weg", "laan",
        "road", "street", "avenue", "residential"
    );

    private InstructionClassifier() {
    }

    /**
     * Determines if an instruction indicates a road/street surface.
     *
     * @param instruction The navigation instruction text
     * @return true if the instruction indicates a road surface, false otherwise
     */
    public static boolean isRoadInstruction(String instruction) {
        if (instruction == null) {
            return false;
        }

        String lower = instruction.toLowerCase();
        return ROAD_KEYWORDS.stream().anyMatch(lower::contains);
    }

    /**
     * Determines if an instruction indicates a park/trail surface.
     * This is the inverse of isRoadInstruction - anything not classified as road is park.
     *
     * @param instruction The navigation instruction text
     * @return true if the instruction indicates a park/trail surface, false otherwise
     */
    public static boolean isParkInstruction(String instruction) {
        return !isRoadInstruction(instruction);
    }
}
