# MojITServis

Demonstracijska mobilna aplikacija za Android (Java, XML), namenjena naročanju računalniških naprav na servis. Uporabnik na začetnem zaslonu izbere napravo, nato pa v obrazcu vnese kontaktne podatke, vrsto posega, opis težave, termin obiska ter želeni način kontakta in zahtevek potrdi.

## Funkcionalnosti

- **Izbira naprave (`MainActivity`)**:
  - Začetni zaslon s tremi slikovnimi gumbi (`Računalnik`, `Telefon`, `Tiskalnik`) in kratkimi opisi.
  - Prehod v `RezervacijaActivity` z eksplicitnim `Intent` in posredovanjem izbrane naprave prek `putExtra`.
- **Obrazec za rezervacijo (`RezervacijaActivity`)**:
  - Pomični obrazec (`ScrollView`) z naslovom, ki prikazuje izbrano napravo, in delujočim gumbom za nazaj.
  - Vnosna polja (`EditText`) za ime in priimek, e-poštni naslov, telefonsko številko ter večvrstični opis težave z ustreznimi tipi tipkovnic (`textPersonName`, `textEmailAddress`, `phone`, `textMultiLine`).
  - Izbirnik `Spinner` za vrsto posega (`Diagnostika`, `Popravilo`, `Nadgradnja`, `Drugo`) z `ArrayAdapter` in `OnItemSelectedListener`.
  - Izbira datuma in ure z `DatePickerDialog` in `TimePickerDialog` prek `DialogFragment`.
  - Izbira načina kontakta z `RadioGroup` (`E-pošta`, `Telefonski klic`, `SMS`) in obvestilom `Toast` ob spremembi.
  - Preverjanje obveznih podatkov, veljavnosti e-poštnega naslova ter preprečevanje izbire datuma v preteklosti.
  - Povzetek rezervacije v pogovornem oknu `AlertDialog` z gumboma `POTRDI` in `PREKLIČI`.

## Posnetki zaslona

| Izbira naprave | Obrazec za rezervacijo | Potrditev zahtevka |
| :---: | :---: | :---: |
| ![Izbira naprave](screenshots/01_izbira_naprave.png) | ![Obrazec za rezervacijo](screenshots/02_obrazec_rezervacija.png) | ![Potrditev zahtevka](screenshots/03_potrditev_dialog.png) |

## Tehnične zahteve

- Jezik: Java 11
- Uporabniški vmesnik: XML (Material 3, `AppCompatActivity`)
- Minimalni SDK: API 24 (Android 7.0)
- Ciljni SDK: API 37
