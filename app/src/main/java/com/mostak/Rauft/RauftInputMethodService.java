package com.mostak.Rauft;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public final class RauftInputMethodService extends InputMethodService {
    private static final int TEAL = Color.rgb(0, 58, 56);
    private static final int TEXT = Color.rgb(232, 245, 240);
    private static final int ACCENT = Color.rgb(24, 215, 160);
    private final Handler handler = new Handler();
    private InputConnection connection;
    private SpeechRecognizer speech;
    private TextView voiceKey;
    private TextView languageKey;
    private LinearLayout board;
    private String mode = "English";
    private boolean shifted;
    private boolean deleting;

    private final Runnable deleteLoop = new Runnable() {
        @Override public void run() {
            if (!deleting) return;
            delete();
            handler.postDelayed(this, 55);
        }
    };

    private int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + .5f); }

    @Override public View onCreateInputView() {
        connection = getCurrentInputConnection();
        return makeBoard();
    }

    private LinearLayout makeBoard() {
        board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(5), dp(3), dp(5), dp(3));
        board.setBackgroundColor(TEAL);
        addToolbar();
        addSuggestions();
        addLetters(board, mode.equals("বাংলা") ? "অআইঈউঊএঐওঔ" : "1234567890", 19);
        addLetters(board, mode.equals("বাংলা") ? "কখগঘঙচছজঝঞ" : "qwertyuiop", 20);
        addLetters(board, mode.equals("বাংলা") ? "টঠডঢণতথদধন" : "asdfghjkl", 20);
        addLetterActions();
        addBottomRow();
        return board;
    }

    private void refreshBoard() {
        setInputView(makeBoard());
    }

    private void addToolbar() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        addTool(row, "◌", v -> clearComposition());
        addTool(row, "☺", v -> commit("😊"));
        addTool(row, "▣", v -> context(android.R.id.paste));
        addTool(row, "▤", v -> context(android.R.id.copy));
        addTool(row, "⌨", v -> showPicker());
        addTool(row, "123", v -> commit("#"));
        addTool(row, "✦", v -> cycleMode());
        addTool(row, "•••", v -> context(android.R.id.selectAll));
        voiceKey = key("🎙", 18);
        voiceKey.setTextColor(ACCENT);
        voiceKey.setContentDescription("Voice typing");
        voiceKey.setOnClickListener(v -> toggleVoice());
        row.addView(voiceKey, cellParams(1, 34));
        board.addView(row);

        languageKey = key(mode, 11);
        languageKey.setTextColor(ACCENT);
        languageKey.setOnClickListener(v -> cycleMode());
        board.addView(languageKey, new LinearLayout.LayoutParams(-1, dp(22)));
    }

    private void addTool(LinearLayout row, String label, View.OnClickListener action) {
        TextView item = key(label, 14);
        item.setOnClickListener(action);
        row.addView(item, cellParams(1, 34));
    }

    private void addSuggestions() {
        LinearLayout suggestions = new LinearLayout(this);
        suggestions.setGravity(Gravity.CENTER);
        suggestions.setPadding(dp(3), 0, dp(3), 0);
        String[] words = suggestionsFor("");
        for (String word : words) {
            TextView item = new TextView(this);
            item.setText(word);
            item.setTextColor(TEXT);
            item.setTextSize(13);
            item.setGravity(Gravity.CENTER);
            item.setOnClickListener(v -> replaceCurrentWord(((TextView) v).getText().toString()));
            suggestions.addView(item, cellParams(1, 27));
        }
        board.addView(suggestions);
    }

    private void addLetters(LinearLayout parent, String letters, float size) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        for (int i = 0; i < letters.length(); i++) {
            String letter = letters.substring(i, i + 1);
            TextView item = key(letter, size);
            item.setOnClickListener(v -> {
                String out = ((TextView) v).getText().toString();
                commit(shifted && mode.equals("English") ? out.toUpperCase(Locale.US) : out);
            });
            addShortcut(item, letter);
            row.addView(item, cellParams(1, 43));
        }
        board.addView(row);
    }

    private void addLetterActions() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        TextView shift = key("⇧", 19);
        shift.setOnClickListener(v -> {
            shifted = !shifted;
            ((TextView) v).setTextColor(shifted ? ACCENT : TEXT);
        });
        row.addView(shift, cellParams(1.15f, 45));
        String letters = mode.equals("বাংলা") ? "পফবভমযরলশস" : "zxcvbnm";
        for (int i = 0; i < letters.length(); i++) {
            String letter = letters.substring(i, i + 1);
            TextView item = key(letter, 20);
            item.setOnClickListener(v -> commit(shifted ? ((TextView) v).getText().toString().toUpperCase(Locale.US)
                    : ((TextView) v).getText().toString()));
            addShortcut(item, letter);
            row.addView(item, cellParams(1, 45));
        }
        TextView backspace = key("⌫", 20);
        backspace.setOnClickListener(v -> delete());
        backspace.setOnLongClickListener(v -> {
            deleting = true;
            delete();
            handler.postDelayed(deleteLoop, 55);
            return true;
        });
        backspace.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                deleting = false;
                handler.removeCallbacks(deleteLoop);
            }
            return false;
        });
        row.addView(backspace, cellParams(1.15f, 45));
        board.addView(row);
    }

    private void addBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        addAction(row, "?123", 1.25f, v -> commit("?"));
        addAction(row, ",", 1, v -> commit(","));
        addAction(row, mode, 3.6f, v -> commit(" "));
        addAction(row, ".", 1, v -> commit("."));
        addAction(row, "↵", 1.25f, v -> sendEnter());
        board.addView(row);
    }

    private void addAction(LinearLayout row, String label, float weight, View.OnClickListener action) {
        TextView item = key(label, label.length() > 1 ? 14 : 20);
        item.setOnClickListener(action);
        row.addView(item, cellParams(weight, 47));
    }

    private void addShortcut(TextView item, String label) {
        if (mode.equals("English") && (label.equals("x") || label.equals("c") || label.equals("v") || label.equals("a"))) {
            item.setOnLongClickListener(v -> {
                if (label.equals("x")) context(android.R.id.cut);
                else if (label.equals("c")) context(android.R.id.copy);
                else if (label.equals("v")) context(android.R.id.paste);
                else context(android.R.id.selectAll);
                return true;
            });
        }
    }

    private LinearLayout.LayoutParams cellParams(float weight, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(height), weight);
        p.setMargins(dp(2), dp(1), dp(2), dp(1));
        return p;
    }

    private TextView key(String label, float size) {
        TextView item = new TextView(this);
        item.setText(label);
        item.setTextSize(size);
        item.setTextColor(TEXT);
        item.setGravity(Gravity.CENTER);
        item.setTypeface(Typeface.DEFAULT);
        item.setBackgroundResource(com.mostak.Rauft.R.drawable.key_background);
        item.setSoundEffectsEnabled(true);
        item.setHapticFeedbackEnabled(true);
        item.setContentDescription(label);
        return item;
    }

    private void commit(String text) {
        if (connection == null) connection = getCurrentInputConnection();
        if (connection != null) {
            connection.commitText(text, 1);
            updateSuggestions();
        }
    }

    private void delete() {
        if (connection != null) {
            connection.deleteSurroundingText(1, 0);
            updateSuggestions();
        }
    }

    private void context(int action) {
        if (connection != null) connection.performContextMenuAction(action);
    }

    private void clearComposition() {
        if (connection != null) connection.finishComposingText();
    }

    private void sendEnter() {
        if (connection != null) connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
    }

    private void showPicker() {
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.showInputMethodPicker();
    }

    private void cycleMode() {
        mode = mode.equals("English") ? "বাংলা" : mode.equals("বাংলা") ? "Banglish" : "English";
        shifted = false;
        refreshBoard();
    }

    private String currentWord() {
        if (connection == null) return "";
        CharSequence before = connection.getTextBeforeCursor(40, 0);
        if (before == null) return "";
        String text = before.toString();
        int end = text.length();
        int start = end;
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) start--;
        return text.substring(start, end);
    }

    private String[] suggestionsFor(String ignored) {
        if (mode.equals("বাংলা")) return new String[]{"আমি", "ভালো", "আছি"};
        if (mode.equals("Banglish")) return new String[]{"ami", "bhalo", "achi"};
        return new String[]{"the", "and", "you"};
    }

    private void replaceCurrentWord(String replacement) {
        if (connection == null) return;
        String word = currentWord();
        if (!word.isEmpty()) connection.deleteSurroundingText(word.length(), 0);
        connection.commitText(replacement + " ", 1);
        refreshBoard();
    }

    private void updateSuggestions() {
        // Keep the strip compact; rebuilding is intentional so it also works in old IMEs.
        if (board != null) {
            View old = board.getChildAt(2);
            if (old != null) board.removeViewAt(2);
            LinearLayout suggestions = new LinearLayout(this);
            suggestions.setGravity(Gravity.CENTER);
            for (String word : suggestionsFor(currentWord())) {
                TextView item = key(word, 13);
                item.setOnClickListener(v -> replaceCurrentWord(((TextView) v).getText().toString()));
                suggestions.addView(item, cellParams(1, 27));
            }
            board.addView(suggestions, 2);
        }
    }

    private void toggleVoice() {
        if (speech != null) {
            speech.stopListening();
            stopSpeech();
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            voiceKey.setText("Grant mic");
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(open);
            return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            voiceKey.setText("No voice");
            return;
        }
        speech = SpeechRecognizer.createSpeechRecognizer(this);
        speech.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle b) { voiceKey.setText("●"); }
            @Override public void onBeginningOfSpeech() { }
            @Override public void onRmsChanged(float r) { }
            @Override public void onBufferReceived(byte[] b) { }
            @Override public void onEndOfSpeech() { voiceKey.setText("…"); }
            @Override public void onError(int e) { stopSpeech(); }
            @Override public void onResults(Bundle b) { results(b, true); stopSpeech(); }
            @Override public void onPartialResults(Bundle b) { results(b, false); }
            @Override public void onEvent(int t, Bundle b) { }
        });
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, mode.equals("বাংলা") ? "bn-BD" : "en-US");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        speech.startListening(intent);
    }

    private void results(Bundle data, boolean finalResult) {
        ArrayList<String> list = data.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list == null || list.isEmpty() || connection == null) return;
        String text = list.get(0);
        connection.setComposingText(text, 1);
        if (finalResult) connection.commitText(text + " ", 1);
    }

    private void stopSpeech() {
        if (speech != null) {
            speech.destroy();
            speech = null;
        }
        if (voiceKey != null) voiceKey.setText("🎙");
    }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        connection = getCurrentInputConnection();
    }

    @Override public void onDestroy() {
        deleting = false;
        handler.removeCallbacks(deleteLoop);
        stopSpeech();
        super.onDestroy();
    }
}
