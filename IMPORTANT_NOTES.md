# ⚠️ NOTE IMPORTANTE - Citește Înainte de Build

## 🔧 Posibile Probleme de Compilare și Soluții

### 1. Eroare: "Cannot resolve symbol 'databinding'"

**Cauză**: View Binding nu este activat sau Gradle nu a generat clasele.

**Soluție**:
```kotlin
// În app/build.gradle.kts, verifică că există:
buildFeatures {
    viewBinding = true
}
```

Apoi rulează:
```
Build → Clean Project
Build → Rebuild Project
```

---

### 2. Eroare: "Unresolved reference: ActivityMainBinding"

**Cauză**: Gradle nu a generat clasele de binding.

**Soluție**:
1. Asigură-te că `viewBinding = true` este în build.gradle.kts
2. Sync Gradle: `File → Sync Project with Gradle Files`
3. Rebuild: `Build → Rebuild Project`
4. Dacă persistă, invalidate caches: `File → Invalidate Caches → Invalidate and Restart`

---

### 3. Eroare: "Plugin with id 'kotlin-kapt' not found"

**Cauză**: Plugin-ul kapt lipsește din configurare.

**Soluție**:

În `app/build.gradle.kts`, linia 4 trebuie să fie:
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")  // ← Asigură-te că există
}
```

---

### 4. Eroare la Dependencies: "Could not resolve com.google.android.filament"

**Cauză**: Repository-ul Maven Central nu este configurat.

**Soluție**:

Verifică `settings.gradle.kts` (sau `build.gradle.kts` project-level):
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()  // ← Trebuie să existe
    }
}
```

---

### 5. Warning: "Namespace not specified"

**Cauză**: Android Gradle Plugin 8.0+ necesită namespace explicit.

**Soluție**:

În `app/build.gradle.kts`, asigură-te că există:
```kotlin
android {
    namespace = "com.restaurant.menu3d"  // ← Trebuie să fie pe linia 8
    compileSdk = 34
    // ...
}
```

---

### 6. Eroare: "R.layout.activity_main cannot be resolved"

**Cauză**: Resources nu sunt găsite sau package name e greșit.

**Soluție**:
1. Verifică că namespace-ul e corect: `com.restaurant.menu3d`
2. Clean & Rebuild:
   ```
   Build → Clean Project
   Build → Rebuild Project
   ```
3. Verifică că toate layout-urile XML sunt în `app/src/main/res/layout/`

---

### 7. Crash la Rulare: "ClassNotFoundException: Menu3DApplication"

**Cauză**: AndroidManifest.xml are referință greșită la Application class.

**Soluție**:

În `AndroidManifest.xml`, verifică linia 25:
```xml
<application
    android:name=".Menu3DApplication"  ← Trebuie să înceapă cu punct
```

---

### 8. Crash: "java.lang.UnsatisfiedLinkError" legat de Filament

**Cauză**: Native libraries Filament lipsesc sau arhitectura nu e suportată.

**Soluție**:

În `app/build.gradle.kts`, verifică:
```kotlin
defaultConfig {
    ndk {
        abiFilters.add("armeabi-v7a")
        abiFilters.add("arm64-v8a")
    }
}
```

Dacă testezi pe emulator x86:
```kotlin
ndk {
    abiFilters.add("x86")
    abiFilters.add("x86_64")
}
```

---

### 9. Eroare: "Manifest merger failed"

**Cauză**: Conflict între manifest-uri sau atribute lipsă.

**Soluție**:

Verifică `AndroidManifest.xml`:
- Adaugă `tools:replace="android:theme"` dacă e necesar
- Verifică că toate activitățile au `android:name` corect

---

### 10. SearchBar nu se găsește: "Unresolved reference: SearchBar"

**Cauză**: Material Design 3 nu include SearchBar în toate versiunile.

**Soluție Alternativă**:

În `activity_main.xml`, înlocuiește SearchBar cu SearchView clasic:

```xml
<!-- Înlocuiește acest bloc: -->
<com.google.android.material.search.SearchBar
    android:id="@+id/searchBar"
    ... />

<!-- Cu: -->
<androidx.appcompat.widget.SearchView
    android:id="@+id/searchView"
    android:layout_width="0dp"
    android:layout_height="56dp"
    android:layout_margin="16dp"
    app:queryHint="@string/search_hint"
    app:iconifiedByDefault="false"
    app:layout_constraintTop_toBottomOf="@id/toolbar"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent" />
```

Apoi actualizează `MainActivity.kt` (elimină secțiunea setupSearch dacă e nevoie).

---

## 🎯 Verificări Pre-Build (Checklist)

Înainte de a rula aplicația, verifică:

