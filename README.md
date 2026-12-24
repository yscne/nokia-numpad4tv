# Nokia Numpad TV

Sideload NokiaNumpadTV.apk on Android TV or Google TV (API 21+). Open Nokia Numpad TV, enable it under keyboard settings, then select it as the current keyboard. If the picker is unavailable, use the TV's system keyboard settings. Choose Same-key delay (200–1200 ms in presets), then Test typing. Try two quick presses of 2, pause, then press 2 once for ba. Press Back to adjust the delay and try again. Switch back using the same settings.

- Press 2 twice for b. Wait for the configured delay (500 ms by default) before starting another letter on the same key. Different keys need no pause. Press 0 for space and 1 for punctuation.
- Arrows move the highlight. OK presses the highlighted key. Back dismisses the panel. Select Mode to cycle through abc, ABC, 123 and English T9. Star and pound can also trigger Mode and Case/Next word on supported remotes.
- In T9, try 43556 for hello. Next word cycles matches. Space accepts the word. If the dictionary lacks a word, use multi-tap. Prediction is disabled for recognized password fields.
- The bottom row provides Select all, Copy, Cut and Paste using the Android system clipboard. Select text before copying or cutting. Clipboard history is not stored by the keyboard. Copy and Cut are blocked in recognized password fields.
- The keyboard uses Android's IME interface, requests no network permission and stores no typed text. Apps drawing their own keyboard or remotes whose digits are intercepted by firmware may bypass it. Use the on-screen keys if only number keys are blocked. Some custom editors may ignore composing text.

## Local build

Run bash build.sh with JDK 17, Android SDK platform android-37.0 and build tools 36.0.0. Set ANDROID_HOME if needed. The script creates a local signing key with a development password. Keep local.jks private and backed up for compatible updates. For public distribution use a securely managed signing key.

English dictionary from macOS /usr/share/dict/web2, filtered to lowercase words of length 2–13, plus common TV words. See assets/NOTICE.
