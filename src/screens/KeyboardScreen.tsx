import React, { useState } from 'react';
import { StyleSheet, View, TextInput, Text, SafeAreaView, ScrollView, Platform } from 'react-native';
import CustomKeyboard from '../components/keyboard/CustomKeyboard';

const KeyboardScreen = () => {
  const [text, setText] = useState('');
  
  const handleKeyPress = (value: string) => {
    if (value === 'BACKSPACE') {
      setText((prev) => prev.slice(0, -1));
    } else {
      setText((prev) => prev + value);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <ScrollView style={styles.scrollView} contentContainerStyle={styles.contentContainer}>
        <Text style={styles.title}>বাংলা কীবোর্ড</Text>
        <Text style={styles.subtitle}>Ridmik Style Bengali Keyboard</Text>
        
        <View style={styles.inputContainer}>
          <TextInput
            style={styles.textInput}
            multiline
            value={text}
            placeholder="Start typing..."
            editable={Platform.OS === 'ios'} // On Android, disable direct input to use our keyboard
            showSoftInputOnFocus={false}
          />
        </View>

        <Text style={styles.instructions}>
          Type using the custom keyboard below. You can toggle between Bengali, English,
          and Symbol layouts by tapping the mode button.
        </Text>
      </ScrollView>

      <CustomKeyboard onKeyPress={handleKeyPress} />
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
  },
  scrollView: {
    flex: 1,
    marginBottom: 250, // Make room for the keyboard
  },
  contentContainer: {
    padding: 20,
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 8,
  },
  subtitle: {
    fontSize: 16,
    color: '#555',
    textAlign: 'center',
    marginBottom: 24,
  },
  inputContainer: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    minHeight: 150,
    padding: 10,
    marginBottom: 20,
  },
  textInput: {
    fontSize: 18,
    minHeight: 130,
    textAlignVertical: 'top',
  },
  instructions: {
    fontSize: 14,
    color: '#666',
    lineHeight: 20,
  },
});

export default KeyboardScreen;
