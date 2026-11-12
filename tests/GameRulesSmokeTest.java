import qa.lusail.cybersleuth.GameRules;
import java.util.Arrays;
import java.util.HashSet;

public class GameRulesSmokeTest {
    private static int passed = 0;
    private static void test(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        passed++;
    }
    public static void main(String[] args) {
        test(GameRules.phishingCorrect(new HashSet<>(Arrays.asList(0,1,2))),"phishing correct");
        test(!GameRules.phishingCorrect(new HashSet<>(Arrays.asList(0,1,3))),"phishing wrong");
        test(!GameRules.phishingCorrect(new HashSet<>(Arrays.asList(0,1,2,3))),"phishing too many");
        test(GameRules.assistantCorrect(new HashSet<>(Arrays.asList(1,2))),"assistant correct");
        test(!GameRules.assistantCorrect(new HashSet<>(Arrays.asList(0,1))),"assistant wrong");
        test("LAB-4".equals(GameRules.caesar("ODE-4",-3)),"Caesar ODE-4 -> LAB-4");
        test("ODE-4".equals(GameRules.caesar("LAB-4",3)),"Caesar inverse");
        test(GameRules.cipherCorrect(" lab-4 "),"code case and spaces");
        test(!GameRules.cipherCorrect("LAB-5"),"code incorrect");
        String[] expected={"Isolate the server from the network",
            "Block the attacker's IP address","Run a security scan",
            "Restore the system from a backup"};
        test(GameRules.responseCorrect("LAB-4",Arrays.asList(expected),expected),"correct security response");
        test(!GameRules.responseCorrect("LIB-1",Arrays.asList(expected),expected),"incorrect server");
        test(!GameRules.responseCorrect("LAB-4",Arrays.asList(expected[1],expected[0],expected[2],expected[3]),expected),"incorrect order");
        test(GameRules.stagePoints(0)==25,"full score");
        test(GameRules.stagePoints(2)==15,"penalty");
        test(GameRules.stagePoints(10)==0,"score floor");
        System.out.println("PASS: " + passed + " game rule checks");
    }
}
