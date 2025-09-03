import React, { useState } from 'react';
import { StyleSheet, View, Text } from 'react-native';
import Key from './Key';
import KeyboardRow from './KeyboardRow';

// Define keyboard layouts
const KEYBOARD_LAYOUTS = {
  qwerty: [
    ['q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p'],
    ['a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l'],
    ['SHIFT', 'z', 'x', 'c', 'v', 'b', 'n', 'm', 'BACKSPACE'],
    ['123', ',', 'SPACE', '.', 'RETURN']
  ],
  numeric: [
    ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'],
    ['-', '/', ':', ';', '(', ')', '$', '&', '@', '"'],
    ['#+=', '.', ',', '?', '!', '\'', 'BACKSPACE'],
    ['ABC', 'বাংলা', 'SPACE', '.', 'RETURN']
  ],
  bengali: [
    ['১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯', '০'],
    ['া', 'ী', 'ু', 'ূ', 'ৃ', 'ে', 'ৈ', 'ো', 'ৌ', 'ঁ'],
    ['অ', 'আ', 'ই', 'ঈ', 'উ', 'ঊ', 'এ', 'ঐ', 'ও', 'ঔ'],
    ['ক', 'খ', 'গ', 'ঘ', 'ঙ', 'চ', 'ছ', 'জ', 'ঝ', 'ঞ'],
    ['ট', 'ঠ', 'ড', 'ঢ', 'ণ', 'ত', 'থ', 'দ', 'ধ', 'ন'],
    ['প', 'ফ', 'ব', 'ভ', 'ম', 'য', 'র', 'ল', 'শ', 'ষ'],
    ['স', 'হ', 'ড়', 'ঢ়', 'য়', 'ং', 'ঃ', '।', '॥', 'BACKSPACE'],
    ['123', 'ABC', 'SPACE', '.', 'RETURN'],
  ]
};

// Keyboard modes
type KeyboardMode = 'qwerty' | 'numeric' | 'bengali';

interface CustomKeyboardProps {
  onKeyPress: (text: string) => void;
}

const CustomKeyboard: React.FC<CustomKeyboardProps> = ({ onKeyPress }) => {
  const [mode, setMode] = useState<KeyboardMode>('qwerty');
  const [shift, setShift] = useState(false);

  const handleKeyPress = (event: any) => {
    const { value } = event.nativeEvent;
    
    switch (value) {
      case '123':
        setMode('numeric');
        break;
      case 'ABC':
        setMode('qwerty');
        break;
      case 'বাংলা':
        setMode('bengali');
        break;
      case 'SHIFT':
        setShift(prev => !prev);
        break;
      case 'SPACE':
        onKeyPress(' ');
        break;
      case 'BACKSPACE':
        onKeyPress('BACKSPACE');
        break;
      case 'RETURN':
        onKeyPress('\n');
        break;
      default:
        // For regular keys, just pass the value
        // If in qwerty mode with shift, make uppercase
        if (mode === 'qwerty' && shift && value.length === 1) {
          onKeyPress(value.toUpperCase());
        } else {
          onKeyPress(value);
        }
    }
  };

  const getLayout = (): string[][] => {
    switch (mode) {
      case 'qwerty':
        return KEYBOARD_LAYOUTS.qwerty;
      case 'numeric':
        return KEYBOARD_LAYOUTS.numeric;
      case 'bengali':
        return KEYBOARD_LAYOUTS.bengali;
      default:
        return KEYBOARD_LAYOUTS.qwerty;
    }
  };

  const renderKeyboardRows = () => {
    const layout = getLayout();
    
    return layout.map((row, rowIndex) => (
      <KeyboardRow key={`row-${rowIndex}`}>
        {row.map((key, keyIndex) => {
          // Determine if this key is special
          const isSpecialKey = ['SHIFT', 'BACKSPACE', 'RETURN', '123', 'ABC', 'বাংলা', '#+='].includes(key);
          
          // Determine display value for special keys
          let displayValue = key;
          let keyWidth = 38;
          
          if (key === 'SHIFT') displayValue = shift ? '⇧' : '⇧';
          if (key === 'BACKSPACE') displayValue = '⌫';
          if (key === 'RETURN') displayValue = '⏎';
          if (key === 'SPACE') {
            displayValue = 'space';
            keyWidth = 120;
          }
          
          return (
            <Key 
              key={`key-${rowIndex}-${keyIndex}`}
              value={key}
              displayValue={displayValue}
              width={keyWidth}
              specialKey={isSpecialKey || shift}
              onPress={handleKeyPress}
            />
          );
        })}
      </KeyboardRow>
    ));
  };

  return (
    <View style={styles.keyboard}>
      <View style={styles.keyboardHeader}>
        <Text style={styles.modeText}>
          {mode === 'bengali' ? 'বাংলা' : mode === 'qwerty' ? 'English' : 'Numeric'}
        </Text>
      </View>
      
      {renderKeyboardRows()}
    </View>
  );
};

const styles = StyleSheet.create({
  keyboard: {
    backgroundColor: '#F5F3F1',
    paddingVertical: 8,
    paddingHorizontal: 4,
    borderTopWidth: 1,
    borderTopColor: '#DDD',
    position: 'absolute', 
    bottom: 0,
    left: 0,
    right: 0,
  },
  keyboardHeader: {
    paddingHorizontal: 10,
    paddingVertical: 3,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 8,
  },
  modeText: {
    fontSize: 14,
    fontWeight: '500',
    color: '#444',
  },
});

export default CustomKeyboard;
