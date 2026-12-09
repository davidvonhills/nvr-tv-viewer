# NVR TV Viewer

Jednoduchá Android TV aplikácia: mriežka 2×2 so 4 RTSP kamerami (napr. Reolink NVR).

- Mriežka používa **sub** stream, výber šípkami, **OK** = kamera na celú obrazovku v **main** rozlíšení.
- **OK** alebo **Späť** = návrat do mriežky.
- **Podržať OK** (alebo tlačidlo Menu) = nastavenia streamov.
- V nastaveniach sa pri písaní do jedného poľa druhé predvyplní (main ↔ sub).

Reolink NVR: `rtsp://user:heslo@IP_NVR:554/Preview_01_main` / `Preview_01_sub` (kanál 02, 03, 04 …).
Na NVR musí byť zapnutý RTSP port.

APK sa zostaví automaticky cez GitHub Actions – nájdeš ho v sekcii **Releases**.
