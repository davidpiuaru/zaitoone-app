# 🍽️ Restaurant Menu 3D - Meniu Interactiv pentru Tablete Android

O aplicație Android nativă modernă care permite chelnerilor să prezinte clienților modele 3D realiste ale preparatelor din meniu. Construită cu **Kotlin**, **Room Database**, **Filament 3D** și **Material Design 3**.

---

## 📱 Caracteristici Principale

- ✅ **Grid interactiv** cu toate preparatele din meniu
- ✅ **Vizualizare 3D** realistă cu modele GLB
- ✅ **Gesture controls** intuitive (rotire, zoom, reset)
- ✅ **Filtrare pe categorii** (Aperitive, Feluri Principale, Deserturi, etc.)
- ✅ **Căutare rapidă** după nume, ingrediente sau descriere
- ✅ **Detalii complete** despre fiecare preparat (ingrediente, alergeni, preț, timp preparare)
- ✅ **Mode offline complet** - toate datele stocate local
- ✅ **Optimizat pentru tablete** (landscape orientation)
- ✅ **Performance** smooth la 60 FPS

---

## 🛠️ Tehnologii Folosite

| Tehnologie | Versiune | Scop |
|-----------|----------|------|
| Kotlin | 1.9.20 | Limbaj principal |
| Android SDK | Min 26 (Android 8.0) | Platform |
| Google Filament | 1.51.5 | Rendering 3D |
| Room Database | 2.6.1 | Stocare locală |
| Glide | 4.16.0 | Încărcare imagini |
| Material Design 3 | 1.11.0 | UI Components |
| Coroutines | 1.7.3 | Operații asincrone |

---

## 📋 Cerințe de Sistem

### Pentru Dezvoltare:
- **Android Studio**: Hedgehog (2023.1.1) sau mai recent
- **JDK**: 17 sau mai recent
- **Gradle**: 8.0+
- **Spațiu**: ~2GB pentru SDK și dependencies

### Pentru Rulare:
- **Tabletă Android**: Android 8.0 (API 26) sau superior
- **OpenGL ES**: 3.0 sau superior (verificare automată)
- **RAM**: Minim 2GB (recomandat 4GB)
- **Procesor**: Quad-core sau mai bun pentru performanță optimă

---

## 🚀 Instalare și Configurare

### Pasul 1: Clone Repository (sau Deschide Proiectul)

```bash
# Dacă ai primit fișierele
cd /path/to/incercare_meniu

# Sau clonează dacă e pe Git
git clone <repository-url>
cd incercare_meniu
```

### Pasul 2: Deschide în Android Studio

1. Deschide **Android Studio**
2. Selectează `File` → `Open`
3. Navighează la folder-ul proiectului `incercare_meniu`
4. Click `OK`

### Pasul 3: Sync Gradle

Android Studio va detecta automat fișierele `build.gradle.kts` și va porni sincronizarea.

**Dacă sync-ul nu pornește automat:**
- Click pe `File` → `Sync Project with Gradle Files`
- Sau butonul 🐘 din toolbar

⏱️ **Timp estimat**: 2-5 minute (prima dată, pentru download dependencies)

### Pasul 4: **IMPORTANT** - Adaugă Modelele 3D GLB

Aceasta este partea **CRITICĂ** pentru funcționarea aplicației!

#### Structura Folder-ului Assets:

```
app/src/main/assets/
└── models/
    ├── spaghetti_carbonara.glb
    ├── pizza_margherita.glb
    ├── mushroom_soup.glb
    ├── caesar_salad.glb
    ├── tiramisu.glb
    ├── bruschetta.glb
    ├── french_fries.glb
    └── lemonade.glb
```

#### Cum Adaugi Modelele:

**Opțiunea A - Drag & Drop în Android Studio:**
1. În Android Studio, navighează la `app/src/main/assets/models/`
2. Drag & drop fișierele `.glb` direct în folder

**Opțiunea B - Copy Manual:**
```bash
# Din terminal/command prompt
cp /path/to/your/models/*.glb app/src/main/assets/models/
```

**Opțiunea C - Creează folder-ul manual:**
```bash
mkdir -p app/src/main/assets/models
# Apoi copiază fișierele GLB
```

#### ⚠️ Naming Convention - FOARTE IMPORTANT:

Fișierele GLB **TREBUIE** să aibă exact aceste nume (lowercase, underscore):
- `spaghetti_carbonara.glb`
- `pizza_margherita.glb`
- `mushroom_soup.glb`
- `caesar_salad.glb`
- `tiramisu.glb`
- `bruschetta.glb`
- `french_fries.glb`
- `lemonade.glb`

**Dacă ai propriile tale modele cu alte nume:**

Editează fișierul `DishDatabase.kt` (linia ~80) și schimbă numele:

