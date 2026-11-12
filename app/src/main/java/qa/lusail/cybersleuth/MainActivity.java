package qa.lusail.cybersleuth;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputFilter;
import android.text.InputType;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * WHO HACKED THE CAMPUS? — LUSAIL UNIVERSITY
 * Four fully playable educational levels, 14 designed screens.
 * Written exclusively in Java with native Android Views (no Kotlin, no internet).
 */
public class MainActivity extends Activity {
    private static final int BG = 0xFF07111E, PANEL = 0xEE12243A, PANEL2 = 0xF01A304A;
    private static final int CYAN = 0xFF36E3FF, WHITE = 0xFFF3F9FF, MUTED = 0xFFA7BBD0;
    private static final int GREEN = 0xFF69F5B1, RED = 0xFFFF667D, PURPLE = 0xFFCC93FF;
    private static final int BORDER = 0xFF2D526B;
    private static final String PREFS = "game_state";
    private static final String LANGUAGE_PREF = "language";
    private static final String[] ACTIONS = {
            "Isolate the server from the network",
            "Block the attacker's IP address",
            "Run a security scan",
            "Restore the system from a backup"
    };
    private final ArrayList<String> actionOrder = new ArrayList<>();
    private final ArrayList<Integer> screenHistory = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (clock != null && sessionRunning) clock.setText(formatTime(totalElapsed()));
            handler.postDelayed(this, 250);
        }
    };
    private ScoreDatabase database;
    private SharedPreferences prefs;
    private LinearLayout column;
    private TextView clock;
    private EditText playerInput;
    private int screen = 1;
    private boolean arabic = false;
    private int score = 0;
    private int highestCompleted = 0;
    private int mistakes = 0;
    private int lastCompletedStage = 0;
    private String player = "";
    private String selectedServer = "";
    private boolean sessionRunning = false;
    private boolean storedResult = false;
    private long savedElapsed = 0;
    private long segmentStart = 0;
    private long lastScoreId = -1;
    private boolean activityPaused = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        database = new ScoreDatabase(this);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadSession();
        arabic = "ar".equals(prefs.getString(LANGUAGE_PREF,
                Locale.getDefault().getLanguage().equals("ar") ? "ar" : "en"));
        render();
    }

    private void loadSession() {
        screen = prefs.getInt("screen", 1);
        if (screen < 1 || screen > 14) screen = 1;
        String historyValue = prefs.getString("screenHistory", "");
        if (!historyValue.isEmpty()) {
            for (String part : historyValue.split(",")) {
                try {
                    int previousScreen = Integer.parseInt(part);
                    if (previousScreen >= 1 && previousScreen <= 14 && screenHistory.size() < 30) {
                        screenHistory.add(previousScreen);
                    }
                } catch (NumberFormatException ignored) { }
            }
        }
        player = prefs.getString("player", "");
        score = prefs.getInt("score", 0);
        highestCompleted = prefs.getInt("highest", 0);
        lastCompletedStage = prefs.getInt("lastStage", 0);
        savedElapsed = prefs.getLong("elapsed", 0);
        storedResult = prefs.getBoolean("stored", false);
        lastScoreId = prefs.getLong("scoreId", -1);
        sessionRunning = prefs.getBoolean("running", false);
        mistakes = prefs.getInt("mistakes", 0);
        selectedServer = prefs.getString("server", "");
        String order = prefs.getString("actionOrder", "");
        if (order.isEmpty()) resetActionOrder();
        else actionOrder.addAll(Arrays.asList(order.split("\\|", -1)));
        if (actionOrder.size() != 4) resetActionOrder();
    }
    private void saveSession() {
        prefs.edit().putInt("screen", screen).putString("player", player)
                .putInt("score", score).putInt("highest", highestCompleted)
                .putInt("lastStage", lastCompletedStage)
                .putString("screenHistory", historyString())
                .putLong("elapsed", totalElapsed()).putBoolean("stored", storedResult)
                .putLong("scoreId", lastScoreId).putBoolean("running", sessionRunning)
                .putInt("mistakes", mistakes).putString("server", selectedServer)
                .putString("actionOrder", android.text.TextUtils.join("|", actionOrder)).apply();
    }
    private String historyString() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < screenHistory.size(); i++) {
            if (i > 0) result.append(',');
            result.append(screenHistory.get(i));
        }
        return result.toString();
    }
    private void resetActionOrder() {
        actionOrder.clear();
        actionOrder.add(ACTIONS[3]);
        actionOrder.add(ACTIONS[1]);
        actionOrder.add(ACTIONS[0]);
        actionOrder.add(ACTIONS[2]);
    }
    private void startSession() {
        score = 0; highestCompleted = 0; lastCompletedStage = 0; mistakes = 0;
        selectedServer = ""; storedResult = false; lastScoreId = -1;
        savedElapsed = 0; resetActionOrder(); sessionRunning = true;
        segmentStart = SystemClock.elapsedRealtime(); activityPaused = false;
    }
    private long totalElapsed() {
        return savedElapsed + ((sessionRunning && !activityPaused)
                ? Math.max(0, SystemClock.elapsedRealtime() - segmentStart) : 0L);
    }
    private void stopSession() {
        if (sessionRunning && !activityPaused) {
            savedElapsed += Math.max(0, SystemClock.elapsedRealtime() - segmentStart);
        }
        sessionRunning = false;
    }
    @Override protected void onResume() {
        super.onResume();
        if (activityPaused && sessionRunning) {
            segmentStart = SystemClock.elapsedRealtime();
        }
        activityPaused = false;
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }
    @Override protected void onPause() {
        if (!activityPaused && sessionRunning) {
            savedElapsed += Math.max(0, SystemClock.elapsedRealtime() - segmentStart);
        }
        activityPaused = true;
        handler.removeCallbacks(ticker);
        saveSession();
        super.onPause();
    }
    @Override protected void onDestroy() {
        handler.removeCallbacks(ticker);
        if (database != null) database.close();
        super.onDestroy();
    }
    private void go(int number) {
        if (number < 1 || number > 14 || number == screen) return;
        if (number == 1) {
            screenHistory.clear();
        } else {
            screenHistory.add(screen);
            if (screenHistory.size() > 30) screenHistory.remove(0);
        }
        screen = number;
        saveSession();
        render();
    }
    /** Return to the actual previous screen without resetting the timer or score. */
    private void goBack() {
        if (screen == 1) return;
        if (!screenHistory.isEmpty()) {
            screen = screenHistory.remove(screenHistory.size() - 1);
        } else if (screen == 14) {
            screen = storedResult ? 13 : 1;
        } else {
            screen = Math.max(1, screen - 1);
        }
        saveSession();
        render();
    }
    private void backControl(LinearLayout parent) {
        LinearLayout bar = horizontal();
        bar.setLayoutDirection(arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        TextView back = text(bi("‹  BACK", "رجوع  ›"), 13, CYAN, true);
        back.setGravity(Gravity.CENTER);
        back.setPadding(dp(16), dp(9), dp(16), dp(9));
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3344CCFF),
                shape(0xC0162D44, BORDER, 13), null));
        back.setContentDescription(bi("Back to previous screen", "الرجوع إلى الشاشة السابقة"));
        back.setOnClickListener(v -> goBack());
        bar.addView(back);
        margins(bar, parent, 0);
    }
    private void award(int level) {
        if (highestCompleted < level) {
            score = Math.min(100, score + GameRules.stagePoints(mistakes));
            highestCompleted = level;
            lastCompletedStage = level;
        }
        mistakes = 0;
    }
    /** Switch language at any screen without resetting the timer, score or current mission. */
    private void switchLanguage(boolean useArabic) {
        if (arabic == useArabic) return;
        arabic = useArabic;
        prefs.edit().putString(LANGUAGE_PREF, arabic ? "ar" : "en").apply();
        render();
    }
    private String localized(String english) { return arabic ? UiTranslations.ar(english) : english; }
    private String bi(String english, String arabicText) { return arabic ? arabicText : english; }
    private void languageSwitch(LinearLayout parent) {
        LinearLayout row = horizontal();
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView en = text("English", 12, !arabic ? BG : CYAN, true);
        en.setGravity(Gravity.CENTER);
        en.setPadding(dp(14), dp(8), dp(14), dp(8));
        en.setBackground(shape(!arabic ? CYAN : 0xBE122840, !arabic ? CYAN : BORDER, 12));
        en.setOnClickListener(v -> switchLanguage(false));
        row.addView(en);
        TextView ar = text("العربية", 12, arabic ? BG : CYAN, true);
        ar.setGravity(Gravity.CENTER);
        ar.setPadding(dp(14), dp(8), dp(14), dp(8));
        ar.setBackground(shape(arabic ? CYAN : 0xBE122840, arabic ? CYAN : BORDER, 12));
        ar.setOnClickListener(v -> switchLanguage(true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(7);
        row.addView(ar, lp);
        margins(row, parent, 10);
    }
    private void fail(String reason) {
        mistakes++;
        saveSession();
        new AlertDialog.Builder(this)
                .setTitle(localized("Not quite — investigate again"))
                .setMessage(localized(reason) + "\n\n" + localized("Each incorrect submission reduces the available points for this level by 5."))
                .setPositiveButton(localized("TRY AGAIN"), (d, w) -> { })
                .show();
    }
    private String formatTime(long elapsedMs) {
        long total = Math.max(0, elapsedMs / 1000);
        return String.format(Locale.US, "%02d:%02d", total / 60, total % 60);
    }

    // --------- Native UI design system: screen-size responsive and offline ---------
    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int fill, int border, float radius) {
        GradientDrawable result = new GradientDrawable();
        result.setColor(fill);
        result.setCornerRadius(dp(radius));
        if (border != Color.TRANSPARENT) result.setStroke(dp(1), border);
        return result;
    }
    private GradientDrawable gradient(int from, int to, int border, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{from,to});
        d.setCornerRadius(dp(radius));
        if (border != Color.TRANSPARENT) d.setStroke(dp(1), border);
        return d;
    }
    private void margins(View child, LinearLayout parent, int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(top);
        parent.addView(child, lp);
    }
    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(localized(s));
        t.setLayoutDirection(arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(true);
        t.setLineSpacing(dp(2), 1.08f);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return t;
    }
    private TextView badge(String title, int color) {
        TextView b = text(title, 11, color, true);
        b.setLetterSpacing(.08f);
        b.setPadding(dp(11),dp(6),dp(11),dp(6));
        b.setBackground(shape(0xB813293F, color == WHITE ? BORDER : (color & 0x00FFFFFF) | 0x75000000, 99));
        return b;
    }
    private TextView title(String title) {
        TextView v = text(title, 28, WHITE, true);
        v.setLetterSpacing(-.02f);
        return v;
    }
    private LinearLayout vertical() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }
    private LinearLayout horizontal() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }
    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1,dp(h)));
        return v;
    }
    private LinearLayout card() {
        LinearLayout c = vertical();
        c.setPadding(dp(16),dp(16),dp(16),dp(16));
        c.setBackground(gradient(PANEL2, PANEL, BORDER, 18));
        c.setElevation(dp(3));
        return c;
    }
    private void addCard(LinearLayout c) { margins(c, column, 14); }
    private TextView body(String s) { return text(s, 14, MUTED, false); }
    private void info(String s) { margins(body(s), column, 10); }
    private void heading(String s) { margins(text(s, 16, WHITE, true), column, 16); }
    private void caption(LinearLayout parent, String s) {
        margins(text(s, 12, MUTED, false), parent, 6);
    }
    private void foot() {
        TextView t = text("LU CYBER DEFENSE   •   EDUCATIONAL GAME",10,0xFF6688A2,true);
        t.setGravity(Gravity.CENTER);
        t.setLetterSpacing(.05f);
        margins(t,column,dp(5));
    }
    private TextView primary(String label, Runnable onClick) {
        TextView button = text(label, 15, Color.WHITE, true);
        button.setGravity(Gravity.CENTER);
        button.setLetterSpacing(.07f);
        button.setPadding(dp(14),dp(15),dp(14),dp(15));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66FFFFFF),
                gradient(0xFF00B4E9, 0xFF1750C5, 0xFF62E7FF, 16), null));
        button.setOnClickListener(v -> onClick.run());
        margins(button, column, 18);
        return button;
    }
    private TextView secondary(String label, Runnable onClick) {
        TextView button = text(label, 14, CYAN, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(14),dp(13),dp(14),dp(13));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3344CCFF),
                shape(0xBD12243D, 0xFF39759A, 15), null));
        button.setOnClickListener(v -> onClick.run());
        margins(button, column, 10);
        return button;
    }
    private EditText edit(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(18);
        e.setTextColor(WHITE);
        e.setHintTextColor(0xFF7093AB);
        e.setHint(localized(hint));
        e.setLayoutDirection(arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        e.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        e.setSelectAllOnFocus(false);
        e.setPadding(dp(14),dp(12),dp(14),dp(12));
        e.setBackground(shape(0xEA061B30, 0xFF478BAE, 13));
        return e;
    }
    private void base(String tiny, String big, String description, int level) {
        clock = null;
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(BG);
        frame.addView(new CircuitBackgroundView(this), new FrameLayout.LayoutParams(-1,-1));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        column = vertical();
        column.setLayoutDirection(arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        column.setPadding(dp(20),dp(18),dp(20),dp(34));
        column.setMinimumHeight(getResources().getDisplayMetrics().heightPixels - dp(45));
        scroll.addView(column);
        frame.addView(scroll);
        setContentView(frame);

        backControl(column);
        LinearLayout header = horizontal();
        TextView brand = text("◈  LUSAIL UNIVERSITY", 12, CYAN, true);
        brand.setLetterSpacing(.08f);
        header.addView(brand, new LinearLayout.LayoutParams(0,-2,1f));
        TextView progress = badge(level > 0 ? localized("LEVEL") + " " + level + " / 4" : "CYBER GAME",CYAN);
        header.addView(progress);
        margins(header, column, 10);
        languageSwitch(column);
        if (sessionRunning) {
            LinearLayout timerRow = horizontal();
            TextView left = text("◉  INVESTIGATION IN PROGRESS", 11, MUTED, true);
            timerRow.addView(left,new LinearLayout.LayoutParams(0,-2,1));
            clock = badge(formatTime(totalElapsed()),GREEN);
            clock.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            timerRow.addView(clock);
            margins(timerRow,column,14);
        }
        margins(text(tiny, 11, CYAN, true),column,24);
        margins(title(big),column,3);
        if (description != null && !description.isEmpty()) info(description);
    }
    private void render() {
        switch(screen) {
            case 1: splash(); break;
            case 2: enterName(); break;
            case 3: missionBrief(); break;
            case 4: missionFlow(); break;
            case 5: phishing(); break;
            case 6: phishingResult(); break;
            case 7: aiImposter(); break;
            case 8: aiResult(); break;
            case 9: crackCode(); break;
            case 10: codeResult(); break;
            case 11: stopHacker(); break;
            case 12: actionResult(); break;
            case 13: missionCompleted(); break;
            case 14: leaderboard(); break;
            default: screen=1; splash();
        }
    }

    // 01. Splash / Home — language controls at top, hero visually centered.
    private void splash() {
        clock = null;
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.lusail_campus_cyber);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(image, new FrameLayout.LayoutParams(-1, -1));
        View scrim = new View(this);
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xD6061222, 0x5005111F, 0xB5071425, 0xFF050D19}));
        root.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout page = vertical();
        page.setLayoutDirection(arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        page.setPadding(dp(23), dp(16), dp(23), dp(24));
        languageSwitch(page); // Remains at the top rather than halfway down the image.

        View upperSpace = new View(this);
        page.addView(upperSpace, new LinearLayout.LayoutParams(1, 0, 1.0f));
        LinearLayout hero = vertical();
        hero.setLayoutDirection(arabic ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        hero.setGravity(Gravity.CENTER);
        TextView label = badge("LUSAIL UNIVERSITY  ×  CYBERSECURITY", CYAN);
        label.setGravity(Gravity.CENTER);
        margins(label, hero, 0);
        TextView top = text("WHO HACKED", 30, WHITE, true);
        top.setGravity(Gravity.CENTER);
        top.setLetterSpacing(-.03f);
        margins(top, hero, 12);
        TextView pink = text("THE CAMPUS?", 33, RED, true);
        pink.setGravity(Gravity.CENTER);
        pink.setLetterSpacing(-.03f);
        margins(pink, hero, 1);
        TextView subtitle = text("A CYBERSECURITY INVESTIGATION GAME", 12, WHITE, true);
        subtitle.setGravity(Gravity.CENTER);
        margins(subtitle, hero, 10);
        TextView detail = text("Four missions. One compromised campus.\nCan you trace the attack before it's too late?", 14, 0xFFD6E9F8, false);
        detail.setGravity(Gravity.CENTER);
        margins(detail, hero, 12);

        TextView start = text("START INVESTIGATION  →", 16, WHITE, true);
        start.setGravity(Gravity.CENTER);
        start.setPadding(dp(10), dp(16), dp(10), dp(16));
        start.setBackground(gradient(0xFF00BEEA, 0xFF1051B7, 0xFF5ADFFF, 15));
        start.setOnClickListener(v -> go(2));
        margins(start, hero, 22);
        TextView rank = text("VIEW LEADERBOARD", 13, CYAN, true);
        rank.setGravity(Gravity.CENTER);
        rank.setPadding(dp(12), dp(14), dp(12), dp(14));
        rank.setBackground(shape(0xDD08182A, 0xFF37819E, 15));
        rank.setOnClickListener(v -> go(14));
        margins(rank, hero, 10);
        TextView small = text("OFFLINE  •  JAVA  •  4 INTERACTIVE LEVELS", 10, MUTED, true);
        small.setGravity(Gravity.CENTER);
        margins(small, hero, 12);
        margins(hero, page, 0);
        View lowerSpace = new View(this);
        page.addView(lowerSpace, new LinearLayout.LayoutParams(1, 0, .25f));

        scroll.addView(page);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
    }
    // 02. Player profile
    private void enterName() {
        base("PLAYER PROFILE / 01", "Enter your name", "Your name will appear in the final result and leaderboard.",0);
        LinearLayout c = card();
        margins(text("▣",48,CYAN,true),c,0);
        margins(text("INVESTIGATOR ID",12,CYAN,true),c,6);
        caption(c,"Choose a player name to begin the investigation.");
        playerInput = edit("e.g. Fatima");
        playerInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(22)});
        playerInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        playerInput.setText(player);
        margins(playerInput,c,16);
        addCard(c);
        primary("CONTINUE  →", () -> {
            String value = playerInput.getText().toString().trim().replaceAll("\\s+", " ");
            if (value.length() < 2) { playerInput.setError(localized("Please enter at least 2 characters")); return; }
            player = value;
            ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(playerInput.getWindowToken(),0);
            go(3);
        });
        foot();
    }
    // 03. Mission story
    private void missionBrief() {
        base("INCOMING SECURITY ALERT", "Mission brief", "Investigate the breach before university data is exposed.",0);
        LinearLayout alert = card();
        alert.setBackground(gradient(0xFF3D1B32,0xFF1C182A,0xFFD75077,18));
        margins(text("⚠  SECURITY BREACH",20,RED,true),alert,0);
        margins(text("UNAUTHORIZED ACCESS DETECTED",11,WHITE,true),alert,8);
        caption(alert,"University data is at risk. Start the digital forensics mission.");
        addCard(alert);
        LinearLayout c = card();
        margins(text("THE STORY",14,CYAN,true),c,0);
        margins(text("Lusail University's digital systems have been targeted. An attacker may have gained access to student accounts, academic records, and internal files.",15,WHITE,false),c,9);
        margins(text("You are a cybersecurity investigator assigned to trace the attack, identify the hacker and stop the breach before information is leaked.",14,MUTED,false),c,11);
        addCard(c);
        LinearLayout tasks = card();
        margins(text("YOUR OBJECTIVES",14,CYAN,true),tasks,0);
        for (String objective : new String[]{"Identify a phishing email", "Detect an AI imposter", "Decrypt the hidden code", "Stop the hacker and secure the system"}) {
            margins(text("✓  "+localized(objective),14,WHITE,false),tasks,12);
        }
        addCard(tasks);
        primary("START INVESTIGATION  →", () -> {startSession();go(4);});
        foot();
    }
    // 04. Ordered stages
    private void missionFlow() {
        base("YOUR MISSION ROADMAP", "Investigation stages", "Complete all four missions in order. Each solved task unlocks the next clue.",0);
        String[] labels={"Phishing Trap", "AI Imposter", "Crack the Code", "Stop the Hacker"};
        String[] desc={"Inspect an email for hidden threats", "Uncover a fake university AI assistant", "Decrypt the secret server code", "Investigate server logs and contain the attack"};
        for(int i=0;i<4;i++){
            LinearLayout c = card();
            LinearLayout row = horizontal();
            TextView no = text(String.format(Locale.US,"%02d",i+1),26,i==0?CYAN:MUTED,true);
            row.addView(no,new LinearLayout.LayoutParams(dp(50),-2));
            LinearLayout right=vertical();
            right.addView(text(labels[i],17,WHITE,true));
            margins(text(desc[i],12,MUTED,false),right,4);
            row.addView(right,new LinearLayout.LayoutParams(0,-2,1));
            c.addView(row);
            margins(badge(i==0?"READY":"LOCKED",i==0?GREEN:MUTED),c,10);
            addCard(c);
        }
        primary("BEGIN LEVEL 1  →",()->go(5));
        foot();
    }
    private LinearLayout option(String headline,String explanation,Set<Integer> selected,int index){
        LinearLayout tile=vertical();
        tile.setPadding(dp(12),dp(12),dp(12),dp(12));
        tile.setBackground(shape(0xCC10253A,BORDER,12));
        final String label = localized(headline);
        TextView h=text("□  "+label,14,WHITE,true);
        tile.addView(h);
        if(explanation!=null&&!explanation.isEmpty()) margins(text(explanation,12,MUTED,false),tile,5);
        tile.setOnClickListener(v->{
            if(selected.contains(index))selected.remove(index); else selected.add(index);
            h.setText((selected.contains(index)?"☑  ":"□  ")+label);
            h.setTextColor(selected.contains(index)?CYAN:WHITE);
            tile.setBackground(shape(selected.contains(index)?0xE8203F5B:0xCC10253A,
                    selected.contains(index)?CYAN:BORDER,12));
        });
        return tile;
    }
    // 05. Email phishing investigation
    private void phishing() {
        base("LEVEL 1 / READ & ANALYZE", "Phishing Trap", "Read the message, then select exactly THREE warning signs.",1);
        LinearLayout email=card();
        margins(text("✉  INBOX / URGENT NOTICE",13,CYAN,true),email,0);
        View line=spacer(1);line.setBackgroundColor(BORDER);margins(line,email,12);
        margins(text("From: LU IT Support",13,WHITE,true),email,10);
        margins(text("<it-support@lusail-security.com>",12,RED,true),email,3);
        margins(text("Subject: Action Required: Verify Your Account",13,WHITE,true),email,10);
        margins(text("Dear Student,\n\nYour account will be deactivated within 24 hours due to a security update. Please verify your account using the link below:",14,WHITE,false),email,13);
        margins(text("https://lu-verify-login.com",14,CYAN,true),email,13);
        margins(text("\nRegards,\nLU IT Support",13,MUTED,false),email,9);
        addCard(email);
        heading("Select 3 suspicious elements");
        final Set<Integer> checked=new HashSet<>();
        String[] options={
                "Sender uses a fake domain", "Threatens urgent deactivation", "Suspicious login link",
                "The email greets the student", "The subject mentions account security"
        };
        for(int i=0;i<options.length;i++) margins(option(options[i],null,checked,i),column,8);
        primary("SUBMIT ANSWER  →",()->{
            if(GameRules.phishingCorrect(checked)) {
                award(1);go(6);
            } else fail("Look for the unusual sender domain, urgent threat, and unusual login URL. Choose three signs.");
        });
        foot();
    }
    // 06. First clue
    private void phishingResult() {
        resultHeader("LEVEL 1 CLEARED", "Correct!", "You identified the phishing attempt and protected the account.",1);
        LinearLayout c=card();
        for(String item:new String[]{"✓ Fake sender domain", "✓ Urgent 24-hour deactivation threat", "✓ Suspicious account verification link"})
            margins(text(item,14,GREEN,false),c,7);
        addCard(c);
        clue("CLUE FOUND", "ODE-4", "Keep this reference code. You will decrypt it in Level 3.");
        primary("CONTINUE TO LEVEL 2  →",()->go(7));
        foot();
    }
    private void resultHeader(String eyebrow,String big,String desc,int lvl) {
        base(eyebrow,big,desc,lvl);
        TextView mark=text("✓",55,GREEN,true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(shape(0x9A103A31,0xFF3FAE84,22));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(90),dp(90));
        lp.gravity=Gravity.CENTER_HORIZONTAL;lp.topMargin=dp(20);
        column.addView(mark,lp);
    }
    private void clue(String name,String code,String explain){
        LinearLayout c=card();
        c.setBackground(gradient(0xFF421A35,0xFF1C1935,0xFFDF4C7A,18));
        margins(text("◆  "+localized(name),14,RED,true),c,0);
        TextView main=text(code,30,0xFFFFD88A,true);
        main.setGravity(Gravity.CENTER);
        margins(main,c,11);
        margins(text(explain,13,WHITE,false),c,11);
        addCard(c);
    }
    // 07. Impersonated assistant chat
    private void chatBubble(LinearLayout parent,String label,String msg,boolean assistant){
        LinearLayout c=vertical();
        c.setPadding(dp(13),dp(12),dp(13),dp(12));
        c.setBackground(shape(assistant?0xFF1B3952:0xFF153141,
                assistant?0xFF376A8E:0xFF1D7681,13));
        margins(text(label,11,assistant?CYAN:GREEN,true),c,0);
        margins(text(msg,14,WHITE,false),c,6);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(10);lp.leftMargin=dp(assistant?0:25);lp.rightMargin=dp(assistant?25:0);
        parent.addView(c,lp);
    }
    private void aiImposter() {
        base("LEVEL 2 / INTERACTIVE CHAT", "AI Imposter", "A university AI assistant has appeared. Select the TWO suspicious requests.",2);
        LinearLayout transcript=card();
        margins(badge("●  LU AI ASSISTANT  /  ONLINE",GREEN),transcript,0);
        chatBubble(transcript,"LU AI Assistant",
                bi("Hello " + player + "! To keep your account active, please provide your password and the 6-digit verification code we just sent to your phone.",
                   "مرحبًا " + player + "! للحفاظ على حسابك نشطًا، أرسل كلمة مرورك ورمز التحقق المكون من 6 أرقام الذي أرسلناه لهاتفك."),true);
        chatBubble(transcript,"You", "Is this a routine security check for all students?",false);
        chatBubble(transcript,"LU AI Assistant", "Yes. Reply with your password and code to complete the process.",true);
        addCard(transcript);
        heading("Which TWO requests are dangerous?");
        Set<Integer> selected=new HashSet<>();
        margins(option("The assistant says this is a routine check",null,selected,0),column,8);
        margins(option("Provide your account password",null,selected,1),column,8);
        margins(option("Provide your 6-digit verification code",null,selected,2),column,8);
        primary("SUBMIT ANSWER  →",()->{
            if(GameRules.assistantCorrect(selected)) {award(2);go(8);}
            else fail("A legitimate university assistant should never ask for your password or one-time verification code.");
        });
        foot();
    }
    // 08. Cipher hint
    private void aiResult() {
        resultHeader("LEVEL 2 CLEARED","Correct!","The AI assistant was an imposter trying to collect login credentials.",2);
        clue("NEW CLUE", "CAESAR CIPHER", "The hidden message uses a Caesar Cipher. Shift each encrypted letter 3 places BACKWARD in the alphabet.");
        LinearLayout c=card();
        margins(text("HOW TO DECRYPT",13,CYAN,true),c,0);
        margins(text("D → A     E → B     F → C",18,WHITE,true),c,13);
        caption(c,"For example, an encrypted D becomes A.");
        addCard(c);
        primary("CONTINUE TO LEVEL 3  →",()->go(9));
        foot();
    }
    // 09. Caesar challenge
    private void crackCode() {
        base("LEVEL 3 / DECRYPTION", "Crack the Code", "Decrypt the attacker’s message using the shift clue from Level 2.",3);
        LinearLayout box=card();
        margins(text("ENCRYPTED TRANSMISSION",13,CYAN,true),box,0);
        TextView cipher=text("ODE-4",36,PURPLE,true);
        cipher.setGravity(Gravity.CENTER); cipher.setLetterSpacing(.16f);
        margins(cipher,box,18);
        addCard(box);
        LinearLayout hint=card();
        margins(text("💡  CIPHER HINT",14,0xFFFFD88A,true),hint,0);
        margins(text("Caesar Cipher • SHIFT −3\n\nMove every letter three positions backward. Keep the number and hyphen unchanged.",14,WHITE,false),hint,9);
        addCard(hint);
        heading("ENTER THE DECRYPTED CODE");
        EditText answer=edit("TYPE THE CODE HERE");
        answer.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        answer.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        answer.setTextDirection(View.TEXT_DIRECTION_LTR);
        answer.setFilters(new InputFilter[]{new InputFilter.LengthFilter(14)});
        margins(answer,column,7);
        primary("DECRYPT & SUBMIT  →",()->{
            String code=answer.getText().toString().trim().toUpperCase(Locale.US).replace(" ","");
            if(GameRules.cipherCorrect(code)) {award(3);go(10);}
            else fail("Shift O → L, D → A and E → B. Leave '-4' unchanged.");
        });
        foot();
    }
    // 10. Hacked server discovered
    private void codeResult() {
        resultHeader("LEVEL 3 CLEARED","Code decrypted!","The hidden code identifies the target server inside the university.",3);
        clue("TARGET SERVER", "LAB-4", "This server appears in the access logs you will investigate next.");
        LinearLayout c=card();
        margins(text("▣  SERVER IDENTIFIED",14,CYAN,true),c,0);
        margins(text("LAB-4 is a real clue within this fictional investigation. Use it to identify the compromised machine.",14,WHITE,false),c,10);
        addCard(c);
        primary("CONTINUE TO FINAL LEVEL  →",()->go(11));
        foot();
    }
    // 11. Log examination plus draggable response actions
    private void logLine(LinearLayout parent,String server,String ip,String activity,boolean dangerous) {
        LinearLayout c=vertical();
        c.setPadding(dp(11),dp(11),dp(11),dp(11));
        c.setBackground(shape(dangerous?0xD042182D:0xDA0B2335,
                dangerous?RED:BORDER,11));
        LinearLayout r=horizontal();
        r.addView(text(server,14,dangerous?RED:CYAN,true), new LinearLayout.LayoutParams(0,-2,1));
        r.addView(text(ip,12,WHITE,true));
        c.addView(r);
        margins(text(activity,12,dangerous?0xFFFFC3D0:MUTED,false),c,5);
        margins(c,parent,8);
    }
    private void moveAction(int from,int to,LinearLayout holder) {
        if(from<0||to<0||from>=actionOrder.size()||to>=actionOrder.size()||from==to)return;
        String moved=actionOrder.remove(from);
        actionOrder.add(to,moved);
        saveSession();
        showOrderedActions(holder);
    }
    private void showOrderedActions(LinearLayout holder) {
        holder.removeAllViews();
        for(int i=0;i<actionOrder.size();i++) {
            final int position=i;
            LinearLayout tile=horizontal();
            tile.setPadding(dp(9),dp(9),dp(7),dp(9));
            tile.setBackground(shape(0xE0182F47,0xFF3E6480,11));
            tile.setTag(i);
            TextView drag=text("⠿",21,CYAN,true);
            drag.setGravity(Gravity.CENTER);
            tile.addView(drag,new LinearLayout.LayoutParams(dp(28),-2));
            TextView name=text(localized(actionOrder.get(i)),12,WHITE,false);
            tile.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout controls=vertical();
            TextView up=text("▲",15,CYAN,true);up.setGravity(Gravity.CENTER);
            up.setPadding(dp(8),dp(1),dp(8),dp(2));
            up.setOnClickListener(v->moveAction(position,position-1,holder));
            TextView down=text("▼",15,CYAN,true);down.setGravity(Gravity.CENTER);
            down.setPadding(dp(8),dp(1),dp(8),dp(2));
            down.setOnClickListener(v->moveAction(position,position+1,holder));
            controls.addView(up);controls.addView(down);tile.addView(controls);
            tile.setOnLongClickListener(v->{
                ClipData clip=ClipData.newPlainText("actionIndex",String.valueOf(position));
                return tile.startDragAndDrop(clip,new View.DragShadowBuilder(tile),null,0);
            });
            tile.setOnDragListener((v,e)->{
                switch(e.getAction()) {
                    case DragEvent.ACTION_DRAG_STARTED: return e.getClipDescription()!=null;
                    case DragEvent.ACTION_DRAG_ENTERED:
                        tile.setBackground(shape(0xFF1D4761,CYAN,11));return true;
                    case DragEvent.ACTION_DRAG_EXITED:
                        tile.setBackground(shape(0xE0182F47,0xFF3E6480,11));return true;
                    case DragEvent.ACTION_DROP:
                        try {
                            int source=Integer.parseInt(e.getClipData().getItemAt(0).getText().toString());
                            moveAction(source,position,holder);
                        } catch(Exception ignored) { return false; }
                        return true;
                    case DragEvent.ACTION_DRAG_ENDED:
                        tile.setBackground(shape(0xE0182F47,0xFF3E6480,11));return true;
                }
                return true;
            });
            margins(tile,holder,7);
        }
    }
    private void serverChoice(LinearLayout parent,String name,String details,LinearLayout[] allTiles){
        LinearLayout tile=vertical();
        tile.setPadding(dp(12),dp(11),dp(12),dp(11));
        tile.setBackground(shape(0xB8162E47,BORDER,12));
        margins(text(name,16,WHITE,true),tile,0);
        margins(text(details,11,MUTED,false),tile,4);
        tile.setOnClickListener(v->{
            selectedServer=name;
            for(LinearLayout t:allTiles) if(t!=null){
                boolean chosen = name.equals(t.getTag());
                t.setBackground(shape(chosen?0xD5265062:0xB8162E47,chosen?GREEN:BORDER,12));
            }
            saveSession();
        });
        tile.setTag(name);
        allTiles[parent.getChildCount()] = tile;
        margins(tile,parent,7);
    }
    private void stopHacker() {
        base("LEVEL 4 / INVESTIGATION & ACTION", "Stop the Hacker", "Analyze the logs, identify the compromised server, and arrange the security actions in the correct order.",4);
        LinearLayout logs=card();
        margins(text("▤  SERVER ACCESS LOGS",14,CYAN,true),logs,0);
        logLine(logs,"LIB-1","10.10.5.12","Normal Access",false);
        logLine(logs,"LAB-4","10.10.5.89","⚠ Unauthorized Data Upload (23 GB)",true);
        logLine(logs,"ADM-2","10.10.5.33","Normal Access",false);
        addCard(logs);
        heading("A. IDENTIFY THE HACKED SERVER");
        LinearLayout servers=vertical();
        LinearLayout[] allTiles=new LinearLayout[3];
        serverChoice(servers,"LIB-1","Library resources server",allTiles);
        serverChoice(servers,"LAB-4","Laboratory system server",allTiles);
        serverChoice(servers,"ADM-2","Administrative access server",allTiles);
        for(LinearLayout t:allTiles)if(t!=null && selectedServer.equals(t.getTag()))
            t.setBackground(shape(0xD5265062,GREEN,12));
        margins(servers,column,5);
        heading("B. ARRANGE THE SECURITY RESPONSE");
        info("Long-press and drag each action, or use the ▲ and ▼ arrows to reorder it.");
        LinearLayout holder=vertical();
        margins(holder,column,8);
        showOrderedActions(holder);
        primary("SUBMIT SECURITY PLAN  →",()->{
            boolean correctServer="LAB-4".equals(selectedServer);
            boolean correctSequence=GameRules.responseCorrect(selectedServer, actionOrder, ACTIONS);
            if(correctServer && correctSequence) {award(4);stopSession();go(12);}
            else if(!correctServer) fail("Follow the decrypted clue from Level 3 and look for the unauthorized 23 GB upload.");
            else fail("Respond in a safe sequence: isolate the host, block the hostile IP, scan, then restore from a backup.");
        });
        foot();
    }
    // 12. Confirmation
    private void actionResult() {
        resultHeader("LEVEL 4 CLEARED","All actions correct!","You identified LAB-4 and followed the correct incident-response sequence.",4);
        LinearLayout actions=card();
        for(int i=0;i<ACTIONS.length;i++) {
            margins(text((i+1)+"   ✓   "+localized(ACTIONS[i]),14,GREEN,false),actions,12);
        }
        addCard(actions);
        primary("VIEW MISSION RESULTS  →",()->go(13));
        foot();
    }
    // 13. Save and display results, exactly once per finished run
    private void missionCompleted() {
        stopSession();
        if (!storedResult) {
            lastScoreId=database.insert(player,score,savedElapsed);
            storedResult=true;
            saveSession();
        }
        base("SYSTEM SECURED / CASE CLOSED", "Mission completed!", "You stopped the attacker and protected Lusail University's fictional campus network.",0);
        LinearLayout shield=card();
        TextView icon=text("⬡  ✓",63,GREEN,true);
        icon.setGravity(Gravity.CENTER);
        margins(icon,shield,8);
        TextView message=text("SECURITY RESTORED",19,CYAN,true);
        message.setGravity(Gravity.CENTER);
        margins(message,shield,7);
        addCard(shield);
        LinearLayout stats=card();
        margins(text(localized("INVESTIGATOR")+"   "+player,15,WHITE,true),stats,1);
        margins(text("TOTAL SCORE",12,MUTED,true),stats,18);
        margins(text(score+" / 100",35,GREEN,true),stats,4);
        margins(text("COMPLETION TIME",12,MUTED,true),stats,18);
        margins(text(formatTime(savedElapsed),28,CYAN,true),stats,4);
        margins(text("FOUR LEVELS COMPLETED",12,GREEN,true),stats,17);
        addCard(stats);
        primary("🏆  VIEW LEADERBOARD  →",()->go(14));
        secondary("↻  PLAY AGAIN",()->{stopSession();player="";score=0;highestCompleted=0;
            savedElapsed=0;storedResult=false;lastScoreId=-1;
            screen=1;screenHistory.clear();go(2);});
        foot();
    }
    // 14. Persistent local ranking: score desc, then fastest time
    private void leaderboard() {
        base("CAMPUS INVESTIGATORS", "Leaderboard", "Players rank by highest score. Ties are broken by the shortest completion time.",0);
        LinearLayout banner=card();
        TextView trophy=text("🏆",42,0xFFFFE08A,true);
        trophy.setGravity(Gravity.CENTER);banner.addView(trophy);
        TextView name=text("HALL OF INVESTIGATORS",18,WHITE,true);
        name.setGravity(Gravity.CENTER);
        margins(name,banner,8);
        addCard(banner);
        LinearLayout c=card();
        LinearLayout header=horizontal();
        header.addView(text("#",12,CYAN,true),new LinearLayout.LayoutParams(dp(28),-2));
        header.addView(text("NAME",12,CYAN,true),new LinearLayout.LayoutParams(0,-2,1));
        header.addView(text("SCORE",12,CYAN,true),new LinearLayout.LayoutParams(dp(63),-2));
        header.addView(text("TIME",12,CYAN,true),new LinearLayout.LayoutParams(dp(55),-2));
        c.addView(header);
        List<ScoreDatabase.Entry> entries=database.leaderboard(50);
        if(entries.isEmpty()) {
            margins(text("No completed missions yet. Be the first investigator to secure the campus!",14,MUTED,false),c,23);
        }
        for(int i=0;i<entries.size();i++) {
            ScoreDatabase.Entry entry=entries.get(i);
            boolean mine=entry.id==lastScoreId;
            LinearLayout r=horizontal();
            r.setPadding(dp(5),dp(12),dp(5),dp(12));
            r.setBackground(shape(mine?0xAE493166:0x5515263A,mine?PURPLE:Color.TRANSPARENT,10));
            TextView rank=text(String.valueOf(i+1),13,i==0?0xFFFFD477:WHITE,true);
            r.addView(rank,new LinearLayout.LayoutParams(dp(28),-2));
            TextView nameLabel=text(entry.name,13,mine?PURPLE:WHITE,mine);
            nameLabel.setMaxLines(2);
            r.addView(nameLabel,new LinearLayout.LayoutParams(0,-2,1));
            TextView points=text(String.valueOf(entry.score),13,GREEN,true);
            r.addView(points,new LinearLayout.LayoutParams(dp(63),-2));
            TextView time=text(formatTime(entry.elapsedMs),12,WHITE,false);
            time.setTypeface(Typeface.MONOSPACE);
            r.addView(time,new LinearLayout.LayoutParams(dp(55),-2));
            margins(r,c,7);
        }
        addCard(c);
        primary("⌂  MAIN MENU",()->{stopSession();go(1);});
        if(storedResult) secondary("SEE MY RESULTS",()->go(13));
        foot();
    }

    @Override public void onBackPressed() {
        if (screen == 1) {
            super.onBackPressed();
        } else {
            goBack();
        }
    }
}
