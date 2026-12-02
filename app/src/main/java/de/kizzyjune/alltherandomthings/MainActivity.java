package de.kizzyjune.alltherandomthings;

import android.content.SharedPreferences;

import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.PrintWriter;
import java.io.StringWriter;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public final class MainActivity extends AppCompatActivity {
    private final String PREFERENCES_NAME = "conf";
    private final String YES_VALUE_KEY = "yes_value";
    private final String NO_VALUE_KEY = "no_value";
    private final String DARK_MODE_KEY = "dark_mode";
    private static final String VERSION = "Beta 1.0";

    private boolean firstGen = true;

    private boolean skipNumRangeWindow = true;

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        try {
            final SharedPreferences preferences =
                    getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
            AppCompatDelegate.setDefaultNightMode(preferences.getBoolean(DARK_MODE_KEY, false)
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
            super.onCreate(savedInstanceState);
            WindowCompat.enableEdgeToEdge(getWindow());
            setContentView(R.layout.activity_main);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                try {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                } catch (final Throwable t) {
                    handleThrowable(t);
                }
                return insets;
            });
            final TextView answerText = findViewById(R.id.resultTextView);
            final Button genBoolButton = findViewById(R.id.button);
            genBoolButton.setOnClickListener(v -> catchThrowable(() -> {
                boolean answerYes = ThreadLocalRandom.current().nextBoolean();
                final String key = answerYes ? YES_VALUE_KEY : NO_VALUE_KEY;
                final String defaultValue = answerYes
                        ? getString(R.string.default_yes)
                        : getString(R.string.default_no);
                answerText.setText(getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                        .getString(key, defaultValue));
                if (!firstGen) {
                    Toast.makeText(this, R.string.new_boolean_generated, Toast.LENGTH_SHORT).show();
                }
                if (firstGen) firstGen = false;
            }));

            final Button genNumButton = findViewById(R.id.button3);
            genNumButton.setOnClickListener(v -> catchThrowable(() -> {
                if (skipNumRangeWindow) {
                    answerText.setText(Long.toString(ThreadLocalRandom.current().nextLong()));
                    if (!firstGen) {
                        Toast.makeText(this, R.string.new_long_generated, Toast.LENGTH_SHORT).show();
                    }
                    if (firstGen) firstGen = false;
                    skipNumRangeWindow = false;
                    return;
                }

                getRange(objz -> catchThrowable(() -> {
                    final long value;
                    if (Boolean.TRUE.equals(objz[0])) {
                        final long max = Long.parseLong(objz[2].toString());
                        if (max == Long.MAX_VALUE) {
                            value = ThreadLocalRandom.current().nextLong(Long.parseLong(objz[1].toString()), Long.MAX_VALUE);
                        }
                        else {
                            value = ThreadLocalRandom.current().nextLong(Long.parseLong(objz[1].toString()), max + 1);
                        }
                    } else {
                        value = ThreadLocalRandom.current().nextLong();
                    }
                    answerText.setText(Long.toString(value));
                    if (!firstGen) {
                        Toast.makeText(this, R.string.new_long_generated, Toast.LENGTH_SHORT).show();
                    }
                    firstGen = false;
                }));
            }));

            if (ThreadLocalRandom.current().nextBoolean()) {
                genBoolButton.performClick();
                skipNumRangeWindow = false;
            }
            else genNumButton.performClick();

            final Button configButton = findViewById(R.id.button2);
            configButton.setOnClickListener(v -> catchThrowable(this::showConfigDialogue));

            makeToast(VERSION,true);
        } catch (final Throwable t) {
            handleThrowable(t);
        }
    }

    private void showConfigDialogue() {
        final View dialogueView = LayoutInflater.from(this).inflate(R.layout.conf, null);
        final EditText yesString = dialogueView.findViewById(R.id.edit_string_one);
        final EditText noString = dialogueView.findViewById(R.id.edit_string_two);
        final Button darkModeButton = dialogueView.findViewById(R.id.dark_mode_button);
        final SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
        yesString.setText(preferences.getString(YES_VALUE_KEY, getString(R.string.default_yes)));
        noString.setText(preferences.getString(NO_VALUE_KEY, getString(R.string.default_no)));
        updateDarkModeButton(darkModeButton, preferences.getBoolean(DARK_MODE_KEY, false));
        darkModeButton.setOnClickListener(v -> catchThrowable(() -> {
            final boolean darkModeEnabled = !preferences.getBoolean(DARK_MODE_KEY, false);
            preferences.edit().putBoolean(DARK_MODE_KEY, darkModeEnabled).apply();
            updateDarkModeButton(darkModeButton, darkModeEnabled);
            AppCompatDelegate.setDefaultNightMode(darkModeEnabled
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        }));

        final AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.config_title)
                .setView(dialogueView)
                .setPositiveButton(R.string.apply, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialogue.setOnShowListener(d -> catchThrowable(() ->
                dialogue.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                        catchThrowable(() -> {
                            preferences.edit()
                                    .putString(YES_VALUE_KEY, yesString.getText().toString().trim())
                                    .putString(NO_VALUE_KEY, noString.getText().toString().trim())
                                    .apply();
                            dialogue.dismiss();
                        }))));
        dialogue.show();
    }

    private void getRange(final Consumer<Object[]> onRangeSelected) {
        final Object[] objz = new Object[3];
        final View dialogueView = LayoutInflater.from(this).inflate(R.layout.ask_if_range, null);
        final AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                .setView(dialogueView)
                .create();
        final Button yesButton = dialogueView.findViewById(R.id.button5);
        final Button noButton = dialogueView.findViewById(R.id.button6);

        yesButton.setOnClickListener(v -> catchThrowable(() -> {
            dialogue.dismiss();
            getRange2(range -> {
                objz[0] = true;
                objz[1] = range[0];
                objz[2] = range[1];
                onRangeSelected.accept(objz);
            });
        }));
        noButton.setOnClickListener(v -> {
            objz[0] = false;
            objz[1] = null;
            objz[2] = null;
            dialogue.dismiss();
            catchThrowable(() -> onRangeSelected.accept(objz));
        });
        dialogue.show();
    }

    private void getRange2(final Consumer<long[]> onRangeEntered) {
        final View dialogueView = LayoutInflater.from(this).inflate(R.layout.numrange, null);
        final EditText firstString = dialogueView.findViewById(R.id.numrange_min);
        final EditText secondString = dialogueView.findViewById(R.id.numrange_max);
        final Button applyButton = dialogueView.findViewById(R.id.button7);
        final AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.numrange_title)
                .setView(dialogueView)
                .setNegativeButton(R.string.cancel, null)
                .create();
        final long[] range = new long[2];
        applyButton.setOnClickListener(v -> catchThrowable(() -> {
            try {
                range[0] = Long.parseLong(firstString.getText().toString().trim());
                range[1] = Long.parseLong(secondString.getText().toString().trim());
            } catch (final NumberFormatException e) {
                dialogue.hide();
                throw new ErrDialogueThrowable("Enter valid whole numbers\n(Not below " + Long.MIN_VALUE + " and not above " + Long.MAX_VALUE);
            }
            if (range[0] > range[1]) {
                dialogue.hide();
                throw new ErrDialogueThrowable("Minimum must not exceed maximum");
            }
            dialogue.dismiss();
            onRangeEntered.accept(range);
        }));
        dialogue.show();
    }

    private static void updateDarkModeButton(final Button button, final boolean darkModeEnabled) {
        button.setText(darkModeEnabled
                ? R.string.dark_mode_disable
                : R.string.dark_mode_enable);
    }

    private void catchThrowable(final Runnable action) {
        try {
            action.run();
        } catch (final Throwable t) {
            handleThrowable(t);
        }
    }

    private void makeToast(final String in, final boolean Long) {
        Toast.makeText(this,in,Long ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
    }

    private void handleThrowable(final Throwable t) {
        if (t.getClass().equals(ErrDialogueThrowable.class)) {
            final View dialogueView = LayoutInflater.from(this).inflate(R.layout.err, null);
            final TextView errText = dialogueView.findViewById(R.id.textView3);
            final Button exitButton = dialogueView.findViewById(R.id.button4);
            errText.setText(t.getMessage());
            final AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.crash_dialog_title)
                    .setView(dialogueView)
                    .setCancelable(false)
                    .create();
            exitButton.setOnClickListener(v -> dialogue.hide());
            dialogue.show();
            return;
        }
        final StringWriter sw = new StringWriter();
        final PrintWriter pw = new PrintWriter(sw);
        t.printStackTrace(pw);
        final View dialogueView = LayoutInflater.from(this).inflate(R.layout.crash, null);
        final TextView crashText = dialogueView.findViewById(R.id.textView3);
        final Button exitButton = dialogueView.findViewById(R.id.button4);
        crashText.setText(sw.toString());

        final AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.crash_dialog_title)
                .setView(dialogueView)
                .setCancelable(false)
                .create();
        exitButton.setOnClickListener(v -> finish());
        dialogue.show();
    }

    private static final class ErrDialogueThrowable extends RuntimeException {
        // Omg Kizzy writing a comment!
        // Anyway, throw this throwable to show a message box
        private ErrDialogueThrowable(final String in) {
            super(in);
        }
    }
}