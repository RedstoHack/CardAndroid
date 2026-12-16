package protect.card_locker;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

/**
 * Per-card display sizes (in percent) for the card view screen:
 * barcode/QR width and height, and card header (cover) width and height.
 * 100 means "default look" (the previous behaviour of the app).
 */
public final class CardSizePrefs {
    private static final String PREFS_NAME = "card_sizes";

    public static final int INDEX_BARCODE_WIDTH = 0;
    public static final int INDEX_BARCODE_HEIGHT = 1;
    public static final int INDEX_HEADER_WIDTH = 2;
    public static final int INDEX_HEADER_HEIGHT = 3;
    public static final int COUNT = 4;

    public static final int MIN = 20;
    public static final int DEFAULT = 100;

    private static final String[] KEYS = {"bw", "bh", "hw", "hh"};

    private CardSizePrefs() {
    }

    public static int maxFor(int index) {
        // Widths may go up to 150% so the card/cover can stretch almost to the screen edges
        // (the real width is additionally capped to the screen width when displayed).
        return index == INDEX_BARCODE_HEIGHT ? 100 : 150;
    }

    @NonNull
    public static int[] defaults() {
        int[] sizes = new int[COUNT];
        for (int i = 0; i < COUNT; i++) {
            sizes[i] = DEFAULT;
        }
        return sizes;
    }

    public static boolean isDefault(@NonNull int[] sizes) {
        for (int i = 0; i < COUNT; i++) {
            if (sizes[i] != DEFAULT) {
                return false;
            }
        }
        return true;
    }

    @NonNull
    public static int[] load(@NonNull Context context, int cardId) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int[] sizes = new int[COUNT];
        for (int i = 0; i < COUNT; i++) {
            int value = prefs.getInt(cardId + "_" + KEYS[i], DEFAULT);
            sizes[i] = Math.max(MIN, Math.min(maxFor(i), value));
        }
        return sizes;
    }

    public static void save(@NonNull Context context, int cardId, @NonNull int[] sizes) {
        SharedPreferences.Editor editor = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        for (int i = 0; i < COUNT; i++) {
            editor.putInt(cardId + "_" + KEYS[i], Math.max(MIN, Math.min(maxFor(i), sizes[i])));
        }
        editor.apply();
    }

    public static boolean loadShowBottomBar(@NonNull Context context, int cardId) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(cardId + "_bottombar", true);
    }

    public static void saveShowBottomBar(@NonNull Context context, int cardId, boolean show) {
        context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(cardId + "_bottombar", show).apply();
    }
}
