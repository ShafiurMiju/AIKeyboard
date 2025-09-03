package com.aikeyboard;

import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.os.Vibrator;
import android.content.Context;
import android.os.VibrationEffect;
import android.os.Build;
import android.view.LayoutInflater;

// Import the R class for resource access
import com.aikeyboard.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BengaliKeyboardService extends InputMethodService {

    private LinearLayout keyboardLayout;
    private boolean isBengaliMode = true;
    private Vibrator vibrator;

    // Bengali keyboard keys layout
    private final String[][] bengaliKeys = {
            {"১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"},
            {"া", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ", "ঁ"},
            {"অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"},
            {"ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ"},
            {"ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন"},
            {"প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ"},
            {"স", "হ", "ড়", "ঢ়", "য়", "ং", "ঃ", "।", "॥", ""}
    };

    // English keyboard keys layout
    private final String[][] englishKeys = {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l", ""},
            {"z", "x", "c", "v", "b", "n", "m", ",", ".", ""}
    };

    @Override
    public View onCreateInputView() {
        // Initialize vibrator service
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        
        // Inflate the keyboard layout
        View keyboardView = LayoutInflater.from(this).inflate(R.layout.keyboard_layout, null);
        
        // Get the keyboard layout container
        keyboardLayout = keyboardView.findViewById(R.id.keyboardLayout);
        
        // Set up the keyboard switch mode button
        Button switchModeButton = keyboardView.findViewById(R.id.switchMode);
        switchModeButton.setOnClickListener(v -> {
            isBengaliMode = !isBengaliMode;
            switchModeButton.setText(isBengaliMode ? "EN" : "বাংলা");
            createKeyboardLayout();
            vibrateOnKeyPress();
        });
        
        // Set up space key
        Button spaceKey = keyboardView.findViewById(R.id.spaceKey);
        spaceKey.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.commitText(" ", 1);
            }
            vibrateOnKeyPress();
        });
        
        // Set up backspace key
        Button backspaceKey = keyboardView.findViewById(R.id.backspaceKey);
        backspaceKey.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                CharSequence selectedText = ic.getSelectedText(0);
                if (TextUtils.isEmpty(selectedText)) {
                    ic.deleteSurroundingText(1, 0);
                } else {
                    ic.commitText("", 1);
                }
            }
            vibrateOnKeyPress();
        });
        
        // Set up enter key
        Button enterKey = keyboardView.findViewById(R.id.enterKey);
        enterKey.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.commitText("\n", 1);
            }
            vibrateOnKeyPress();
        });
        
        // Create initial keyboard layout
        createKeyboardLayout();
        
        return keyboardView;
    }

    private void createKeyboardLayout() {
        // Clear existing keyboard rows
        keyboardLayout.removeAllViews();
        
        // Get the key layout based on current mode
        String[][] keys = isBengaliMode ? bengaliKeys : englishKeys;
        
        // Create rows and add keys
        for (String[] row : keys) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            
            for (String key : row) {
                if (!TextUtils.isEmpty(key)) {
                    Button keyButton = new Button(this);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            0,
                            100,
                            1.0f);
                    params.setMargins(4, 4, 4, 4);
                    keyButton.setLayoutParams(params);
                    keyButton.setText(key);
                    keyButton.setTextSize(18);
                    
                    // Check if this is a special key
                    boolean isSpecialKey = key.equals("SHIFT") || 
                                          key.equals("BACKSPACE") || 
                                          key.equals("ENTER") || 
                                          key.equals("EN") || 
                                          key.equals("বাংলা");
                    
                    // Apply the appropriate style
                    if (isSpecialKey) {
                        keyButton.setBackgroundResource(R.drawable.keyboard_special_key_background);
                        keyButton.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    } else {
                        keyButton.setBackgroundResource(R.drawable.keyboard_key_background);
                        keyButton.setTextColor(getResources().getColor(android.R.color.black));
                    }
                    
                    keyButton.setOnClickListener(v -> {
                        InputConnection ic = getCurrentInputConnection();
                        if (ic != null) {
                            ic.commitText(key, 1);
                        }
                        vibrateOnKeyPress();
                    });
                    
                    rowLayout.addView(keyButton);
                }
            }
            
            keyboardLayout.addView(rowLayout);
        }
    }
    
    private void vibrateOnKeyPress() {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(20);
            }
        }
    }
}
