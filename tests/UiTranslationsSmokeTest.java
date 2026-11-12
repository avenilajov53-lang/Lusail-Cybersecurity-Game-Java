import qa.lusail.cybersleuth.UiTranslations;

public class UiTranslationsSmokeTest {
    private static int passed = 0;
    private static void test(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        passed++;
    }
    public static void main(String[] args) {
        test(UiTranslations.allArabic().size() >= 150, "Complete language dictionary");
        test("فخ التصيّد الاحتيالي".equals(UiTranslations.ar("Phishing Trap")), "Level 1 translated");
        test("المساعد الذكي المزيف".equals(UiTranslations.ar("AI Imposter")), "Level 2 translated");
        test("فك الشفرة".equals(UiTranslations.ar("Crack the Code")), "Level 3 translated");
        test("إيقاف المخترق".equals(UiTranslations.ar("Stop the Hacker")), "Level 4 translated");
        test("عزل الخادم عن الشبكة".equals(UiTranslations.ar("Isolate the server from the network")), "Order label translated");
        test("ODE-4".equals(UiTranslations.ar("ODE-4")), "Cipher remains unchanged");
        test("LAB-4".equals(UiTranslations.ar("LAB-4")), "Server ID remains unchanged");
        test("10.10.5.89".equals(UiTranslations.ar("10.10.5.89")), "IP remains unchanged");
        test("اسم غير معروف".equals(UiTranslations.ar("اسم غير معروف")), "Arabic names unchanged");
        System.out.println("PASS: " + passed + " bilingual text checks");
    }
}
