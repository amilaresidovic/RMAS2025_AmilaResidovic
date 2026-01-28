# SmartHeat - Faza 3
## Digitalno očitavanje kalorimetra

**Link za GitHub repozitorij:**  
[https://github.com/amilaresidovic/RMAS2025_AmilaResidovic](https://github.com/amilaresidovic/RMAS2025_AmilaResidovic)

---

### Svrha aplikacije
SmartHeat je Android aplikacija koja omogućava digitalno očitavanje kalorimetara pomoću automatskog OCR prepoznavanja.  
Aplikacija olakšava proces slanja mjesečnih očitanja, eliminiše greške kod ručnog unosa i pruža korisnicima pregled historije potrošnje.

---

### Ključne funkcionalnosti
- Automatsko prepoznavanje brojeva sa kalorimetra (ML Kit OCR)
- Pametna kontrola perioda očitanja (omogućeno samo 1-10. u mjesecu)
- Push notifikacije kao podsjetnik
- Kompletan CRUD za očitanja
- Cloud pohrana podataka (Firebase)

---

### Implementirane funkcionalnosti

#### Autentifikacija
- **Login Screen** - Firebase Authentication (email i lozinka)
- **Register Screen** - Registracija novih korisnika
- **Forgot Password Screen** - Reset lozinke putem email-a

#### Glavne funkcionalnosti
- **Home Screen** - Prikaz korisnika i period očitanja
- **Camera Activity (OCR)** – CameraX + ML Kit Text Recognition  
- **Add Reading Screen** - CREATE operacija, dodavanje očitanja u Firestore
- **History Screen** - READ, UPDATE, DELETE operacije, edit dialog, delete dugme
- **Period Screen** - Status perioda očitanja
- **Notifications Screen** - Notifikacije unutar aplikacije i push notifikacije
- **Profile Screen** - Korisnički podaci i logout

---

### Korištene tehnologije

**Frontend:**
- Kotlin
- Jetpack Compose
- Material Design 3

**Backend i baza:**
- Firebase Authentication
- Firebase Firestore
- SharedPreferences

**Biblioteke:**
- ML Kit Text Recognition (OCR)
- CameraX (kamera)
- WorkManager (background notifikacije)
- Coil (učitavanje slika)
- ExifInterface (rotacija slika)
- Navigation Compose

**Arhitektura:**
- MVVM (Model-View-ViewModel)
- StateFlow (state management)
- Coroutines (asinhroni zadaci)

---

### Arhitektura aplikacije

#### UI Layer
- 10 Compose ekrana: Welcome, Login, Register, ForgotPassword, Home, AddReading, History, Period, Notifications, Profile
- Posebna CameraActivity za OCR funkcionalnost
- NavGraph za navigaciju

#### ViewModel Layer
- **FirebaseAuthViewModel** - login, logout
- **RegisterViewModel** - registracija
- **UserDataViewModel** - korisnički podaci
- **FirestoreViewModel** - CRUD: insert, load, update, delete
- **ForgotPasswordViewModel** - reset lozinke
- **PeriodViewModel** - period logika 1-10.
- **CheckWorker** - push notifikacije

#### Data Layer
- Firebase Authentication
- Cloud Firestore
- Model klase (data modeli)
    - User – podaci o korisniku
    - Reading – očitanje kalorimetra
---



### Upute za pokretanje aplikacije

#### 1. Preuzimanje projekta
```gradle
git clone https://github.com/amilaresidovic/RMAS2025_AmilaResidovic
cd RMAS2025_AmilaResidovic
```
## Otvaranje u Android Studio

1. Pokrenuti Android Studio
2. File → Open → Odabrati **RMAS2025_AmilaResidovic** folder
3. Sync Gradle

---

## Firebase konfiguracija

### 3.1 Kreiranje Firebase projekta
- Otvoriti [https://console.firebase.google.com/](https://console.firebase.google.com/)
- Kreirati novi projekat: **SmartHeat**

### 3.2 Dodavanje Android aplikacije
- Add app → Android
- Package name: `com.example.zavrsniprojekat`
- Preuzeti **google-services.json**
- Kopirati **google-services.json** u **app/** folder

### 3.3 Omogućavanje servisa
- Firebase Console → Authentication → Sign-in method → **Email/Password → Enable**
- Firebase Console → Firestore Database → **Create database → Start in test mode**

### 3.4 Kreiranje test korisnika
- Authentication → Users → Add user
- Email: `test@test.com`
- Password: `test123`

---

## 4. Dodatne zavisnosti u `app/build.gradle`

**Firebase**
```gradle
implementation(platform("com.google.firebase:firebase-bom:34.7.0"))
implementation("com.google.firebase:firebase-auth")
implementation("com.google.firebase:firebase-firestore")
```
**CameraX (kamera)**

```gradle
implementation("androidx.camera:camera-camera2:1.3.1")
implementation("androidx.camera:camera-lifecycle:1.3.1")
implementation("androidx.camera:camera-view:1.3.1")
```

**ML Kit OCR**
```gradle
implementation("com.google.mlkit:text-recognition:16.0.0") 
```

**Coil (učitavanje slika)**
```gradle
implementation("io.coil-kt:coil-compose:2.5.0") 
```
**WorkManager**
```gradle
implementation("androidx.work:work-runtime-ktx:2.9.0")
```
**ExifInterface (rotacija slika)**
```gradle
implementation("androidx.exifinterface:exifinterface:1.3.7") 
```
---

## 5. Dodatne permisije u `AndroidManifest`


```gradle
<uses-feature android:name="android.hardware.camera" 
android:required="false" /> 
<uses-permission android:name="android.permission.CAMERA" /> 
<uses-permission android:name="android.permission.INTERNET" /> 
<uses-permission 
android:name="android.permission.POST_NOTIFICATIONS"/>

<activity
            android:name=".CameraActivity"
            android:exported="false"
            android:screenOrientation="portrait"
            android:theme="@style/Theme.ZavrsniProjekat" />
```
---
## 6. Pokretanje

* Sync Project with Gradle Files
* Spojiti Android uređaj ili pokrenuti emulator   
* Run  
* Prijaviti se sa test korisnikom (test@test.com / test123) 
---
## Testiranje funkcionalnosti - Testiranje Period Screen-a

Period kontrola omogućava skeniranje kalorimetra isključivo u periodu od 1. do 10. dana u mjesecu.  
Van definisanog perioda dugme za skeniranje je onemogućeno.

### Period AKTIVAN (1-10. dan)
1. Zatvoriti aplikaciju
2. Promijeniti datum telefona:
    - Settings → System → Date & time
    - Isključiti opciju `Use network-provided time`
    - Postaviti datum na 5. januar 2026 (ili bilo koji dan od 1. do 10.)
3. Otvoriti aplikaciju ponovo
4. Prijaviti se (Login)
5. Home Screen → Dugme „Slikaj kalorimetar“ je omogućeno
6. Period Screen → Status: „Period aktivan“

### Period NEAKTIVAN (11-31. dan)
1. Zatvoriti aplikaciju
2. Promijeniti datum na 15. januar 2026 (ili bilo koji dan od 11. do 31.)
3. Otvoriti aplikaciju ponovo
4. Home Screen → Dugme za skeniranje je onemogućeno
5. Period Screen → Status: „Period neaktivan“
---
## Testiranje funkcionalnosti - Testiranje Push Notifikacija

Push notifikacije se automatski šalju u sljedećim scenarijima:
- **1. dan:** „Period za očitanje je aktivan. Pošaljite očitanje do 10.“
- **9. dan:** „Sutra je posljednji dan!“
- **10. dan:** „Posljednji dan za očitanje!“
- **11. dan:** „Niste poslali očitanje ovaj mjesec!“

### Postupak testiranja (važi za sve scenarije)
1. Zatvoriti aplikaciju
2. Otvoriti **Settings → Date & time**
3. Isključiti opciju Use network-provided time
4. Postaviti datum na željeni dan (1, 9, 10 ili 11)
5. Otvoriti aplikaciju
6. Prikazuje se push notifikacija sa odgovarajućim tekstom i zvukom













