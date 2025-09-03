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
import android.widget.Toast;
import android.os.AsyncTask;
import android.util.Log;

// Import the R class for resource access
import com.aikeyboard.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

// Imports for API calls
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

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
    
    // AI processing related fields
    private static final String TAG = "AIKeyboard";
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL_NAME = "openai/gpt-oss-120b"; // Using Llama3-70b instead of the decommissioned 8b model
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private boolean isProcessingAI = false;
    private OkHttpClient client;
    private String apiKey = null;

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
        
        // Initialize OkHttpClient for API calls with longer timeouts
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
                
        // Try to load API key
        apiKey = ApiKeyManager.getApiKey(getApplicationContext());
        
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
        
        // Set up the AI button
        Button aiButton = keyboardView.findViewById(R.id.aiButton);
        aiButton.setOnClickListener(v -> {
            applyButtonPressEffect((Button)v);
            processAIRequest();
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
    
    /**
     * Process the AI request with the current text content
     */
    private void processAIRequest() {
        if (isProcessingAI) {
            showToast("AI is already processing, please wait");
            return;
        }
        
        // Get the input connection to access text
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            showToast("Cannot access text input");
            return;
        }
        
        // Get text before cursor - adjust this based on your needs
        // Here we're getting up to 1000 characters
        CharSequence textBeforeCursor = ic.getTextBeforeCursor(1000, 0);
        
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) {
            showToast("Please type something before using AI");
            return;
        }
        
        // Show processing indicator
        showToast("Processing with AI...");
        isProcessingAI = true;
        
        // Execute the network request in background
        new GroqApiTask().execute(textBeforeCursor.toString());
    }
    
    /**
     * AsyncTask to handle the Groq API request
     */
    private class GroqApiTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            String userInput = params[0];
            String response = "";
            
            try {
                // Create JSON request for Groq API
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("model", MODEL_NAME);
                jsonBody.put("max_tokens", 200);
                
                // Create messages array with system and user messages
                JSONArray messagesArray = new JSONArray();
                
                // System message to provide context
                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", "Make it USA native. Just convert the text. No extra things.");
                messagesArray.put(systemMessage);
                
                // User message with the input text
                JSONObject userMessage = new JSONObject();
                userMessage.put("role", "user");
                userMessage.put("content", userInput);
                messagesArray.put(userMessage);
                
                // Add messages to request
                jsonBody.put("messages", messagesArray);
                
                // Create request body
                RequestBody body = RequestBody.create(jsonBody.toString(), JSON);
                
                // Get API key
                if (apiKey == null) {
                    apiKey = ApiKeyManager.getApiKey(getApplicationContext());
                    if (apiKey == null || apiKey.trim().isEmpty()) {
                        return "Error: API key not configured. Please set up your Groq API key.";
                    }
                }
                
                // Build the request
                Request request = new Request.Builder()
                        .url(GROQ_API_URL)
                        .post(body)
                        .addHeader("Authorization", "Bearer " + apiKey)
                        .addHeader("Content-Type", "application/json")
                        .build();
                
                // Execute the request
                Response apiResponse = client.newCall(request).execute();
                
                // Parse response
                if (apiResponse.isSuccessful() && apiResponse.body() != null) {
                    String responseBody = apiResponse.body().string();
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    
                    // Get the first choice's message content
                    JSONArray choices = jsonResponse.getJSONArray("choices");
                    if (choices.length() > 0) {
                        JSONObject firstChoice = choices.getJSONObject(0);
                        JSONObject message = firstChoice.getJSONObject("message");
                        response = message.getString("content");
                    }
                } else {
                    response = "Error: " + (apiResponse.body() != null ? apiResponse.body().string() : "Unknown error");
                    Log.e(TAG, "API error: " + response);
                }
            } catch (Exception e) {
                response = "Error: " + e.getMessage();
                Log.e(TAG, "Exception in API call", e);
            }
            
            return response;
        }
        
        @Override
        protected void onPostExecute(String result) {
            isProcessingAI = false;
            
            // Get input connection again (in case it's changed)
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) {
                showToast("Cannot access text input");
                return;
            }
            
            // Delete the user input - this is optional, you may want to keep it
            // Here we're showing how to replace the input with AI response
            // But you could also just append the AI response
            
            // First delete existing text - adjust the number based on how much you want to delete
            CharSequence textBeforeCursor = ic.getTextBeforeCursor(1000, 0);
            if (textBeforeCursor != null && textBeforeCursor.length() > 0) {
                // Delete the existing text
                ic.deleteSurroundingText(textBeforeCursor.length(), 0);
            }
            
            // Commit the AI response text
            if (result != null && !result.isEmpty()) {
                ic.commitText(result, 1);
            } else {
                ic.commitText("Sorry, couldn't generate a response", 1);
            }
        }
    }
    
    /**
     * Show a short toast message
     */
    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
