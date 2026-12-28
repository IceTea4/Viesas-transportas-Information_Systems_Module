# Viešasis transportas

„Viešasis transportas“ – „Android“ programėlė, skirta viešojo transporto duomenims ir kelionėms valdyti. Programėlė leidžia peržiūrėti maršrutus bei stoteles, tvarkyti transporto informaciją ir analizuoti kelionių duomenis.

## Funkcijos

- Vartotojų registracija, prisijungimas ir rolėmis pagrįstos funkcijos.
- Maršrutų ir autobusų stotelių peržiūra bei tvarkymas.
- Maršrutų paieška ir kelionių informacijos peržiūra.
- Transporto priemonių valdymas.
- Kelionių, stotelių, piko valandų ir transporto tipų statistika.
- Pranešimai ir kelionių priminimai.
- Pagalbos pokalbis su „Gemini“ dirbtinio intelekto API.

## Technologijos

- Kotlin
- „Android Jetpack Compose“ ir „Material 3“
- „Room“ vietinei duomenų bazei
- „Koin“ priklausomybių injekcijai
- „Navigation Compose“
- „OkHttp“ ir „Gson“ tinklo užklausoms bei JSON apdorojimui

## Reikalavimai

- „Android Studio“ su „Android SDK 35“
- JDK 17 arba naujesnė versija
- „Android“ emuliatorius arba įrenginys su „Android 12“ (API 31) ar naujesne versija

## Paleidimas

1. Nuklonuokite saugyklą ir atidarykite ją „Android Studio“:

   ```bash
   git clone https://github.com/IceTea4/Viesas-transportas-Information_Systems_Module.git
   ```

2. „Android Studio“ palaukite, kol bus baigtas „Gradle“ sinchronizavimas.
3. Pasirinkite emuliatorių arba prijungtą „Android“ įrenginį ir paleiskite `app` konfigūraciją.

Taip pat galima sukurti derinimo APK iš „Windows“ terminalo:

```powershell
.\gradlew.bat :app:assembleDebug
```

APK failas sukuriamas `app/build/outputs/apk/debug/` kataloge.

## „Gemini“ API rakto nustatymas

API raktas reikalingas pagalbos pokalbio funkcijai. Projekto šakniniame kataloge sukurkite arba papildykite `local.properties` failą:

```properties
GEMINI_API_KEY=įrašykite_savo_api_raktą
```

Raktą taip pat galima pateikti `GEMINI_API_KEY` aplinkos kintamuoju. Jei abu variantai nustatyti, naudojama `local.properties` reikšmė. Pakeitę raktą, iš naujo sukurkite projektą. Neskelbkite ir neįtraukite tikro API rakto į versijų valdymą.

## Duomenys

Programėlė naudoja vietinę „Room“ duomenų bazę. Paleidimo metu ji užpildoma demonstraciniais duomenimis, o ankstesni duomenys išvalomi. Todėl programėlėje atlikti duomenų pakeitimai neišlieka po kito paleidimo.
