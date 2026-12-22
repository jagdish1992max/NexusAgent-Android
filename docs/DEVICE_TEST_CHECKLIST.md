# NexusAgent v1.9.0 — Phone par test checklist

Ye checklist phone par manually verify karne ke liye hai (mic, overlay, background aur screen-off behavior app ke bina tap kiye verify nahi ho sakte).

## 1. Install aur UI language

1. v1.9.0 APK install karein (v1.8.0 ke upar seedha update hona chahiye; signing key same hai).
2. **Config** tab kholein → **UI Language** picker dikhega.
3. `हिन्दी (Hindi)` chunein → labels, buttons aur setup text Hindi me badalne chahiye; `IMPORT .PPN MODEL` jaisi technical strings English hi rahengi.
4. `Follow voice language (Auto)` par wapas layein, phir **Speech input and spoken replies** me `Hindi (India)` chunein → UI automatically Hindi hona chahiye. `English (India)` chunein → UI English.
5. Baaki Indian languages (Bengali, Gujarati, Kannada, Malayalam, Marathi, Punjabi, Tamil, Telugu, Urdu) me core buttons/labels check karein; jo text English rahe woh abhi untranslated fallback hai.
6. **SAVE CONFIGURATION** dabayein, app band karke dobara kholein → language saved rehni chahiye.

## 2. Voice aur Jarvis loop

1. Config → **TEST VOICE** → selected Indian language me greeting sunai deni chahiye; **STOP** se rukni chahiye.
2. **JARVIS** tab → core orb tap karke ek command dein ("battery aur time batao").
3. Ek command ke baad loop zinda rahe: HUD par `LOOP: ON` aur notification me listening/processing status dikhna chahiye; doosri command bina orb tap kiye suni jani chahiye.
4. **STOP** / "Jarvis band karo" / अंग्रेज़ी-"stop" bolne par loop band hona chahiye; Hindi/Hinglish aur regional stop phrases bhi try karein.
5. Screen lock karke 30–60 second baad mic/notification behavior check karein. Agar phone battery optimizer listening roke, to Android Settings me NexusAgent ki battery/background setting allow karein (pichhle versions me bhi ye device-specific limitation thi).

## 3. Wake word (optional)

1. Config → **Enable local wake phrase** ON, apni Picovoice AccessKey daalein, save karein.
2. Main screen se Jarvis start karein → "Jarvis" bolein → "Yes, Boss?" ke baad command dein.
3. Custom `.ppn` import karke bhi test karein; **USE JARVIS** se built-in phrase par wapas aa sakte hain.

## 4. Safety aur permissions

1. "call ..." / "message ..." command par **Approve / Reject** dialog aana chahiye; Reject par koi action nahi hona chahiye.
2. SMS/WhatsApp draft khulna chahiye, **Send** manually aapko dabana hai.
3. **MODULES** tab me Accessibility / Overlay / Runtime permissions status sahi dikhna chahiye.

## Known limits

- UI translations abhi core labels tak hain; poore tool catalog aur technical HUD strings English me rehte hain.
- Speech recognition/TTS ki availability phone ke installed language packs par depend karti hai.
- Ye abhi bhi sideloaded debug APK hai; Play Store submission ke liye alag Play-safe build aur API 36 migration baaki hai (`PLAY_STORE_READINESS.md`).
