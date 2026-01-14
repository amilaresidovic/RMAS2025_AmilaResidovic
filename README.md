# SmartHeat - Faza 2 
## Digitalno očitavanje kalorimetra


### Svrha aplikacije
Cilj aplikacije je olakšati očitavanje, smanjiti greške u ručnom zapisivanju i omogućiti korisnicima digitalni uvid u potrošnju grijanja.

---

### Implementirane funkcionalnosti

#### Login ekran
- Firebase Authentication (prijava putem emaila i lozinke)
- Upravljanje stanjem pomoću StateFlow (Idle, Loading, Success, Error)
- Validacija unosa i prikaz grešaka putem Toast poruka
- Automatska navigacija na Home ekran nakon uspješne prijave

#### Home ekran
- Prikaz korisničkih podataka (ime korisnika i korisnički broj)
- Dugme za otvaranje kamere i prelazak na AddReading ekran
- Bottom Navigation Bar (Home, Notifikacije, Profil)
- Logout funkcionalnost

#### AddReading ekran
- Placeholder slika
- Unos stanja kalorimetra putem TextField-a sa numeričkom tastaturom
- Spremanje očitanja u Cloud Firestore
- Toast poruka o uspješnom slanju ili grešci

#### Navigacija
- NavGraph sa definisanim rutama
- Automatska provjera login statusa pri pokretanju aplikacije
- Type-safe navigacija pomoću sealed class

---

### Arhitektura aplikacije

Aplikacija koristi **MVVM (Model–View–ViewModel)** arhitekturu.

#### UI Layer
- **LoginScreen** - Ekran za prijavu korisnika
- **HomeScreen** - Glavni ekran sa korisničkim informacijama
- **AddReadingScreen** - Ekran za unos novog očitanja
- **NavGraph** - Definicija navigacije između ekrana

#### ViewModel Layer
- **FirebaseAuthViewModel** - Upravljanje autentifikacijom
    - `login(email, password)` - Prijava korisnika
    - `logout()` - Odjava korisnika
    - `LoginState` - Praćenje stanja (Idle, Loading, Success, Error)
- **FirestoreViewModel** - Upravljanje podacima
    - `insertReading()` - Dodavanje očitanja u bazu
    - `InsertState` - Praćenje stanja inserta

#### Data Layer
- **Firebase Authentication** - Autentifikacija korisnika
- **Cloud Firestore**
    - Kolekcija: `readings`
    - Polja: `userEmail`, `customerNumber`, `reading`, `date`

---

### Upute za pokretanje aplikacije

#### 1. Preuzimanje projekta
```bash
git clone https://github.com/amilaresidovic/RMAS2025_AmilaResidovic
cd RMAS2025_AmilaResidovic
```

#### 2. Otvaranje u Android Studio
- Otvoriti Android Studio
- Odabrati folder **RMAS2025_AmilaResidovic**

#### 3. Firebase konfiguracija
- Kreirati Firebase projekat na **console.firebase.google.com**
- Dodati Android aplikaciju sa sljedećim package name: `com.example.zavrsniprojekat`
- Preuzeti fajl **google-services.json**
- Smjestiti fajl u **app** folder projekta
- Omogućiti **Firebase Authentication** (Sign-in method: Email/Password)
- Omogućiti **Cloud Firestore Database** (start in test mode)
- Kreirati test korisnika (email i password za prijavu u aplikaciju)

#### 4. Pokretanje aplikacije
- U Android Studio kliknuti **Sync Now**
- Povezati Android uređaj ili pokrenuti emulator
- Prijaviti se u aplikaciju koristeći test korisnički nalog

---
