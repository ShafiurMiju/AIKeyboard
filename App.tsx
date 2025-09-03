/**
 * Ridmik Style Bengali Global Keyboard App
 * @format
 */

import React, { useState } from 'react';
import { 
  StatusBar, 
  useColorScheme, 
  View, 
  Text, 
  ScrollView, 
  StyleSheet, 
  Platform, 
  Linking,
  TouchableOpacity
} from 'react-native';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import KeyboardScreen from './src/screens/KeyboardScreen';

function App() {
  const isDarkMode = useColorScheme() === 'dark';
  const [showKeyboard, setShowKeyboard] = useState(false);

  const openKeyboardSettings = () => {
    if (Platform.OS === 'ios') {
      Linking.openURL('app-settings:');
    } else {
      Linking.openSettings();
    }
  };

  if (showKeyboard) {
    return <KeyboardScreen />;
  }

  return (
    <SafeAreaProvider>
      <StatusBar barStyle={isDarkMode ? 'light-content' : 'dark-content'} />
      <SafeAreaView style={styles.container}>
        <ScrollView contentContainerStyle={styles.scrollContent}>
          <Text style={styles.title}>AIKeyboard - বাংলা কীবোর্ড</Text>
          <Text style={styles.subtitle}>Ridmik Style Bengali Keyboard</Text>
          
          <TouchableOpacity 
            style={styles.testKeyboardButton} 
            onPress={() => setShowKeyboard(true)}
          >
            <Text style={styles.settingsButtonText}>Test Keyboard UI</Text>
          </TouchableOpacity>
          
          <View style={styles.instructionCard}>
            <Text style={styles.instructionTitle}>How to Enable the Keyboard</Text>
            
            {Platform.OS === 'ios' && (
              <View>
                <Text style={styles.instructionStep}>1. Go to Settings → General → Keyboard</Text>
                <Text style={styles.instructionStep}>2. Tap on "Keyboards"</Text>
                <Text style={styles.instructionStep}>3. Select "Add New Keyboard..."</Text>
                <Text style={styles.instructionStep}>4. Under "THIRD-PARTY KEYBOARDS" select "AIKeyboard"</Text>
                <Text style={styles.instructionStep}>5. Tap on "AIKeyboard" and enable "Allow Full Access"</Text>
                <Text style={styles.instructionStep}>6. When typing, tap and hold the globe icon on your keyboard to switch to AIKeyboard</Text>
              </View>
            )}
            
            {Platform.OS === 'android' && (
              <View>
                <Text style={styles.instructionStep}>1. Go to Settings → System → Languages & input</Text>
                <Text style={styles.instructionStep}>2. Tap on "On-screen keyboard" or "Virtual keyboard"</Text>
                <Text style={styles.instructionStep}>3. Select "Manage keyboards"</Text>
                <Text style={styles.instructionStep}>4. Enable "AIBengaliKeyboard"</Text>
                <Text style={styles.instructionStep}>5. When typing, tap on the keyboard icon in the navigation bar to switch keyboards</Text>
              </View>
            )}
            
            <TouchableOpacity 
              style={styles.settingsButton} 
              onPress={openKeyboardSettings}
            >
              <Text style={styles.settingsButtonText}>Open Keyboard Settings</Text>
            </TouchableOpacity>
          </View>
          
          <View style={styles.featuresCard}>
            <Text style={styles.featuresTitle}>Features</Text>
            <Text style={styles.feature}>• Complete Bengali character set</Text>
            <Text style={styles.feature}>• English keyboard mode</Text>
            <Text style={styles.feature}>• Special symbols and numbers</Text>
            <Text style={styles.feature}>• Easy switching between languages</Text>
            <Text style={styles.feature}>• Compact and efficient layout</Text>
          </View>
          
          <Text style={styles.footer}>Use the keyboard system-wide in any app!</Text>
        </ScrollView>
      </SafeAreaView>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
  },
  scrollContent: {
    padding: 20,
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 8,
    color: '#2E7D32',
  },
  subtitle: {
    fontSize: 16,
    color: '#555',
    textAlign: 'center',
    marginBottom: 24,
  },
  instructionCard: {
    backgroundColor: '#f5f5f5',
    borderRadius: 8,
    padding: 16,
    marginBottom: 24,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 2,
  },
  instructionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 12,
    color: '#333',
  },
  instructionStep: {
    fontSize: 15,
    marginBottom: 8,
    color: '#444',
    lineHeight: 22,
  },
  settingsButton: {
    backgroundColor: '#2E7D32',
    borderRadius: 8,
    paddingVertical: 12,
    alignItems: 'center',
    marginTop: 16,
  },
  testKeyboardButton: {
    backgroundColor: '#1976D2',
    borderRadius: 8,
    paddingVertical: 12,
    alignItems: 'center',
    marginVertical: 16,
  },
  settingsButtonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: 'bold',
  },
  featuresCard: {
    backgroundColor: '#f5f5f5',
    borderRadius: 8,
    padding: 16,
    marginBottom: 24,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 2,
  },
  featuresTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 12,
    color: '#333',
  },
  feature: {
    fontSize: 15,
    marginBottom: 8,
    color: '#444',
    lineHeight: 22,
  },
  footer: {
    fontSize: 14,
    fontStyle: 'italic',
    textAlign: 'center',
    color: '#666',
    marginTop: 16,
    marginBottom: 32,
  },
});

export default App;
