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
import android.graphics.Typeface;

// Import the R class for resource access
import com.aikeyboard.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BengaliKeyboardService extends InputMethodService {

    private LinearLayout keyboardLayout;
    private boolean isBengaliMode = true;
    private boolean isShiftEnabled = false;
    private boolean isCapsLockEnabled = false;
    private boolean isSpecialCharsMode = false; // Track if showing special characters
    private boolean shouldCapitalize = true; // Start with capitalization enabled
    private boolean isBengaliShiftEnabled = false; // Track Bengali shift state
    private long lastShiftClickTime = 0;
    private Vibrator vibrator;

    // Bengali keyboard primary keys layout (without shift)
    private final String[][] bengaliKeysPrimary = {
            {"১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"},
            {"া", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ", "ঁ"},
            {"অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"},
            {"ত", "ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ"},
            {"⇧", "ঞ", "থ", "দ", "ধ", "ন", "প", "ফ", "ব", "ভ"}
    };

    // Bengali keyboard secondary keys layout (with shift)
    private final String[][] bengaliKeysSecondary = {
            {"৳", "৺", "৻", "৲", "৴", "৵", "৶", "৷", "৸", "৹"},
            {"়", "ঽ", "্", "।", "॥", "৽", "৾", "৩০", "৺৻", "৲৳"},
            {"য", "র", "ল", "শ", "ষ", "স", "হ", "ড়", "ঢ়", "ম"},
            {"ট", "ঠ", "ড", "ঢ", "ণ", "য়", "ং", "ঃ", "ৎ", "ৠ"},
            {"⇧", "ৡ", "ঌ", "ৢ", "ৣ", "ৰ", "ৱ", "৬৺", "৫৻", "ঽ৽"}
    };

    // English keyboard keys layout - lowercase
    private final String[][] englishKeysLower = {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l", ""},
            {"⇧", "z", "x", "c", "v", "b", "n", "m", ".", ""}
    };

    // English keyboard keys layout - uppercase
    private final String[][] englishKeysUpper = {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"},
            {"A", "S", "D", "F", "G", "H", "J", "K", "L", ""},
            {"⇧", "Z", "X", "C", "V", "B", "N", "M", ".", ""}
    };
    
    // Special characters keyboard layout
    private final String[][] specialCharsKeys = {
            {"!", "@", "#", "$", "%", "^", "&", "*", "(", ")"},
            {"-", "_", "=", "+", "[", "]", "{", "}", "|", "\\"},
            {";", ":", "'", "\"", ",", ".", "<", ">", "/", "?"},
            {"~", "`", "€", "£", "¥", "₹", "©", "®", "™", "✓"}
    };

    @Override
    public View onCreateInputView() {
        // Initialize vibrator service
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        
        // Initialize with capitalization enabled
        shouldCapitalize = true;
        
        // Inflate the keyboard layout
        View keyboardView = LayoutInflater.from(this).inflate(R.layout.keyboard_layout, null);
        
        // Get the keyboard layout container
        keyboardLayout = keyboardView.findViewById(R.id.keyboardLayout);
        
        // Set up the special characters button
        Button specialCharsKey = keyboardView.findViewById(R.id.specialCharsKey);
        specialCharsKey.setOnClickListener(v -> {
            applyButtonPressEffect((Button)v);
            isSpecialCharsMode = !isSpecialCharsMode; // Toggle special characters mode
            specialCharsKey.setText(isSpecialCharsMode ? (isBengaliMode ? "বাংলা" : "ABC") : "!@#");
            createKeyboardLayout();
            vibrateOnKeyPress();
        });
        
        // Set up the keyboard switch mode button
        Button switchModeButton = keyboardView.findViewById(R.id.switchMode);
        switchModeButton.setOnClickListener(v -> {
            applyButtonPressEffect((Button)v);
            isBengaliMode = !isBengaliMode;
            isShiftEnabled = false; // Reset shift state when switching keyboard modes
            isCapsLockEnabled = false; // Reset caps lock when switching keyboard modes
            isBengaliShiftEnabled = false; // Reset Bengali shift state when switching modes
            // Don't reset special chars mode when switching languages
            // isSpecialCharsMode = false; 
            // Update the special chars button text based on language and mode
            specialCharsKey.setText(isSpecialCharsMode ? (isBengaliMode ? "বাংলা" : "ABC") : "!@#");
            switchModeButton.setText(isBengaliMode ? "EN" : "বাংলা");
            createKeyboardLayout();
            vibrateOnKeyPress();
        });
        
        // Set up space key
        Button spaceKey = keyboardView.findViewById(R.id.spaceKey);
        spaceKey.setOnClickListener(v -> {
            applyButtonPressEffect((Button)v);
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.commitText(" ", 1);
                
                // Check if we need to enable capitalization after period + space
                if (shouldCapitalize) {
                    // Keep shouldCapitalize true because we're after a period+space
                } else {
                    // Check for period before this space
                    CharSequence textBeforeCursor = ic.getTextBeforeCursor(2, 0);
                    if (textBeforeCursor != null && textBeforeCursor.length() > 0) {
                        // If last char was period, enable capitalization
                        if (textBeforeCursor.charAt(textBeforeCursor.length()-1) == '.') {
                            shouldCapitalize = true;
                        }
                    }
                }
            }
            vibrateOnKeyPress();
        });
        
        // Set up backspace key
        Button backspaceKey = keyboardView.findViewById(R.id.backspaceKey);
        backspaceKey.setOnClickListener(v -> {
            applyButtonPressEffect((Button)v);
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                CharSequence selectedText = ic.getSelectedText(0);
                if (TextUtils.isEmpty(selectedText)) {
                    ic.deleteSurroundingText(1, 0);
                } else {
                    ic.commitText("", 1);
                }
                
                // Check what we're now looking at after backspace
                CharSequence textBeforeCursor = ic.getTextBeforeCursor(2, 0);
                if (textBeforeCursor != null && textBeforeCursor.length() > 0) {
                    // If we're at start or after period+space, enable capitalization
                    if (textBeforeCursor.length() == 0 || 
                        (textBeforeCursor.charAt(textBeforeCursor.length()-1) == ' ' && 
                         textBeforeCursor.length() >= 2 && 
                         textBeforeCursor.charAt(textBeforeCursor.length()-2) == '.')) {
                        shouldCapitalize = true;
                    } else {
                        shouldCapitalize = false;
                    }
                } else {
                    shouldCapitalize = true; // At the start of text
                }
            }
            vibrateOnKeyPress();
        });
        
        // Set up enter key
        Button enterKey = keyboardView.findViewById(R.id.enterKey);
        enterKey.setOnClickListener(v -> {
            applyButtonPressEffect((Button)v);
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.commitText("\n", 1);
                
                // Always capitalize after new line
                shouldCapitalize = true;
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
        
        // Get the key layout based on current mode and shift state
        String[][] keys;
        if (isSpecialCharsMode) {
            // Special characters mode is used for both Bengali and English
            keys = specialCharsKeys;
        } else if (isBengaliMode) {
            keys = isBengaliShiftEnabled ? bengaliKeysSecondary : bengaliKeysPrimary;
        } else {
            keys = isShiftEnabled ? englishKeysUpper : englishKeysLower;
        }
        
        // Create rows and add keys
        for (String[] row : keys) {
            LinearLayout rowLayout = new LinearLayout(this);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(8, 0, 8, 0); // Left and right margins
            rowLayout.setLayoutParams(rowParams);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            
            for (String key : row) {
                if (!TextUtils.isEmpty(key)) {
                    Button keyButton = new Button(this);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            0,
                            120,
                            1.0f);
                    params.setMargins(6, 6, 6, 6);
                    keyButton.setLayoutParams(params);
                    keyButton.setText(key);

                    keyButton.setTextSize(24);
                    keyButton.setTypeface(null, android.graphics.Typeface.NORMAL);
                    keyButton.setClickable(true);
                    keyButton.setFocusable(true);
                    
                    // Check if this is a special key
                    boolean isSpecialKey = key.equals("⇧") || 
                                          key.equals("BACKSPACE") || 
                                          key.equals("ENTER") || 
                                          key.equals("EN") || 
                                          key.equals("বাংলা");
                    
                    // Apply the appropriate style
                    if (isSpecialKey) {
                        keyButton.setBackgroundResource(R.drawable.keyboard_special_key_selector);
                        
                        // Special handling for shift key based on mode
                        if (key.equals("⇧")) {
                            if (isBengaliMode && isBengaliShiftEnabled) {
                                // Bengali shift mode
                                keyButton.setBackgroundResource(R.drawable.keyboard_special_key_selector);
                                keyButton.getBackground().setColorFilter(
                                    getResources().getColor(android.R.color.darker_gray), 
                                    android.graphics.PorterDuff.Mode.SRC_ATOP
                                );
                                keyButton.setTextColor(getResources().getColor(android.R.color.white));
                            } else if (isCapsLockEnabled) {
                                // Caps lock mode - show as highlighted with underline
                                keyButton.setBackgroundResource(R.drawable.keyboard_special_key_selector);
                                keyButton.getBackground().setColorFilter(
                                    getResources().getColor(android.R.color.darker_gray), 
                                    android.graphics.PorterDuff.Mode.SRC_ATOP
                                );
                                keyButton.setTextColor(getResources().getColor(android.R.color.white));
                                keyButton.setPaintFlags(keyButton.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
                            } else if (isShiftEnabled) {
                                // Single-shift mode
                                keyButton.setBackgroundResource(R.drawable.keyboard_special_key_selector);
                                keyButton.getBackground().setColorFilter(
                                    getResources().getColor(android.R.color.darker_gray), 
                                    android.graphics.PorterDuff.Mode.SRC_ATOP
                                );
                                keyButton.setTextColor(getResources().getColor(android.R.color.white));
                            } else {
                                // Normal state
                                keyButton.setTextColor(getResources().getColor(android.R.color.darker_gray));
                            }
                        } else {
                            keyButton.setTextColor(getResources().getColor(android.R.color.darker_gray));
                        }
                    } else {
                        keyButton.setBackgroundResource(R.drawable.keyboard_key_selector);
                        keyButton.setTextColor(getResources().getColor(android.R.color.black));
                    }
                    
                    // Set different click listeners depending on the key
                    if (key.equals("⇧")) {
                        keyButton.setOnClickListener(v -> {
                            applyButtonPressEffect((Button)v);
                            toggleShift();
                            vibrateOnKeyPress();
                        });
                    } else {
                        keyButton.setOnClickListener(v -> {
                            Button button = (Button)v;
                            applyButtonPressEffect(button);
                            
                            InputConnection ic = getCurrentInputConnection();
                            if (ic != null) {
                                String textToCommit = key;
                                
                                // If not in Bengali mode and auto-capitalization is needed
                                if (!isBengaliMode && shouldCapitalize && !isSpecialKey && Character.isLetter(key.charAt(0))) {
                                    // Temporarily enable shift for one key if needed
                                    if (!isShiftEnabled) {
                                        textToCommit = key.toUpperCase();
                                    }
                                    shouldCapitalize = false;
                                }
                                
                                // Check if this is a period which should trigger capitalization of next letter
                                if (key.equals(".")) {
                                    shouldCapitalize = true;
                                }
                                
                                // Turn off shift after typing a letter (but only if not in caps lock mode)
                                if (Character.isLetter(key.charAt(0)) && isShiftEnabled && !isCapsLockEnabled) {
                                    isShiftEnabled = false;
                                    createKeyboardLayout();
                                }
                                
                                ic.commitText(textToCommit, 1);
                            }
                            vibrateOnKeyPress();
                        });
                    }
                    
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
    
    private void applyButtonPressEffect(Button button) {
        // This method simulates a hover/press effect by changing the state
        button.setPressed(true);
        button.postDelayed(() -> button.setPressed(false), 150); // Reset after 150ms
    }
    
    private void toggleShift() {
        long currentTime = System.currentTimeMillis();
        
        if (isBengaliMode) {
            // Toggle Bengali shift state
            isBengaliShiftEnabled = !isBengaliShiftEnabled;
            createKeyboardLayout();
        } else {
            // English keyboard shift handling
            // Check for double click (within 500ms)
            if (currentTime - lastShiftClickTime < 500) {
                // Double-click detected - toggle caps lock
                isCapsLockEnabled = !isCapsLockEnabled;
                isShiftEnabled = isCapsLockEnabled;
            } else {
                // Single click - toggle shift for one character if not in caps lock
                if (!isCapsLockEnabled) {
                    isShiftEnabled = !isShiftEnabled;
                } else {
                    // If already in caps lock, disable it
                    isCapsLockEnabled = false;
                    isShiftEnabled = false;
                }
            }
        }
        
        lastShiftClickTime = currentTime;
        createKeyboardLayout();
    }
}
