import React from 'react';
import { StyleSheet, View, ViewStyle } from 'react-native';

interface KeyboardRowProps {
  children: React.ReactNode;
  style?: ViewStyle;
}

const KeyboardRow: React.FC<KeyboardRowProps> = ({ children, style }) => {
  return <View style={[styles.row, style]}>{children}</View>;
};

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    marginVertical: 3,
    paddingHorizontal: 2,
  },
});

export default KeyboardRow;
