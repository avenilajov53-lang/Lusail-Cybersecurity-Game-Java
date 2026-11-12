package qa.lusail.cybersleuth;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * English/Arabic text for the complete, offline Java game.
 * Internal answer IDs, database records, IPs, links and cipher values stay unchanged.
 */
public final class UiTranslations {
    private static final Map<String, String> AR;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        // Global chrome and shared controls
        add(m, "LU CYBER DEFENSE   •   EDUCATIONAL GAME", "حماية جامعة لوسيل الرقمية • لعبة تعليمية");
        add(m, "◈  LUSAIL UNIVERSITY", "◈  جامعة لوسيل");
        add(m, "LEVEL", "المستوى");
        add(m, "CYBER GAME", "لعبة الأمن السيبراني");
        add(m, "◉  INVESTIGATION IN PROGRESS", "◉  التحقيق جارٍ");
        add(m, "CONTINUE  →", "متابعة ←");
        add(m, "← BACK TO HOME", "العودة للرئيسية ←");
        add(m, "START INVESTIGATION  →", "ابدأ التحقيق ←");
        add(m, "VIEW LEADERBOARD", "عرض لوحة المتصدرين");
        add(m, "SUBMIT ANSWER  →", "إرسال الإجابة ←");
        add(m, "Correct!", "إجابة صحيحة!");
        add(m, "Not quite — investigate again", "الإجابة غير صحيحة — حاول مجددًا");
        add(m, "Each incorrect submission reduces the available points for this level by 5.", "كل محاولة خاطئة تقلّل النقاط المتاحة لهذا المستوى بمقدار 5 نقاط.");
        add(m, "TRY AGAIN", "حاول مجددًا");
        add(m, "Leave the investigation?", "هل تريد مغادرة التحقيق؟");
        add(m, "You can continue your current mission when you reopen the app. Return to the main menu now?", "يمكنك استكمال مهمتك عند فتح اللعبة مجددًا. هل تريد العودة إلى القائمة الرئيسية الآن؟");
        add(m, "KEEP PLAYING", "متابعة اللعب");
        add(m, "MAIN MENU", "القائمة الرئيسية");
        add(m, "⌂  MAIN MENU", "⌂  القائمة الرئيسية");
        // Splash (screen 1)
        add(m, "LUSAIL UNIVERSITY  ×  CYBERSECURITY", "جامعة لوسيل × الأمن السيبراني");
        add(m, "WHO HACKED", "من اخترق");
        add(m, "THE CAMPUS?", "الحرم الجامعي؟");
        add(m, "A CYBERSECURITY INVESTIGATION GAME", "لعبة تحقيق في الأمن السيبراني");
        add(m, "Four missions. One compromised campus.\nCan you trace the attack before it's too late?", "أربع مهام، وحرم جامعي يتعرض للاختراق.\nهل تستطيع تتبّع الهجوم قبل فوات الأوان؟");
        add(m, "OFFLINE  •  JAVA  •  4 INTERACTIVE LEVELS", "بدون إنترنت • جافا • 4 مستويات تفاعلية");
        // Screen 2
        add(m, "PLAYER PROFILE / 01", "ملف اللاعب / 01");
        add(m, "Enter your name", "أدخل اسمك");
        add(m, "Your name will appear in the final result and leaderboard.", "سيظهر اسمك في النتيجة النهائية ولوحة المتصدرين.");
        add(m, "INVESTIGATOR ID", "هوية المحقق");
        add(m, "Choose a player name to begin the investigation.", "اختر اسم اللاعب لبدء التحقيق.");
        add(m, "e.g. Fatima", "مثال: فاطمة");
        add(m, "Please enter at least 2 characters", "أدخل حرفين على الأقل");
        // Screen 3
        add(m, "INCOMING SECURITY ALERT", "تنبيه أمني وارد");
        add(m, "Mission brief", "ملخص المهمة");
        add(m, "Investigate the breach before university data is exposed.", "حقّق في الاختراق قبل تسريب بيانات الجامعة.");
        add(m, "⚠  SECURITY BREACH", "⚠  اختراق أمني");
        add(m, "UNAUTHORIZED ACCESS DETECTED", "تم رصد وصول غير مصرح به");
        add(m, "University data is at risk. Start the digital forensics mission.", "بيانات الجامعة في خطر. ابدأ مهمة التحقيق الجنائي الرقمي.");
        add(m, "THE STORY", "القصة");
        add(m, "Lusail University's digital systems have been targeted. An attacker may have gained access to student accounts, academic records, and internal files.", "تعرضت الأنظمة الرقمية لجامعة لوسيل لهجوم. وقد يكون المهاجم وصل إلى حسابات الطلبة والسجلات الأكاديمية والملفات الداخلية.");
        add(m, "You are a cybersecurity investigator assigned to trace the attack, identify the hacker and stop the breach before information is leaked.", "أنت محقق في الأمن السيبراني، ومهمتك تتبّع الهجوم وتحديد المخترق وإيقاف الاختراق قبل تسريب المعلومات.");
        add(m, "YOUR OBJECTIVES", "أهداف مهمتك");
        add(m, "Identify a phishing email", "اكتشف رسالة بريد احتيالية");
        add(m, "Detect an AI imposter", "اكتشف مساعدًا مزيفًا بالذكاء الاصطناعي");
        add(m, "Decrypt the hidden code", "فك تشفير الرمز المخفي");
        add(m, "Stop the hacker and secure the system", "أوقف المخترق وأمّن النظام");
        // Screen 4
        add(m, "YOUR MISSION ROADMAP", "خريطة المهمة");
        add(m, "Investigation stages", "مراحل التحقيق");
        add(m, "Complete all four missions in order. Each solved task unlocks the next clue.", "أكمل المهام الأربع بالترتيب. كل تحدٍّ ناجح يكشف دليلًا جديدًا.");
        add(m, "Phishing Trap", "فخ التصيّد الاحتيالي");
        add(m, "AI Imposter", "المساعد الذكي المزيف");
        add(m, "Crack the Code", "فك الشفرة");
        add(m, "Stop the Hacker", "إيقاف المخترق");
        add(m, "Inspect an email for hidden threats", "افحص رسالة بريد بحثًا عن التهديدات");
        add(m, "Uncover a fake university AI assistant", "اكشف المساعد الجامعي الذكي المزيف");
        add(m, "Decrypt the secret server code", "فك شفرة الخادم السرية");
        add(m, "Investigate server logs and contain the attack", "افحص سجلات الخوادم واحتوِ الهجوم");
        add(m, "READY", "جاهز");
        add(m, "LOCKED", "مغلق");
        add(m, "BEGIN LEVEL 1  →", "ابدأ المستوى الأول ←");
        // Level 1 + result (screens 5, 6)
        add(m, "LEVEL 1 / READ & ANALYZE", "المستوى 1 / اقرأ وحلّل");
        add(m, "Read the message, then select exactly THREE warning signs.", "اقرأ الرسالة، ثم اختر ثلاث علامات تحذيرية بالضبط.");
        add(m, "✉  INBOX / URGENT NOTICE", "✉  صندوق الوارد / تنبيه عاجل");
        add(m, "From: LU IT Support", "من: الدعم التقني لجامعة لوسيل");
        add(m, "Subject: Action Required: Verify Your Account", "الموضوع: إجراء مطلوب — تحقق من حسابك");
        add(m, "Dear Student,\n\nYour account will be deactivated within 24 hours due to a security update. Please verify your account using the link below:", "عزيزي الطالب،\n\nسيُعطّل حسابك خلال 24 ساعة بسبب تحديث أمني. يُرجى التحقق من حسابك عبر الرابط التالي:");
        add(m, "\nRegards,\nLU IT Support", "\nمع التحية،\nالدعم التقني لجامعة لوسيل");
        add(m, "Select 3 suspicious elements", "اختر 3 علامات مريبة");
        add(m, "Sender uses a fake domain", "المرسل يستخدم نطاقًا مزيفًا");
        add(m, "Threatens urgent deactivation", "تهديد بتعطيل الحساب على نحو عاجل");
        add(m, "Suspicious login link", "رابط تسجيل دخول مريب");
        add(m, "The email greets the student", "الرسالة تبدأ بتحية للطالب");
        add(m, "The subject mentions account security", "عنوان الرسالة يذكر أمن الحساب");
        add(m, "Look for the unusual sender domain, urgent threat, and unusual login URL. Choose three signs.", "ابحث عن نطاق المرسل غير المألوف، والتهديد العاجل، ورابط الدخول المشبوه. اختر ثلاث علامات.");
        add(m, "LEVEL 1 CLEARED", "اجتزت المستوى الأول");
        add(m, "You identified the phishing attempt and protected the account.", "تعرفت على محاولة التصيّد وحميت الحساب.");
        add(m, "✓ Fake sender domain", "✓ نطاق مرسل مزيف");
        add(m, "✓ Urgent 24-hour deactivation threat", "✓ تهديد عاجل بالتعطيل خلال 24 ساعة");
        add(m, "✓ Suspicious account verification link", "✓ رابط مشبوه للتحقق من الحساب");
        add(m, "CLUE FOUND", "تم العثور على دليل");
        add(m, "Keep this reference code. You will decrypt it in Level 3.", "احتفظ بهذا الرمز المرجعي؛ ستفك تشفيره في المستوى الثالث.");
        add(m, "CONTINUE TO LEVEL 2  →", "متابعة إلى المستوى الثاني ←");
        // Level 2 + result (screens 7, 8)
        add(m, "LEVEL 2 / INTERACTIVE CHAT", "المستوى 2 / محادثة تفاعلية");
        add(m, "A university AI assistant has appeared. Select the TWO suspicious requests.", "ظهر مساعد جامعي بالذكاء الاصطناعي. اختر الطلبين المشبوهين.");
        add(m, "●  LU AI ASSISTANT  /  ONLINE", "●  مساعد الجامعة الذكي / متصل");
        add(m, "LU AI Assistant", "مساعد الجامعة الذكي");
        add(m, "You", "أنت");
        add(m, "Is this a routine security check for all students?", "هل هذا فحص أمني روتيني لجميع الطلبة؟");
        add(m, "Yes. Reply with your password and code to complete the process.", "نعم. أرسل كلمة المرور ورمز التحقق لاستكمال العملية.");
        add(m, "Which TWO requests are dangerous?", "أي طلبين يشكلان خطرًا؟");
        add(m, "The assistant says this is a routine check", "يقول المساعد إن هذا فحص روتيني");
        add(m, "Provide your account password", "إرسال كلمة مرور حسابك");
        add(m, "Provide your 6-digit verification code", "إرسال رمز التحقق المكوّن من 6 أرقام");
        add(m, "A legitimate university assistant should never ask for your password or one-time verification code.", "المساعد الجامعي الحقيقي لا يطلب كلمة المرور أو رمز التحقق لمرة واحدة.");
        add(m, "LEVEL 2 CLEARED", "اجتزت المستوى الثاني");
        add(m, "The AI assistant was an imposter trying to collect login credentials.", "كان المساعد الذكي مزيفًا ويحاول جمع بيانات تسجيل الدخول.");
        add(m, "NEW CLUE", "دليل جديد");
        add(m, "The hidden message uses a Caesar Cipher. Shift each encrypted letter 3 places BACKWARD in the alphabet.", "الرسالة المخفية مشفرة بشفرة قيصر. حرّك كل حرف إنجليزي ثلاث خانات إلى الخلف في الأبجدية.");
        add(m, "HOW TO DECRYPT", "كيف تفك التشفير؟");
        add(m, "For example, an encrypted D becomes A.", "مثال: يتحول الحرف المشفر D إلى A.");
        add(m, "CONTINUE TO LEVEL 3  →", "متابعة إلى المستوى الثالث ←");
        // Level 3 + result (screens 9, 10)
        add(m, "LEVEL 3 / DECRYPTION", "المستوى 3 / فك التشفير");
        add(m, "Decrypt the attacker’s message using the shift clue from Level 2.", "فك رسالة المهاجم باستخدام تلميح الإزاحة من المستوى الثاني.");
        add(m, "ENCRYPTED TRANSMISSION", "الرسالة المشفرة");
        add(m, "💡  CIPHER HINT", "💡  تلميح التشفير");
        add(m, "Caesar Cipher • SHIFT −3\n\nMove every letter three positions backward. Keep the number and hyphen unchanged.", "شفرة قيصر • إزاحة −3\n\nحرّك كل حرف إنجليزي ثلاث خانات للخلف، مع إبقاء الرقم والشرطة دون تغيير.");
        add(m, "ENTER THE DECRYPTED CODE", "أدخل الرمز بعد فك التشفير");
        add(m, "TYPE THE CODE HERE", "اكتب الرمز هنا");
        add(m, "DECRYPT & SUBMIT  →", "فك التشفير وإرسال الإجابة ←");
        add(m, "Shift O → L, D → A and E → B. Leave '-4' unchanged.", "الإزاحة الصحيحة: O ← L وD ← A وE ← B. اترك ‎-4‎ دون تغيير.");
        add(m, "LEVEL 3 CLEARED", "اجتزت المستوى الثالث");
        add(m, "Code decrypted!", "تم فك الشفرة!");
        add(m, "The hidden code identifies the target server inside the university.", "الرمز المخفي يحدد الخادم المستهدف داخل الجامعة.");
        add(m, "TARGET SERVER", "الخادم المستهدف");
        add(m, "This server appears in the access logs you will investigate next.", "يظهر هذا الخادم في سجلات الدخول التي ستفحصها لاحقًا.");
        add(m, "▣  SERVER IDENTIFIED", "▣  تم تحديد الخادم");
        add(m, "LAB-4 is a real clue within this fictional investigation. Use it to identify the compromised machine.", "LAB-4 دليل داخل هذا السيناريو الافتراضي. استخدمه لتحديد الخادم المخترق.");
        add(m, "CONTINUE TO FINAL LEVEL  →", "متابعة إلى المستوى الأخير ←");
        // Level 4 + confirmation (screens 11, 12)
        add(m, "LEVEL 4 / INVESTIGATION & ACTION", "المستوى 4 / التحقيق والاستجابة");
        add(m, "Analyze the logs, identify the compromised server, and arrange the security actions in the correct order.", "حلّل السجلات، وحدد الخادم المخترق، ورتب إجراءات الحماية بالترتيب الصحيح.");
        add(m, "▤  SERVER ACCESS LOGS", "▤  سجلات الوصول إلى الخوادم");
        add(m, "Normal Access", "دخول طبيعي");
        add(m, "⚠ Unauthorized Data Upload (23 GB)", "⚠ رفع بيانات غير مصرح به (23 جيجابايت)");
        add(m, "A. IDENTIFY THE HACKED SERVER", "أ. حدد الخادم المخترق");
        add(m, "Library resources server", "خادم موارد المكتبة");
        add(m, "Laboratory system server", "خادم نظام المختبر");
        add(m, "Administrative access server", "خادم الوصول الإداري");
        add(m, "B. ARRANGE THE SECURITY RESPONSE", "ب. رتب خطوات الاستجابة الأمنية");
        add(m, "Long-press and drag each action, or use the ▲ and ▼ arrows to reorder it.", "اضغط مطولًا واسحب الإجراء، أو استخدم السهمين ▲ و▼ لتغيير ترتيبه.");
        add(m, "Isolate the server from the network", "عزل الخادم عن الشبكة");
        add(m, "Block the attacker's IP address", "حظر عنوان IP الخاص بالمهاجم");
        add(m, "Run a security scan", "إجراء فحص أمني");
        add(m, "Restore the system from a backup", "استعادة النظام من نسخة احتياطية");
        add(m, "SUBMIT SECURITY PLAN  →", "إرسال خطة الحماية ←");
        add(m, "Follow the decrypted clue from Level 3 and look for the unauthorized 23 GB upload.", "اتبع الدليل المفكوك في المستوى الثالث وابحث عن رفع بيانات غير مصرح به بحجم 23 جيجابايت.");
        add(m, "Respond in a safe sequence: isolate the host, block the hostile IP, scan, then restore from a backup.", "اتبع التسلسل الآمن: عزل الخادم، ثم حظر عنوان IP المهاجم، ثم الفحص، ثم الاستعادة من نسخة احتياطية.");
        add(m, "LEVEL 4 CLEARED", "اجتزت المستوى الرابع");
        add(m, "All actions correct!", "كل الإجراءات صحيحة!");
        add(m, "You identified LAB-4 and followed the correct incident-response sequence.", "حددت الخادم LAB-4 واتبعت ترتيب الاستجابة الصحيح.");
        add(m, "VIEW MISSION RESULTS  →", "عرض نتائج المهمة ←");
        // Screen 13
        add(m, "SYSTEM SECURED / CASE CLOSED", "تم تأمين النظام / أُغلقت القضية");
        add(m, "Mission completed!", "اكتملت المهمة!");
        add(m, "You stopped the attacker and protected Lusail University's fictional campus network.", "أوقفت المهاجم وحميت الشبكة الجامعية الافتراضية لجامعة لوسيل.");
        add(m, "SECURITY RESTORED", "تمت استعادة الأمان");
        add(m, "INVESTIGATOR", "المحقق");
        add(m, "TOTAL SCORE", "مجموع النقاط");
        add(m, "COMPLETION TIME", "وقت الإنجاز");
        add(m, "FOUR LEVELS COMPLETED", "أُنجزت المستويات الأربعة");
        add(m, "🏆  VIEW LEADERBOARD  →", "🏆  عرض لوحة المتصدرين ←");
        add(m, "↻  PLAY AGAIN", "↻  العب من جديد");
        // Screen 14
        add(m, "CAMPUS INVESTIGATORS", "محققو الحرم الجامعي");
        add(m, "Leaderboard", "لوحة المتصدرين");
        add(m, "Players rank by highest score. Ties are broken by the shortest completion time.", "يُرتّب اللاعبون حسب النقاط الأعلى، وعند التعادل يتقدم صاحب الوقت الأقصر.");
        add(m, "HALL OF INVESTIGATORS", "لوحة شرف المحققين");
        add(m, "NAME", "الاسم");
        add(m, "SCORE", "النقاط");
        add(m, "TIME", "الوقت");
        add(m, "No completed missions yet. Be the first investigator to secure the campus!", "لا توجد مهام مكتملة بعد. كن أول محقق يؤمّن الحرم الجامعي!");
        add(m, "SEE MY RESULTS", "عرض نتائجي");
        AR = Collections.unmodifiableMap(m);
    }

    private static void add(Map<String, String> dictionary, String en, String ar) {
        if (dictionary.put(en, ar) != null) {
            throw new IllegalStateException("Duplicate translation: " + en);
        }
    }
    public static String ar(String english) {
        String value = AR.get(english);
        return value != null ? value : english;
    }
    public static Map<String, String> allArabic() { return AR; }
    private UiTranslations() { }
}
