package com.kohler.chessai.history;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.UUID;

/**
 * Local, private match journal. Stockfish still calculates from the current FEN;
 * this database preserves the sequence of confirmed positions and recommendations.
 */
public final class GameHistoryStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "kohler_chess_history.db";
    private static final int DB_VERSION = 1;
    private static final String PREFS = "kohler_chess_history";
    private static final String KEY_GAME_ID = "active_game_id";

    private final Context appContext;

    public GameHistoryStore(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        appContext = context.getApplicationContext();
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE positions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "game_id TEXT NOT NULL," +
                "ply INTEGER NOT NULL," +
                "mover TEXT NOT NULL," +
                "move_kind TEXT NOT NULL," +
                "fen TEXT NOT NULL," +
                "created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX positions_game_ply ON positions(game_id, ply)");
        db.execSQL("CREATE TABLE recommendations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "game_id TEXT NOT NULL," +
                "ply INTEGER NOT NULL," +
                "fen TEXT NOT NULL," +
                "uci TEXT NOT NULL," +
                "evaluation TEXT NOT NULL," +
                "created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX recommendations_game_ply ON recommendations(game_id, ply)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Versioned migrations can be added here without deleting match history.
    }

    public synchronized void startNewGame() {
        String id = UUID.randomUUID().toString();
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_GAME_ID, id).apply();
    }

    private String gameId() {
        String id = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_GAME_ID, null);
        if (id == null) {
            startNewGame();
            return gameId();
        }
        return id;
    }

    public synchronized void recordPosition(int ply, String mover, String kind, String fen) {
        if (fen == null || fen.trim().isEmpty()) return;
        ContentValues v = new ContentValues();
        v.put("game_id", gameId());
        v.put("ply", ply);
        v.put("mover", mover == null ? "UNKNOWN" : mover);
        v.put("move_kind", kind == null ? "UNKNOWN" : kind);
        v.put("fen", fen);
        v.put("created_at", System.currentTimeMillis());
        getWritableDatabase().insert("positions", null, v);
    }

    public synchronized void recordRecommendation(int ply, String fen, String uci, String evaluation) {
        if (fen == null || uci == null || uci.length() < 4) return;
        ContentValues v = new ContentValues();
        v.put("game_id", gameId());
        v.put("ply", ply);
        v.put("fen", fen);
        v.put("uci", uci);
        v.put("evaluation", evaluation == null ? "" : evaluation);
        v.put("created_at", System.currentTimeMillis());
        getWritableDatabase().insert("recommendations", null, v);
    }
}
