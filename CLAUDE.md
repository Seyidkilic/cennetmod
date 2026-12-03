# HeavenDimension (Cennet Boyutu)

## Surum
- **v1.0.0 cekirdek surumu tamamlandi ve oyun icinde dogrulandi.**

## Proje
- Minecraft 1.21.1, Fabric (Loom 1.15-SNAPSHOT, Fabric API 0.116.18+1.21.1), Java 21, Mojang mappings.
- Paket: `com.kyzanaa.heavendimensionon` (sonunda `on` var; mod id: `heavendimension`).
- Kaynak ayrimi: `src/main` (ortak/sunucu), `src/client` (yalnizca istemci: renderer, model, gokyuzu).
- Veri paketi yollari 1.21.1'de TEKIL: `loot_table`, `recipe`, `advancement`, `tags/block`, `tags/item`.

## Mimari kararlar
- **Turkuaz ahsap ailesi:** ozel `BlockSetType`/`WoodType` (`block/ModWoodTypes`), tabelalar, asili tabelalar, kapi/tuzak kapisi/plaka/dugme, kabuk soyma, yanicilik, ozel tekne ve sandikli tekne (`TurquoiseBoatEntity`, `TurquoiseBoatItem`, `client/render/TurquoiseBoatRenderer`). Cogu JSON/doku `tools/generate_wood_assets.py` ile vanilla mese dosyalarindan uretildi.
- **Bulut Kopru Kuresi:** parabolik ucus (`getDefaultGravity` 0.03, surtunme 0.99); atici ayaginin bir alt blogundan baslayip yay boyunca 3 genislikte bulut dosur. Asagi hiz yatay hizi gecince, bloga carpinca veya 45 tickte biter.
- **Gokyuzu:** `client/sky/*` ozel `DimensionSpecialEffects` + Fabric `SkyRenderer`. Oyuncu Y'sine gore mavi (Y<=90) -> pastel pembe (Y>=210) gradyan kubbe ve sis, tepede gunes (eklemeli karisim), ufukta yari saydam gokkusagi.
- **Adalar:** `noise_settings/heaven.json` final_density = max(ana ada, ara ada). Iki 2B gurultu (`island_shape`, `island_shape_small`), ikisi de ayni konik taban / duz ust formulu ve `island_height` gurultusunu kullanir. Ara adalarin kalinligi esikten itibaren surekli artar (sutun olusmasin diye).
- **Portal:** isiktasi cerceve, su kovasiyla ic taban/yan duvar/tavana sag tik ile yanar (`portal/HeavenPortalFrame`, `HeavenPortalHandler`). Cerceve tamam ama icinde baska blok varsa su dokulmez.
- Canlilar: Bulut Koyunu, Isik Geyiti, Cennet Kusu (ozel kubik modeller ve dokular, `tools/generate_*.py`). Loot tablolari `data/heavendimension/loot_table/entities/`.

## Calisma kurallari
- **Gradle build/run CALISTIRMA.** Derleme ve test kullanici tarafindan elle yapilir (`gradlew build`). Kod yazarken imzalari 1.21.1 jar'larina gore dogrula ve derlenmedigini acikca belirt.
- Gradle komutlari calistirilacaksa (kullanici istediginde) HER ZAMAN `--console=plain -q` parametreleriyle calistir: `./gradlew build --console=plain -q`.
- Degisiklikleri dogrudan proje dosyalarina yaz; kullaniciya elle adim biraklma.
- Yanit dili Turkce; sonunda degisen ve yeni dosyalari listele.
- Yeni esya/blok eklerken: `ModBlocks` -> `ModItems` -> `ModItemGroups`, model + blockstate + lang (en_us, tr_tr) + loot + tag birlikte guncellenir.
## Coding Discipline (Karpathy Principles)
- **Think Before Coding:** Do not silently assume requirements or hidden behaviors. If a target 1.21.1 class signature, JSON schema, or dimension mechanic is ambiguous, inspect only the specified file first.
- **Simplicity First:** Write the minimum code that solves the exact request. Do not add speculative abstractions, extra helper classes, unused configurability, or multi-step wrappers for single-use logic.
- **Surgical Changes:** Touch only the exact lines and files explicitly requested or directly required for the task. Never refactor, rename, or "clean up" unrelated methods, formatting, or comments in surrounding code.
- **Scope & Token Discipline:** Never scan the entire `src/` directory unless explicitly authorized. Read only the specific files named in the prompt.
- **Goal-Driven Execution:** Verify the change against the concrete outcome requested (valid 1.21.1 Mojang mappings, matching JSON/asset paths, clean `gradlew build` compatibility) without introducing side effects.