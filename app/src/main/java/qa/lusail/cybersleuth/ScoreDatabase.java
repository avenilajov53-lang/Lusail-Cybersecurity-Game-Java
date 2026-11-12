package qa.lusail.cybersleuth;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/** Local leaderboard. No accounts, internet connection, or fake seeded records. */
public class ScoreDatabase extends SQLiteOpenHelper {
    private static final String DATABASE = "scores.db";
    public static class Entry {
        public final long id;
        public final String name;
        public final int score;
        public final long elapsedMs;
        public Entry(long id, String name, int score, long elapsedMs) {
            this.id = id;
            this.name = name;
            this.score = score;
            this.elapsedMs = elapsedMs;
        }
    }
    public ScoreDatabase(Context context) {
        super(context, DATABASE, null, 1);
    }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE scores (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, score INTEGER NOT NULL, elapsed_ms INTEGER NOT NULL, " +
                "created_at INTEGER NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public long insert(String name, int score, long elapsedMs) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("score", score);
        values.put("elapsed_ms", elapsedMs);
        values.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insertOrThrow("scores", null, values);
    }
    public List<Entry> leaderboard(int limit) {
        List<Entry> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,name,score,elapsed_ms FROM scores ORDER BY score DESC, elapsed_ms ASC, id ASC LIMIT "
                        + Math.max(1, Math.min(limit, 100)), null)) {
            while (c.moveToNext()) {
                result.add(new Entry(c.getLong(0), c.getString(1), c.getInt(2), c.getLong(3)));
            }
        }
        return result;
    }
}
