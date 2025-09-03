package com.aikeyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

/**
 * This class handles secure storage and retrieval of API keys.
 * In a production app, you would use more robust encryption methods 
 * and potentially the Android Keystore System.
 */
public class ApiKeyManager {
    private static final String PREF_NAME = "ApiKeyPrefs";
    private static final String KEY_API_KEY = "groq_api_key";
    private static final String KEY_ENCRYPTION_KEY = "encryption_key";
    
    // For demo purposes, you could also store it here temporarily
    // but for production use proper key storage and configuration
    private static final String DEFAULT_API_KEY = ""; // Your Groq API key
    
    /**
     * Saves an API key with basic encryption
     * @param context Application context
     * @param apiKey The API key to save
     */
    public static void saveApiKey(Context context, String apiKey) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            
            // Create or retrieve encryption key
            String encKey = prefs.getString(KEY_ENCRYPTION_KEY, null);
            if (encKey == null) {
                // Generate a new encryption key
                KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
                keyGenerator.init(256, new SecureRandom());
                SecretKey secretKey = keyGenerator.generateKey();
                encKey = Base64.encodeToString(secretKey.getEncoded(), Base64.DEFAULT);
                
                // Save the encryption key
                prefs.edit().putString(KEY_ENCRYPTION_KEY, encKey).apply();
            }
            
            // Encrypt and save the API key
            byte[] keyData = Base64.decode(encKey, Base64.DEFAULT);
            SecretKey secretKey = new SecretKeySpec(keyData, 0, keyData.length, "AES");
            
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            
            byte[] encryptedData = cipher.doFinal(apiKey.getBytes(StandardCharsets.UTF_8));
            String encryptedApiKey = Base64.encodeToString(encryptedData, Base64.DEFAULT);
            
            // Save encrypted API key
            prefs.edit().putString(KEY_API_KEY, encryptedApiKey).apply();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Retrieves the API key with basic decryption
     * @param context Application context
     * @return The decrypted API key or null if not found/error
     */
    public static String getApiKey(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            
            String encryptedApiKey = prefs.getString(KEY_API_KEY, null);
            String encKey = prefs.getString(KEY_ENCRYPTION_KEY, null);
            
            // If no stored key, check if we should use default
            if (encryptedApiKey == null || encKey == null) {
                if (!DEFAULT_API_KEY.isEmpty()) {
                    // If we have a default key, save and use it
                    saveApiKey(context, DEFAULT_API_KEY);
                    return DEFAULT_API_KEY;
                }
                return null;
            }
            
            // Decrypt the API key
            byte[] keyData = Base64.decode(encKey, Base64.DEFAULT);
            SecretKey secretKey = new SecretKeySpec(keyData, 0, keyData.length, "AES");
            
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            
            byte[] encryptedData = Base64.decode(encryptedApiKey, Base64.DEFAULT);
            byte[] decryptedData = cipher.doFinal(encryptedData);
            
            return new String(decryptedData, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
