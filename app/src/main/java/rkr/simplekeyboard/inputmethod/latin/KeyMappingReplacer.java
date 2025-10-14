package rkr.simplekeyboard.inputmethod.latin;

import android.content.Context;
import android.text.TextUtils;
import android.view.inputmethod.InputConnection;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class KeyMappingReplacer {
    private static final int MAX_LOOKBACK = 64;
    private static final Set<Character> SEPARATORS = new HashSet<>(Arrays.asList(
            ' ', '\n', '\t', '.', ',', '!', '?', ';', ':', ')', ']', '}', '"', '\''
    ));

    private static String lastOriginalToken = null;
    private static String lastReplacement = null;
    private static long lastReplaceTimeMs = 0;

    public static boolean isSeparator(int primaryCode) {
        char c = (char) primaryCode;
        return SEPARATORS.contains(c);
    }

    public static boolean handleSeparator(Context ctx, InputConnection ic, int primaryCode) {
        if (ic == null) return false;
        CharSequence before = ic.getTextBeforeCursor(MAX_LOOKBACK, 0);
        if (TextUtils.isEmpty(before)) return false;

        int end = before.length();
        int start = findTokenStart(before);
        if (start < 0 || start >= end) return false;

        String token = before.subSequence(start, end).toString();
        if (!token.startsWith("/")) return false;

        String mapped = new KeyMappingStore(ctx).get(token);
        if (mapped == null) return false;

        ic.deleteSurroundingText(token.length(), 0);
        ic.commitText(mapped, 1);
        ic.commitText(String.valueOf((char) primaryCode), 1);

        lastOriginalToken = token;
        lastReplacement = mapped;
        lastReplaceTimeMs = System.currentTimeMillis();
        return true;
    }

    public static boolean handleMaybeUndoOnBackspace(InputConnection ic) {
        if (ic == null || lastReplacement == null || lastOriginalToken == null) return false;
        if (System.currentTimeMillis() - lastReplaceTimeMs > 5000) {
            clearUndo();
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(lastReplacement.length(), 0);
        if (before != null && before.toString().equals(lastReplacement)) {
            ic.deleteSurroundingText(lastReplacement.length(), 0);
            ic.commitText(lastOriginalToken, 1);
            clearUndo();
            return true;
        }
        return false;
    }

    private static void clearUndo() {
        lastOriginalToken = null;
        lastReplacement = null;
        lastReplaceTimeMs = 0;
    }

    private static int findTokenStart(CharSequence before) {
        int i = before.length() - 1;
        for (; i >= 0; i--) {
            char c = before.charAt(i);
            if (Character.isWhitespace(c) || SEPARATORS.contains(c)) {
                return i + 1;
            }
        }
        return 0;
    }
}

