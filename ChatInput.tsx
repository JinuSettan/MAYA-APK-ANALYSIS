import * as ImagePicker from 'expo-image-picker';
import { useState } from 'react';
import { Image, Pressable, StyleSheet, Text, TextInput, View } from 'react-native';

export type Attachment = { uri: string; type: 'image' | 'video' };

type Props = {
  // busy = reply is being generated. Typing stays enabled.
  busy?: boolean;
  onSend: (text: string, attachment?: Attachment) => void;
};

export default function ChatInput({ busy = false, onSend }: Props) {
  const [text, setText] = useState('');
  const [file, setFile] = useState<Attachment>();
  const canSend = !busy && (text.trim().length > 0 || !!file);

  const pick = async () => {
    const res = await ImagePicker.launchImageLibraryAsync({
      mediaTypes: ['images', 'videos'],
      quality: 0.8,
    });
    if (res.canceled) return;
    const a = res.assets[0];
    setFile({ uri: a.uri, type: a.type === 'video' ? 'video' : 'image' });
  };

  const send = () => {
    if (!canSend) return;
    onSend(text.trim(), file);
    setText('');
    setFile(undefined);
  };

  return (
    <View style={s.wrap}>
      {file && (
        <Pressable onPress={() => setFile(undefined)} style={s.preview}>
          {file.type === 'image' ? (
            <Image source={{ uri: file.uri }} style={s.thumb} />
          ) : (
            <Text style={s.label}>🎬 Video</Text>
          )}
          <Text style={s.label}>  ✕</Text>
        </Pressable>
      )}
      <View style={s.row}>
        <Pressable onPress={pick} style={s.btn} accessibilityLabel="Attach photo or video">
          <Text style={s.icon}>＋</Text>
        </Pressable>
        <TextInput
          value={text}
          onChangeText={setText}
          placeholder="Message CubeX"
          placeholderTextColor="#888"
          multiline
          style={s.input}
        />
        <Pressable
          onPress={send}
          disabled={!canSend}
          style={[s.btn, s.send, !canSend && s.off]}
          accessibilityLabel="Send"
        >
          <Text style={s.icon}>↑</Text>
        </Pressable>
      </View>
    </View>
  );
}

const s = StyleSheet.create({
  wrap: { padding: 8, backgroundColor: '#0b0b0d' },
  row: { flexDirection: 'row', alignItems: 'flex-end', gap: 8 },
  btn: { width: 44, height: 44, borderRadius: 22, backgroundColor: '#222', alignItems: 'center', justifyContent: 'center' },
  send: { backgroundColor: '#1e88e5' },
  off: { opacity: 0.4 },
  icon: { color: '#fff', fontSize: 22 },
  input: { flex: 1, minHeight: 44, maxHeight: 120, borderRadius: 22, paddingHorizontal: 16, paddingVertical: 10, backgroundColor: '#1a1a1d', color: '#fff', fontSize: 16 },
  preview: { flexDirection: 'row', alignItems: 'center', marginBottom: 8 },
  thumb: { width: 56, height: 56, borderRadius: 8 },
  label: { color: '#fff' },
});
