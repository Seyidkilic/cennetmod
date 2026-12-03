# Heaven Dimension (`v1.1`)

A Minecraft 1.21.1 Fabric mod adding a floating-island dimension, custom ores and gear, ring-shaped sky villages, and custom villager professions.

## Requirements
- Minecraft `1.21.1`
- Fabric Loader (matching your `gradle.properties` version)
- Fabric API (`0.116.18+1.21.1`)
- Java `21`

## Setup
```bash
git clone <this-repo-url>
cd cennetmod
./gradlew build          # jar ends up in build/libs/
./gradlew runClient      # launch a dev client
```
To play: drop the built .jar and Fabric API into your mods/ folder.

## v1.1 Features
Heaven Dimension: Floating islands under a custom gradient sky (blue to pastel pink by altitude, sun, rainbow), reached through a light-stone frame portal lit with a water bucket. Includes the turquoise wood family, Cloud Bridge Orb, and native mobs (Cloud Sheep, Light Deer, Heaven Bird).

Celestite Ore & Gear: Celestite ore generates in the dimension; craft ingots, blocks, a full tool set (sword, pickaxe, axe, shovel, hoe), and armor.

Saturn Village: A ring-shaped village structure floating in the Heaven dimension.

4 Custom Villager Professions: Sky Blacksmith, Alchemist, Celestial Librarian, and Architect, each with custom trades and celestial villager support.

## Status
Minor architectural details, such as fence connections, are still being refined.

## License
See LICENSE.

## Türkçe Özet
HeavenDimension (Cennet Boyutu), Minecraft 1.21.1 için geliştirilmiş bir Fabric modudur. Yüzen adalardan oluşan Cennet boyutunu, Celestite madenini ve ekipmanlarını, Satürn köyünü ve 4 özel köylü mesleğini (Göksel Demirci, Simyacı, Göksel Kütüphaneci, Mimar) ekler. Derlemek için ./gradlew build yeterlidir; Fabric API ve Java 21 gereklidir. Çit bağlantıları gibi ufak mimari detaylar üzerinde iyileştirme çalışmaları sürmektedir.
