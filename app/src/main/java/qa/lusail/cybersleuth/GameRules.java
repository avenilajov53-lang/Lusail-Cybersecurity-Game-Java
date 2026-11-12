package qa.lusail.cybersleuth;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Pure-Java game rules: easy to review, test and explain in a university demo. */
public final class GameRules {
    private GameRules() { }

    public static boolean phishingCorrect(Set<Integer> selected) {
        return selected != null && selected.size() == 3
                && selected.contains(0) && selected.contains(1) && selected.contains(2);
    }
    public static boolean assistantCorrect(Set<Integer> selected) {
        return selected != null && selected.size() == 2
                && selected.contains(1) && selected.contains(2);
    }
    /** Applies a Caesar shift; negative values decrypt backwards in the alphabet. */
    public static String caesar(String input, int shift) {
        if (input == null) return "";
        StringBuilder out = new StringBuilder();
        for (char current : input.toUpperCase(Locale.US).toCharArray()) {
            if (current >= 'A' && current <= 'Z') {
                int pos = current - 'A';
                out.append((char) ('A' + ((pos + (shift % 26) + 26) % 26)));
            } else out.append(current);
        }
        return out.toString();
    }
    public static boolean cipherCorrect(String candidate) {
        if (candidate == null) return false;
        return candidate.trim().toUpperCase(Locale.US).replace(" ", "")
                .equals(caesar("ODE-4", -3));
    }
    public static boolean responseCorrect(String server, List<String> actions, String[] expected) {
        return "LAB-4".equals(server) && actions != null && actions.equals(Arrays.asList(expected));
    }
    public static int stagePoints(int mistakes) {
        return Math.max(0, 25 - Math.max(0, mistakes) * 5);
    }
}
