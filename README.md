<p align="center"><img src="app/src/main/res/drawable-xhdpi/banner.png" width="480" alt="NVR Viewer"></p>

# NVR Viewer pre Android TV

Jednoduchá aplikácia pre Android TV, ktorá zobrazí **4 IP kamery v mriežke 2×2**.
Funguje s akýmkoľvek RTSP streamom: Reolink NVR, Hikvision, Dahua, samostatné IP kamery a podobne.

Jazyk sa prispôsobí nastaveniu televízora: slovenčina, čeština, angličtina, nemčina, poľština, maďarčina, francúzština, španielčina, taliančina (inak angličtina).

> **English:** Simple Android TV app showing 4 RTSP cameras in a 2×2 grid (sub streams). Arrows select a camera, **OK** opens it full screen (main stream), **OK/Back** returns, **hold OK** opens settings. The UI follows the TV language (EN, SK, CS, DE, PL, HU, FR, ES, IT). Download the APK from [Releases](../../releases/latest).

## Stiahnutie

👉 **[Najnovšie APK v sekcii Releases](../../releases/latest)** – súbor `NVR-TV-Viewer.apk`

## Ovládanie

| Tlačidlo | Akcia |
|---|---|
| Šípky | výber kamery (modrý rámik) |
| **OK** | vybraná kamera na celú obrazovku v plnom rozlíšení (main stream) |
| **OK** alebo **Späť** | návrat do mriežky |
| **Podržať OK** alebo **Menu** | nastavenia streamov |

V mriežke sa používa **sub stream** (menšie rozlíšenie), aby televízor zvládol 4 kamery naraz.
Na celej obrazovke beží **main stream** a ostatné kamery sa dočasne zastavia.
Po výpadku spojenia sa stream sám znova pripojí.

## Inštalácia na televízor

1. Stiahni `NVR-TV-Viewer.apk` a nahraj ho na USB kľúč, alebo ho pošli do TV aplikáciou *Send Files to TV*.
2. V televízore otvor APK správcom súborov (napr. *File Commander*, *X-plore*).
3. Povoľ inštaláciu z neznámych zdrojov pre tohto správcu súborov.
4. Pri prvom spustení zadaj adresy streamov.

## Nastavenie streamov

Pre každú kameru sú dve polia: **Main** a **Sub**. Keď začneš písať do jedného, druhé sa vyplní automaticky
(s koncovkou `main` ↔ `sub`), stačí ho skontrolovať.

### Reolink NVR

Na NVR najprv zapni RTSP: *Nastavenia → Sieť → Pokročilé → Nastavenia portov → RTSP*.

```
rtsp://POUŽÍVATEĽ:HESLO@IP_NVR:554/Preview_01_main
rtsp://POUŽÍVATEĽ:HESLO@IP_NVR:554/Preview_01_sub
```

Pre ďalšie kamery zmeň číslo kanála: `Preview_02_…`, `Preview_03_…`, `Preview_04_…`.
Kamery zapojené cez PoE priamo do NVR nemajú vlastnú IP v sieti – vždy sa používa IP adresa NVR.

### Iné značky (príklady)

```
Hikvision:  rtsp://user:heslo@IP:554/Streaming/Channels/101   (sub: 102)
Dahua:      rtsp://user:heslo@IP:554/cam/realmonitor?channel=1&subtype=0   (sub: subtype=1)
```

> Prihlasovacie údaje sa ukladajú iba v televízore. RTSP port nesprístupňuj do internetu.

## Zostavenie zo zdrojového kódu

Každý push do vetvy `main` automaticky zostaví APK cez GitHub Actions a zverejní ho v Releases.
Lokálne: otvor projekt v Android Studiu, alebo spusti `gradle assembleRelease` (Gradle 8.9, JDK 17).

## Licencia

© 2026 David Martinko

Tento program je slobodný softvér pod licenciou **GNU General Public License v3.0** – pozri [LICENSE](LICENSE).

Aplikácia používa **LibVLC** © VideoLAN (LGPL 2.1) a knižnice **AndroidX** (Apache 2.0) –
podrobnosti v [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