- [ ] `app/src/main/assets/models/` există și conține fișiere .glb
- [ ] `build.gradle.kts` (app level) conține toate dependencies
- [ ] `viewBinding = true` este activat
- [ ] `kotlin-kapt` plugin este adăugat
- [ ] AndroidManifest.xml conține ambele activități (MainActivity și DishDetailActivity)
- [ ] Toate fișierele Kotlin sunt în `com.restaurant.menu3d` package
- [ ] Gradle Sync a rulat cu succes (fără erori)
- [ ] Internet connection este activă (pentru download dependencies)

---

## 📱 Testare Pas cu Pas

### Pasul 1: Verifică Gradle Sync
```
File → Sync Project with Gradle Files
Așteaptă să se finalizeze (1-5 minute)
Verifică tab-ul "Build" pentru erori
```

### Pasul 2: Clean & Rebuild
```
Build → Clean Project
Build → Rebuild Project
Verifică că nu sunt erori
```

### Pasul 3: Conectează Dispozitiv
```
USB Debugging activat pe tabletă
Dispozitiv apare în dropdown Android Studio
```

### Pasul 4: Run
```
Click pe butonul ▶️ Run 'app'
Așteaptă build (1-3 minute prima dată)
Aplicația se instalează automat
```

### Pasul 5: Verifică Logcat
```
View → Tool Windows → Logcat
Filtrează după "Menu3D" sau "Filament"
Verifică că nu sunt crash-uri
```

---

## 🔍 Debug Tips

### Vezi Erori de Database:
```kotlin
// În DishDatabase.kt, adaugă logging:
override fun onCreate(db: SupportSQLiteDatabase) {
    super.onCreate(db)
    android.util.Log.d("DishDatabase", "Database created!")
    // ... rest of code
}
```

### Vezi Încărcarea Modelelor:
```
Verifică Logcat pentru tag-ul "ModelLoader"
Ar trebui să vezi: "Încărcare model: nume_model.glb"
Și: "Model încărcat cu succes: nume_model.glb"
```

### Performance Monitoring:
```
În Android Studio:
View → Tool Windows → Profiler
Selectează aplicația
Monitorizează CPU, Memory, Network
```

---

## 🛡️ Fallback pentru Model Lipsă

Dacă modelele GLB lipsesc, aplicația va arăta o eroare dar NU va crasha.
Error handling este implementat în `DishDetailActivity.kt`.

Totuși, pentru a evita frustrarea, asigură-te că adaugi cel puțin UN model GLB pentru testare.

---

## 📝 Modificări Rapide pentru Testare

### Testează fără modele 3D (doar UI):

În `MainActivity.kt`, adaugă un Toast în `onDishClicked`:

```kotlin
private fun onDishClicked(dish: Dish) {
    Toast.makeText(this, "Clicked: ${dish.name}", Toast.LENGTH_SHORT).show()
    // Comentează deschiderea DishDetailActivity pentru testare UI
    // val intent = Intent(...)
    // startActivity(intent)
}
```

### Testează doar viewer-ul 3D:

În `DishDetailActivity.kt`, hard-code un model pentru testare:

```kotlin
private fun loadDishData() {
    // Skip database load pentru testare
    load3DModel("test_model.glb")  // Pune un model .glb de test
}
```

---

## ✅ Semne că Totul Funcționează Corect

1. **Gradle Sync**: "BUILD SUCCESSFUL" în tab-ul Build
2. **Compilare**: Fără erori roșii în Messages
3. **Instalare**: APK se instalează pe dispozitiv
4. **Launch**: Aplicația se deschide fără crash
5. **UI**: Vezi grid-ul cu preparate (chiar dacă fără imagini)
6. **Navigation**: Poți da click pe carduri
7. **3D Viewer**: Se deschide ecranul (chiar dacă modelul lipsește, vezi mesaj de eroare, nu crash)

---

## 🚨 Când să Ceri Ajutor

Dacă după toate încercările de mai sus:
- Gradle Sync eșuează repetat
- Build-ul eșuează cu erori necunoscute
- Aplicația crashuiește imediat la launch
- Filament nu se inițializează (UnsatisfiedLinkError persistent)

Atunci:
1. Verifică versiunea Android Studio (minim Hedgehog 2023.1.1)
2. Verifică JDK version (minim JDK 17)
3. Curăță complet gradle cache:
   ```bash
   rm -rf ~/.gradle/caches/
   rm -rf .gradle/
   ```
4. Re-import proiectul în Android Studio

---

## 🎉 Succes!

Dacă ai urmat toți pașii și ai rezolvat eventualele erori, aplicația ta de meniu 3D este gata să fie folosită!

**Happy Coding!** 🚀
