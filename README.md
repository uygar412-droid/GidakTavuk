# Gıdak Tavuk 3D 🐔🔨🍳

Android için **gerçekçi 3D Three.js (WebGL, çevrimdışı)** + native **Kotlin / `SoundPool` / `Vibrator` / `SharedPreferences`** köprüsü ile geliştirilmiş 3 boyutlu tavuk, kıymetli yumurta kırma ve tavada pişirme oyunu!

## Özellikler (v2.0.0)
1. **🐔 3D Kümes (Çiftlik):**
   - PBR ışıklı, gölgeli, prosedürel dokulu 3 boyutlu gerçekçi çiftlik: ahşap tünek üzerinde tüylü 3D tavuk, kırmızı ahır, saman yuvası, çitler ve bulutlar.
   - Tavuğa her dokunduğunda **gerçek tavuk sesiyle gıdaklar** ve yumurtalar yerçekimiyle yere düşer.
   - Bazı yumurtalar yere çarpıp **kırılır** (yumurta akı/sarısı ve uçuşan kabuk parçalarıyla).
   - Kırılmayan yumurtalar parlak **Kıymetli Yumurta** olarak zıplar ve koleksiyona eklenir!
2. **🔨 3D Kırma Tezgâhı & Çekiç Sistemi:**
   - **6 çeşit kıymetli yumurta:** Porselen, Bakır, Gümüş, Zümrüt, Yakut ve Elmas.
   - **6 çeşit 3D çekiç:** Tahta (`5 🥚`), Taş (`18 🥚`), Demir (`40 🥚`), Altın (`80 🥚`), Kristal (`140 🥚`), Titan (`220 🥚`).
   - Her çekiç yalnızca kendi seviyesi ve altındaki yumurtaları kırabilir; zayıf çekiç kıvılcım saçıp geri seker!
3. **🍳 3D Tava (Mutfak):**
   - Döküm tava, titreyen mavi ocak alevi, yükselen buhar, cızırdayan ses efekti ve gerçek zamanlı pişme göstergesi.
   - *"Tam Kıvamında!"* yeşil bölgesinde servis edersen **2× Şef Puanı** kazanırsın!

## Derleme ve Test
```bash
gradle testDebugUnitTest assembleDebug
```
Çıktı APK: `app/build/outputs/apk/debug/app-debug.apk`

## Ses Kaynakları
- `cluck_1.wav` – `cluck_4.wav`: Wikimedia Commons — *File:Hen cluck.ogg* (**CC0 1.0**)
- `cluck_excited.wav`: Wikimedia Commons — *File:Chickens demanding food.ogg* (**Public Domain**)
- Diğer tüm oyun/çekiç/tava sesleri prosedürel olarak üretilmiştir.
