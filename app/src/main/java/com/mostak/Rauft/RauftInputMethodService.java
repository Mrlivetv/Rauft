package com.mostak.Rauft;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class RauftInputMethodService extends InputMethodService {
    private int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + .5f); }
    private InputConnection connection;

    @Override public View onCreateInputView() {
        connection = getCurrentInputConnection();
        LinearLayout board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(5), dp(7), dp(5), dp(5));
        board.setBackgroundColor(Color.rgb(0, 58, 56));
        addToolbar(board);
        addRow(board, "1234567890");
        addRow(board, "qwertyuiop");
        addRow(board, "asdfghjkl");
        addBottomRow(board);
        return board;
    }

    private void addToolbar(LinearLayout board) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        String[] labels = {"◌", "☺", "▣", "▤", "⌨", "123", "✦", "•••", "♩"};
        for (String label : labels) {
            TextView key = key(label, 12);
            key.setTextColor(Color.rgb(232, 245, 240));
            row.addView(key, new LinearLayout.LayoutParams(0, dp(42), 1));
        }
        board.addView(row);
    }

    private void addRow(LinearLayout board, String letters) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        for (int i = 0; i < letters.length(); i++) {
            String letter = letters.substring(i, i + 1);
            TextView key = key(letter, 22);
            key.setOnClickListener(v -> commit(((TextView) v).getText().toString()));
            row.addView(key, new LinearLayout.LayoutParams(0, dp(54), 1));
        }
        board.addView(row);
    }

    private void addBottomRow(LinearLayout board) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        addAction(row, "?123", 1, v -> commit("?"));
        addAction(row, "⇧", 1, v -> { });
        addAction(row, "space", 3, v -> commit(" "));
        addAction(row, "⌫", 1, v -> {
            if (connection != null) connection.deleteSurroundingText(1, 0);
        });
        board.addView(row);
    }

    private void addAction(LinearLayout row, String text, int weight, View.OnClickListener listener) {
        TextView key = key(text, text.equals("space") ? 15 : 17);
        key.setOnClickListener(listener);
        row.addView(key, new LinearLayout.LayoutParams(0, dp(58), weight));
    }

    private TextView key(String text, float size) {
        TextView key = new TextView(this);
        key.setText(text);
        key.setTextSize(size);
        key.setTextColor(Color.rgb(230, 242, 238));
        key.setGravity(Gravity.CENTER);
        key.setTypeface(android.graphics.Typeface.DEFAULT);
        key.setPadding(dp(2), dp(2), dp(2), dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb(185, 0, 25, 25));
        bg.setCornerRadius(dp(6));
        key.setBackground(bg);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        key.setLayoutParams(p);
        return key;
    }

    private void commit(String text) {
        if (connection == null) connection = getCurrentInputConnection();
        if (connection != null) connection.commitText(text, 1);
    }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        connection = getCurrentInputConnection();
    }
}
