# Tier Display (Fabric, Minecraft 26.1.2)

## Build lewat GitHub
1. Buat repository baru, upload semua isi folder ini (termasuk `.github`).
2. Buka tab **Actions** > **Build mod** > tunggu centang hijau.
3. Unduh **tierdisplay-jar** di bagian Artifacts, ekstrak.
4. Taruh `.jar` di folder `mods` bersama Fabric API (Fabric Loader 0.19.3+, Java 25).

## Command
- `/tier set <player> <mode> <tier>`
- `/tier self <mode> <tier>`
- `/tier all <mode> <tier>` (semua selain kamu; `/tier set` lebih diprioritaskan)
- `/tier remove self | all | player <nama>`
- `/tier show <mode|auto>`
- `/tier toggle`, `/tier list`, `/tier reload`

Mode: mace, sword, axe, vanilla, pot, nethop, smp, uhc
Tier: LT5 HT5 LT4 HT4 LT3 HT3 LT2 HT2 LT1 HT1
