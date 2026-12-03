# HeavenDimension (Cennet Boyutu)

A Minecraft **1.21.1** Fabric mod that adds a floating-island **Heaven dimension** with its own ore, gear, structures and villagers.

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen) ![Fabric](https://img.shields.io/badge/Loader-Fabric-blue) ![Java 21](https://img.shields.io/badge/Java-21-orange)

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.20.1+
- Fabric API 0.116.18+1.21.1
- Java 21

## Setup

```bash
git clone <this-repo-url>
cd cennetmod
./gradlew build          # jar ends up in build/libs/
./gradlew runClient      # launch a dev client
```

To play: drop the built jar and Fabric API into your `mods/` folder.

## v1.1 Features

- **Heaven dimension** - floating islands under a custom gradient sky (blue to pastel pink by altitude, sun, rainbow), reached through a light-stone frame portal lit with a water bucket. Includes turquoise wood family, Cloud Bridge Orb, and native mobs (Cloud Sheep, Light Deer, Heaven Bird).
- **Celestite ore and gear** - Celestite ore generates in the dimension; craft ingots, blocks, a full tool set (sword, pickaxe, axe, shovel, hoe) and armor.
- **Saturn village** - a ring-shaped village structure floating in the Heaven dimension.
- **4 custom villager professions** - Sky Blacksmith, Alchemist, Celestial Librarian and Architect, with their own trades and a celestial villager type.

## Status

Minor architectural details, such as fence connections, are still being refined.

## License

See [LICENSE](LICENSE).

---

## Turkce Ozet

**HeavenDimension (Cennet Boyutu)**, Minecraft 1.21.1 icin bir Fabric modudur. Yuzen adalardan olusan Cennet boyutunu, Celestite madenini ve ekipmanlarini, Saturn koyunu ve 4 ozel koylu mesleğini (Gok Demircisi, Simyaci, Goksel Kutuphaneci, Mimar) ekler. Derlemek icin `./gradlew build` yeterlidir; Fabric API ve Java 21 gereklidir. Cit baglantilari gibi kucuk mimari detaylar uzerinde calisma suruyor.
