# Lekce 06 — lokalizace a oprávnění

Zadání: https://www.michalmiklas.cz/vyuka/mobilni-technologie/lekce-06-manifest-zdroje.html?u=s

## Čtyři stavy karty polohy

| Stav | Akce a očekávané chování | Snímek |
| --- | --- | --- |
| Dosud nepožádáno | Zjistit moji polohu otevře systémovou žádost. | `lekce-06-poloha-prvni.png` |
| Zamítnuto | Další kliknutí nejprve ukáže vlastní vysvětlení přínosu. Teprve Pokračovat otevře další systémovou žádost. | `lekce-06-poloha-vysvetleni.png` |
| Trvale zamítnuto | Karta vysvětluje dostupnost zbytku aplikace a nabídne pouze Nastavení. Systémový dialog se neotevírá. | `lekce-06-poloha-trvale.png` |
| Uděleno | Karta zobrazí poslední známé síťové souřadnice, případně vysvětlení, že zatím nejsou dostupné. | `lekce-06-poloha-povoleno.png` |

`shouldShowRequestPermissionRationale()` vrací false před první žádostí i po trvalém zamítnutí. Proto samotné false při startu nestačí. Trvalé zamítnutí vyhodnocujeme až v callbacku zamítnuté žádosti. Stav i otevřené vysvětlení přežijí rotaci pomocí `rememberSaveable`. Při návratu z Nastavení znovu kontrolujeme oprávnění a načteme polohu; při odebrání odstraníme staré souřadnice.

Používáme `ACCESS_COARSE_LOCATION`, protože k orientaci při zápisu počasí stačí okolí uživatele. Přibližná poloha odpovídá oblasti asi 3 km², přesná poloha (`ACCESS_FINE_LOCATION`) bývá přibližně do 50 metrů, někdy v jednotkách metrů. Přesnou adresu ani navigaci aplikace nepotřebuje. Zdroj: [Android — Location permissions](https://developer.android.com/develop/sensors-and-location/location/permissions#accuracy).

Každému čtení `LocationManager.getLastKnownLocation(NETWORK_PROVIDER)` předchází kontrola oprávnění; `SecurityException` řeší i odebrání mezi kontrolou a čtením. Chybějící poskytovatel nebo null mají lokalizovanou hlášku. Nežádáme o přesnou ani o polohu na pozadí a nepřidáváme Google Play services.

## Opakování kontroly

```sh
adb shell pm revoke cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION
adb shell pm clear-permission-flags cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed
adb shell am force-stop cz.utb.meteodenik
adb shell am start -n cz.utb.meteodenik/.MainActivity
```

Po první žádosti zamítnout, znovu kliknout, potvrdit vysvětlení a znovu zamítnout. Potom otevřít Nastavení a povolit přístup. Síťový poskytovatel může na emulátoru vrátit null i po `adb emu geo fix`; to není důvod vymýšlet souřadnice nebo použít GPS namísto zadaného síťového poskytovatele.

## Lokalizace

Výchozí české zdroje a `values-en/strings.xml` obsahují shodné klíče. Titulek používá `pluralStringResource` s počtem předaným jako výběr tvaru i formátovací argument; český plurál má one/few/many/other. Detail používá `detail_souhrn` s číslovanými parametry města a teploty. Čísla formátují prostředky podle jazyka aplikace. `locale_config.xml` zpřístupňuje češtinu a angličtinu v systémových jazycích aplikací (Android 13+).

```sh
adb shell cmd locale set-app-locales cz.utb.meteodenik --locales cs
adb shell cmd locale set-app-locales cz.utb.meteodenik --locales en
```

Snímky: `lekce-06-cs.png`, `lekce-06-en.png`.

Staré konzolové ukázky ve složce `cv04` nejsou obrazovky aplikace a zůstávají studijními příklady předchozí lekce.

## Výsledek ověření (9. 11. 2026)

- Emulátor Medium Phone, Android API 37, target aplikace 36.
- `./gradlew :app:assembleDebug :app:lintDebug --no-configuration-cache`: úspěch, 0 chyb a 27 upozornění (mj. verze knihoven a nepoužité starší zdroje), žádné `MissingTranslation` ani `HardcodedText`.
- Oba jazyky ověřeny na běžící aplikaci: 3 záznamy / 3 records a 21,4 °C / 21.4 °C.
- První dialog, zamítnutí, vysvětlení před druhým dialogem, druhé zamítnutí a povolení přes Nastavení prošly ručně na emulátoru. Reset příznaků proveden příkazy výše.
- Síťový poskytovatel na tomto emulátoru vrátil null; snímek uděleného oprávnění tedy dokládá skutečnou větev s nedostupnou polohou. Nenulové souřadnice nebyly na tomto emulátoru dostupné.

![Česky](lekce-06-cs.png)
![Anglicky](lekce-06-en.png)
![První žádost](lekce-06-poloha-prvni.png)
![Vysvětlení](lekce-06-poloha-vysvetleni.png)
![Trvalé zamítnutí](lekce-06-poloha-trvale.png)
![Povoleno, chybějící souřadnice](lekce-06-poloha-povoleno.png)
