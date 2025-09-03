import React from 'react';
import {
  StyleSheet,
  Text,
  TouchableOpacity,
  TouchableOpacityProps,
  Platform,
} from 'react-native';

interface KeyProps extends TouchableOpacityProps {
  value: string;
  displayValue?: string;
  width?: number;
  height?: number;
  specialKey?: boolean;
}

const Key: React.FC<KeyProps> = ({
  value,
  displayValue,
  width = 38,
  height = 45,
  specialKey = false,
  style,
  onPress,
  ...props
}) => {
  const handlePress = () => {
    if (onPress) {
      onPress({ nativeEvent: { value } } as any);
    }
  };

  // Use fixed colors to ensure they're properly applied
  const keyBackgroundColor = specialKey ? '#D3D3D3' : '#FFFFFF';
  const textColor = specialKey ? '#444444' : '#000000';
  const isSpaceKey = value === 'SPACE';
  
  console.log(`Rendering key: ${value}, specialKey: ${specialKey}, bg: ${keyBackgroundColor}`);
  
  return (
    <TouchableOpacity
      style={[
        styles.key,
        {
          width,
          height,
          backgroundColor: keyBackgroundColor,
        },
        style,
      ]}
      onPress={handlePress}
      activeOpacity={0.7}
      {...props}
    >
      <Text
        style={[
          styles.keyText,
          { color: textColor },
          isSpaceKey && styles.spaceKey,
        ]}
      >
        {displayValue || value}
      </Text>
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  key: {
    alignItems: 'center',
    justifyContent: 'center',
    margin: 4,
    borderRadius: 10,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.25,
    shadowRadius: 3,
    borderWidth: Platform.OS === 'ios' ? 0.5 : 0,
    borderColor: Platform.OS === 'ios' ? '#DDD' : 'transparent',
  },
  keyText: {
    fontSize: 18,
    fontWeight: '500',
  },
  spaceKey: {
    fontSize: 16,
    textTransform: 'lowercase',
  },
});

export default Key;