```kotlin
// app/src/main/java/com/restaurant/menu3d/database/DishDatabase.kt

modelFileName = "numele_tau_model.glb",  // Schimbă aici
```

#### 🎨 Cerințe pentru Modelele 3D:

- **Format**: GLB (binary glTF 2.0) - **OBLIGATORIU**
- **Polygons**: Max 50,000 per model (pentru performanță)
- **Texturi**: Max 2048x2048, comprimate (PNG/JPEG)
- **Dimensiune**: Max 10MB per model (recomandat < 5MB)
- **Axis**: Y-up (standard glTF)

#### 🔍 Unde Găsești Modele 3D GLB Gratuite:

- [Sketchfab](https://sketchfab.com/) (filtrează: glTF, Free Download)
- [Poly Pizza](https://poly.pizza/)
- [Quaternius](https://quaternius.com/)
- [Free3D](https://free3d.com/) (convertește la GLB cu Blender)

#### 🛠️ Convertire Modele la GLB cu Blender:

```
1. Deschide modelul în Blender (File → Import)
2. File → Export → glTF 2.0 (.glb)
3. Setări Export:
   - Format: glTF Binary (.glb)
   - Include: Selected Objects
   - Transform: +Y Up
   - Geometry: Apply Modifiers, UVs, Normals
   - Compression: Draco (opțional, pentru fișiere mai mici)
4. Export
```

### Pasul 5: Build și Run

#### Opțiunea A - Cu Emulator (pentru testare):

⚠️ **NOTĂ**: Filament 3D necesită OpenGL ES 3.0. Unele emulatoare nu suportă hardware acceleration.

1. Creează un AVD (Android Virtual Device):
   - Tools → Device Manager → Create Device
   - Selectează o tabletă (ex: Pixel Tablet)
   - System Image: API 31+ cu **Google Play** (are OpenGL 3.0)
   - Advanced Settings → Enable **Hardware - GLES 3.0**

2. Run: Click pe butonul ▶️ **Run 'app'**

#### Opțiunea B - Cu Tabletă Fizică (RECOMANDAT):

1. Activează **Developer Options** pe tabletă:
   - Settings → About Tablet → tap pe "Build number" de 7 ori

2. Activează **USB Debugging**:
   - Settings → Developer Options → USB Debugging ✅

3. Conectează tableta la PC cu USB

4. Acceptă permisiunea USB Debugging pe tabletă

5. În Android Studio, selectează tableta din dropdown

6. Click ▶️ **Run 'app'**

⏱️ **Timp build**: 1-3 minute (prima dată)

---

## 📖 Cum se Folosește Aplicația

### Ecran Principal (MainActivity)

1. **Vizualizare Preparate**:
   - Grid cu carduri pentru fiecare preparat
   - Afișează: imagine, nume, categorie, preț

2. **Filtrare pe Categorii**:
   - Chip-uri în partea de sus (Toate, Aperitive, Feluri Principale, etc.)
   - Tap pe un chip pentru a filtra

3. **Căutare**:
   - Bară de căutare în partea de sus
   - Caută în nume, ingrediente, descriere

4. **Selectare Preparat**:
   - Tap pe orice card pentru a deschide vizualizarea 3D

### Ecran Vizualizare 3D (DishDetailActivity)

1. **Gesture Controls**:
   - 🔄 **Rotire**: Glisează cu un deget (swipe/drag)
   - 🔍 **Zoom**: Pinch cu două degete (apropie/depărtează)
   - 🔁 **Reset**: Buton "Resetare Cameră" sau double-tap

2. **Info Panel**:
   - Afișează detalii complete despre preparat
   - Toggle cu FAB (butonul 💡 din dreapta)

3. **Navigare**:
   - Buton ← înapoi pentru lista de preparate

---

## 🎨 Personalizare

### Schimbă Culorile Brandului

Editează `app/src/main/res/values/colors.xml`:

```xml
<color name="primary">#D84315</color>      <!-- Culoarea principală -->
<color name="accent">#FFA726</color>       <!-- Culoarea accent -->
```

### Adaugă Preparate Noi

Editează `app/src/main/java/com/restaurant/menu3d/database/DishDatabase.kt` (linia ~77):

```kotlin
val sampleDishes = listOf(
    Dish(
        name = "Numele Preparatului",
        category = "Feluri Principale",
        description = "Descriere scurtă",
        ingredients = "Ingredient1, Ingredient2, Ingredient3",
        allergens = "Gluten, Lactoză",
        price = 45.00,
        modelFileName = "numele_modelului.glb",
        thumbnailPath = "thumbnails/thumbnail.jpg",
        isAvailable = true,
        preparationTime = 25,
        servingSize = "300g"
    ),
    // Adaugă mai multe...
)
```

Nu uita să adaugi fișierul GLB în `app/src/main/assets/models/`!

### Schimbă Numărul de Coloane în Grid

Editează `app/src/main/java/com/restaurant/menu3d/MainActivity.kt` (linia ~89):

```kotlin
val spanCount = if (resources.configuration.orientation ==
    android.content.res.Configuration.ORIENTATION_LANDSCAPE) 4 else 2
// Schimbă 4 și 2 cu valorile dorite
```

---

## 🐛 Troubleshooting

### Problema: "Model not found" la deschiderea unui preparat

**Cauză**: Fișierul GLB lipsește sau numele nu se potrivește.

**Soluție**:
1. Verifică că fișierul `.glb` există în `app/src/main/assets/models/`
2. Verifică că numele din cod (`modelFileName`) matches fișierul exact
3. Rebuild: `Build` → `Clean Project` → `Rebuild Project`

### Problema: Aplicația crashuiește la pornire

**Cauză**: Dependencies lipsă sau versiuni incompatibile.

**Soluție**:
1. `File` → `Invalidate Caches` → `Invalidate and Restart`
2. Șterge folder-ul `.gradle` și re-sync:
   ```bash
   rm -rf .gradle
   ```
3. În Android Studio: `File` → `Sync Project with Gradle Files`

### Problema: "OpenGL ES 3.0 not supported"

**Cauză**: Dispozitivul/emulatorul nu suportă OpenGL 3.0.

**Soluție**:
- **Emulator**: Creează un AVD nou cu System Image Google Play (API 31+)
- **Fizic**: Testează pe o tabletă mai nouă (2018+)

### Problema: Modelul 3D apare deformat/prea mare/prea mic

**Cauză**: Scala sau orientarea modelului în GLB.

**Soluție**:
1. Deschide modelul în Blender
2. Aplică Scale (Ctrl+A → Scale)
3. Asigură-te că orientarea e Y-up
4. Re-exportă ca GLB

### Problema: Performance scăzut (lag, FPS mic)

**Cauză**: Model prea complex sau tabletă veche.

**Soluție**:
1. Reduce polygon count în Blender (Modifiers → Decimate)
2. Comprimă texturile (max 1024x1024)
3. Testează pe o tabletă mai puternică

---

## 📂 Structura Proiectului

```
incercare_meniu/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/restaurant/menu3d/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── DishDetailActivity.kt
│   │   │   │   ├── Menu3DApplication.kt
│   │   │   │   ├── adapters/
│   │   │   │   │   └── DishAdapter.kt
│   │   │   │   ├── database/
│   │   │   │   │   ├── DishDao.kt
│   │   │   │   │   └── DishDatabase.kt
│   │   │   │   ├── models/
│   │   │   │   │   └── Dish.kt
│   │   │   │   ├── utils/
│   │   │   │   │   └── ModelLoader.kt
│   │   │   │   └── viewmodels/
│   │   │   │       └── DishViewModel.kt
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   ├── activity_dish_detail.xml
│   │   │   │   │   ├── item_dish_card.xml
│   │   │   │   │   └── info_panel.xml
│   │   │   │   ├── values/
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   └── themes.xml
│   │   │   │   └── drawable/
│   │   │   │       ├── rounded_background.xml
│   │   │   │       └── ic_arrow_back.xml
│   │   │   ├── assets/
│   │   │   │   └── models/           ← ADAUGĂ MODELELE GLB AICI
│   │   │   │       ├── *.glb
│   │   │   │       └── ...
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🚢 Pregătire pentru Producție

### 1. Generează APK de Release:

```
Build → Generate Signed Bundle / APK → APK
Selectează keystore (sau creează unul nou)
Build variant: release
Finish
```

### 2. Optimizări Recomandate:

În `app/build.gradle.kts`:

```kotlin
buildTypes {
    release {
        isMinifyEnabled = true  // Activează ProGuard
        isShrinkResources = true  // Reduce dimensiunea APK
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

### 3. Testare pe Multiple Dispozitive:

- Minim 3 tablete diferite (low-end, mid-range, high-end)
- Diferite versiuni Android (8.0, 10, 12, 14)
- Orientare portrait și landscape

---

## 📝 License

Acest proiect este creat pentru uz educațional și demonstrativ.

---

## 👨‍💻 Suport

Dacă întâmpini probleme:

1. Verifică secțiunea **Troubleshooting** de mai sus
2. Asigură-te că ai urmat **toți pașii** din instalare
3. Verifică că modelele GLB sunt în folder-ul corect

---

## 🎉 Finalizare

**Aplicația este gata de utilizare!**

Pași finali:
1. ✅ Adaugă toate modelele GLB în `assets/models/`
2. ✅ Build și testează pe tabletă
3. ✅ Personalizează cu preparatele restaurantului tău
4. ✅ Enjoy! 🍽️

**Succes cu aplicația ta de meniu 3D!** 🚀
