package com.mostak.Rauft;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

/** A deliberately small, offline-first keyboard. Voice recognition uses Android's
 * configured speech service; Rauft never sends text to its own server. */
public final class RauftInputMethodService extends InputMethodService {
    private static final int TEAL = Color.rgb(0, 58, 56);
    private static final int TEXT = Color.rgb(232, 245, 240);
    private InputConnection connection;
    private SpeechRecognizer speech;
    private TextView voiceKey;
    private String mode = "English";
    private boolean shifted;

    private int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + .5f); }

    @Override public View onCreateInputView() {
        connection = getCurrentInputConnection();
        LinearLayout board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(5), dp(5), dp(5), dp(4));
        board.setBackgroundColor(TEAL);
        addToolbar(board);
        addLetters(board, "1234567890", 20);
        addLetters(board, "qwertyuiop", 21);
        addLetters(board, "asdfghjkl", 21);
        addLetterActions(board);
        addBottomRow(board);
        return board;
    }

    private void addToolbar(LinearLayout board) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        String[] labels = {"◌", "☺", "▣", "▤", "⌨", "123", "✦", "•••"};
        for (String label : labels) {
            TextView item = key(label, 13);
            item.setTextColor(TEXT);
            row.addView(item, new LinearLayout.LayoutParams(0, dp(40), 1));
        }
        voiceKey = key("🎙", 19);
        voiceKey.setTextColor(Color.rgb(24, 215, 160));
        voiceKey.setContentDescription("Voice typing");
        voiceKey.setOnClickListener(v -> toggleVoice());
        row.addView(voiceKey, new LinearLayout.LayoutParams(0, dp(40), 1));
        board.addView(row);

        TextView language = key(mode, 12);
        language.setTextColor(Color.rgb(24, 215, 160));
        language.setOnClickListener(v -> {
            mode = mode.equals("English") ? "বাংলা" : mode.equals("বাংলা") ? "Banglish" : "English";
            language.setText(mode);
        });
        board.addView(language, new LinearLayout.LayoutParams(-1, dp(24)));
    }

    private void addLetters(LinearLayout board, String letters, float size) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        for (int i = 0; i < letters.length(); i++) {
            String letter = letters.substring(i, i + 1);
            TextView item = key(letter, size);
            item.setOnClickListener(v -> commit(shifted ? ((TextView) v).getText().toString().toUpperCase(Locale.US)
                    : ((TextView) v).getText().toString()));
            row.addView(item, cellParams(1, 48));
        }
        board.addView(row);
    }

    private void addLetterActions(LinearLayout board) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        TextView shift = key("⇧", 20);
        shift.setOnClickListener(v -> {
            shifted = !shifted;
            ((TextView) v).setTextColor(shifted ? Color.rgb(24, 215, 160) : TEXT);
        });
        row.addView(shift, cellParams(1.2f, 50));
        for (String letter : "zxcvbnm".split("")) {
            if (letter.isEmpty()) continue;
            TextView item = key(letter, 21);
            item.setOnClickListener(v -> commit(shifted ? ((TextView) v).getText().toString().toUpperCase(Locale.US)
                    : ((TextView) v).getText().toString()));
            row.addView(item, cellParams(1, 50));
        }
        TextView backspace = key("⌫", 20);
        backspace.setOnClickListener(v -> delete());
        row.addView(backspace, cellParams(1.2f, 50));
        board.addView(row);
    }

    private void addBottomRow(LinearLayout board) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        TextView symbols = key("?123", 15);
        symbols.setOnClickListener(v -> commit("?"));
        row.addView(symbols, cellParams(1.3f, 54));
        TextView comma = key(",", 20);
        comma.setOnClickListener(v -> commit(","));
        row.addView(comma, cellParams(1, 54));
        TextView space = key(mode, 15);
        space.setOnClickListener(v -> commit(" "));
        row.addView(space, cellParams(3.8f, 54));
        TextView period = key(".", 20);
        period.setOnClickListener(v -> commit("."));
        row.addView(period, cellParams(1, 54));
        TextView enter = key("↵", 24);
        enter.setOnClickListener(v -> {
            if (connection != null) connection.sendKeyEvent(new android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER));
        });
        row.addView(enter, cellParams(1.3f, 54));
        board.addView(row);
    }

    private LinearLayout.LayoutParams cellParams(float weight, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(height), weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        return p;
    }

    private TextView key(String text, float size) {
        TextView item = new TextView(this);
        item.setText(text);
        item.setTextSize(size);
        item.setTextColor(TEXT);
        item.setGravity(Gravity.CENTER);
        item.setTypeface(Typeface.DEFAULT);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb(190, 0, 25, 25));
        bg.setCornerRadius(dp(7));
        item.setBackground(bg);
        return item;
    }

    private void commit(String text) {
        if (connection == null) connection = getCurrentInputConnection();
        if (connection != null) connection.commitText(text, 1);
    }

    private void delete() {
        if (connection != null) connection.deleteSurroundingText(1, 0);
    }

    private void toggleVoice() {
        if (speech != null) {
            speech.stopListening();
            speech.destroy();
            speech = null;
            voiceKey.setText("🎙");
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
            @Override public void onError(int e) { voiceKey.setText("🎙"); stopSpeech(); }
            @Override public void onResults(Bundle b) { results(b, true); stopSpeech(); }
            @Override public void onPartialResults(Bundle b) { results(b, false); }
            @Override public void onEvent(int t, Bundle b) { }
        });
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, mode.equals("বাংলা") ? "bn-BD" : "en-US");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        speech.startListening(intent);
    }

    private void results(Bundle data, boolean finalResult) {
        ArrayList<String> list = data.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list == null || list.isEmpty() || connection == null) return;
        String text = list.get(0);
        // Banglish deliberately keeps Latin phonetics: “ami bhalo achi” is editable
        // Bangla phonetic typing, while বাংলা mode returns native Bengali script.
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
        stopSpeech();
        super.onDestroy();
    }
}
