# AllOrder 📚

**AllOrder** is an Android app that shows the correct viewing/reading order
for movies, books, comics, animations and cartoons across different franchises.

## Franchises (v0.10 - 50 franchises / 2257 titles)

Every franchise now lists its **full media catalog**: films, TV series, animated shows, books, comics, video games, TV specials and shorts.

- **Superheroes:** Marvel (140 — 1939–2026 master catalogue: comics, MCU, classic & Sony/Fox films, Marvel TV, animation, novels, manga, audio dramas & games), DC (250 — 1935–2026 master catalogue: Golden/Silver/Bronze Age comics, every film era, Arrowverse, animated universes, the new DCU, games, novels, radio & podcasts), Marvel Animated Universe, X-Men (21), Batman (Live-Action), Spider-Man (All Eras), The Boys (21 — comics incl. the Butcher and Highland Laddie minis, five seasons, Gen V, Diabolical, Seven on 7, game crossovers), Invincible (18 — 144 issues plus Guarding the Globe, Tech Jacket, Brit and Wolf-Man, four seasons, both games)
- **Sci-Fi & Fantasy:** Star Wars (83 — films, live-action & animated series, comics, Legends and canon novels, games, radio dramas, documentaries), Jurassic Park / World (55 — both Crichton novels, all seven films, LEGO and Camp Cretaceous animation, Topps comics, every major game), Transformers (68 — G1 through Beast era, live-action films, Marvel/Dreamwave/IDW/Skybound comics, games, novelisations, web series), The Matrix (25 — four films, all nine Animatrix shorts, both comic collections, Enter the Matrix, Path of Neo, The Matrix Online, docs), Godzilla & King Kong (122 — every Toho era, all Kong films, the MonsterVerse, Gamera, Ultraman and Pacific Rim, 20+ comic runs, a dozen games), Planet of the Apes (32 — Boulle's novel, all nine films, both TV series and their TV movies, Marvel/BOOM!/Dark Horse comics, games), Back to the Future, Pirates of the Caribbean (28 — five films, the Disneyland and Shanghai rides, the Jack Sparrow novels, every game), Mad Max
- **Anime & Animation:** Avatar & Korra (71 — both animated sagas, every Dark Horse comic arc, Kyoshi/Yangchen/Roku novels, art books, games, live-action series, 2026 films), Pokémon (125 — all nine game generations, spin-offs, 27 anime series, 23 films, specials, manga, TCG, mobile), Naruto → Boruto (61 — manga, all eleven films, 13 OVAs, the Shinden novels, every game family, stage and kabuki), One Piece (68 — manga, all fifteen films, OVAs and TV specials, Netflix live action, every game family, TCG, stage), Dragon Ball (67 — manga and all 21 films, both Z TV specials, the OVAs, Heroes, GT, live-action curiosities, games, card games), Studio Ghibli (54 — every feature plus the pre-Ghibli works, the museum shorts, documentaries, Nausicaä manga, Ni no Kuni), Attack on Titan (39 — manga volumes and spin-offs, every season, all OVAs, compilation and live-action films, novels, games, the musical), Toy Story, Shrek & Puss in Boots, How to Train Your Dragon, Demon Slayer, Jujutsu Kaisen, Bleach
- **Books & Sagas:** Harry Potter & Wizarding World (67 — novels, all 8 films, Fantastic Beasts, Cursed Child, every game, audiobooks, companion books, documentaries), The Lord of the Rings / The Hobbit (74 — Tolkien's books incl. History of Middle-earth, animated films, Jackson trilogies, games, radio dramas), Chronicles of Narnia (34), Dune (63), The Hunger Games (26 — five novels, both prequel films, the graphic novel, three games, exhibition and stage show, ten soundtrack albums), The Witcher (43 — every novel and comic run, the Polish Hexer film and series, five Netflix seasons, all games incl. Gwent, the announced Witcher IV), Percy Jackson (45 — 20+ novels across Greek, Roman, Egyptian and Norse myth, graphic novels, both films, the Disney+ series, the musical), Game of Thrones / Westeros (46 — five main novels, the Dunk and Egg novellas, Fire & Blood and the histories, four series plus announced spin-offs, the card and board games), The Dark Tower, Brandon Sanderson's Cosmere
- **Action & Crime:** James Bond (116 — all 25 EON films plus the 1954 TV episode, 1967 spoof and Never Say Never Again, every Fleming/Gardner/Benson/Horowitz novel, Dynamite comics, 20 games), Fast & Furious (37), John Wick (23), Mission: Impossible (21 — all eight films, both TV series, the N64 and PS2 games, the VR missions, Schifrin's scores), Indiana Jones (31 — five films, the Young Indy series and TV films, the Bantam novels, Marvel and Dark Horse comics, every game), Breaking Bad Universe (26 — both series in full, El Camino, the minisodes and training shorts, both aftershows, books, games, the Colombian remake)
- **Horror & Thriller:** Alien & Predator (46 — every Alien and Predator film incl. Prey, Killer of Killers and Badlands, the Earth Hive novels, Dark Horse and Marvel comics, a dozen games, the Free League RPG), The Conjuring Universe (20 — all nine films, the Warrens' source books, the Occult Museum, the scores), The Terminator, The Walking Dead Universe

## Features

- **Release ⇄ Chronological order** toggle per franchise, with timeline tips
- **Real poster/cover art** per title, loaded live and cached on-device
- **Progress tracking** — tick off watched/read titles (saved locally)
- **Search** across all titles with media-type filters
- Dark Material 3 UI built with Jetpack Compose

## Build

Requires JDK 17+ and the Android SDK (compileSdk 35).

```bash
./gradlew :app:assembleDebug     # debug APK
./gradlew :app:assembleRelease   # signed release APK (needs release-key.jks)
adb install app/build/outputs/apk/debug/app-debug.apk
```

Release builds are signed with `release-key.jks` (kept out of git — back it up
privately; future updates must use the same key).

## Versions

- **v0.1** — initial release: 12 franchises, 165 titles, live covers
- **v0.10** — Twenty-five franchises expanded to their full master catalogues (2257 titles across 50 franchises): John Wick 23, Narnia 34, James Bond 116, Fast & Furious 37, Dune 63, The Hunger Games 26, Naruto 61, One Piece 68, The Witcher 43, Godzilla/King Kong 122, Dragon Ball 67, Studio Ghibli 54, Percy Jackson 45, The Matrix 25, Alien & Predator 46, Mission: Impossible 21, Indiana Jones 31, Attack on Titan 39, The Boys 21, Game of Thrones 46, Invincible 18, Breaking Bad 26, The Conjuring 20, Pirates of the Caribbean 28 and Planet of the Apes 32
- **v0.9** — Avatar & Korra, Jurassic Park / World, Transformers and Pokémon expanded to their full catalogues (1526 titles across 50 franchises): all comic arcs and novels for Avatar, Crichton novelisations and every Jurassic game, G1-through-Skybound Transformers, and all nine Pokémon game generations plus 23 films, manga and TCG eras. Franchise table split into five section functions to stay under the JVM method-size limit.
- **v0.8** — DC, Star Wars, Lord of the Rings and Harry Potter expanded to their full master catalogues (1276 titles across 50 franchises): DC now 250 titles (Golden Age to the new DCU, Arrowverse, animated universes, games, radio & podcasts), Star Wars 83, Tolkien 74, Wizarding World 67
- **v0.7** — Renamed MCU to **Marvel** and expanded it to a 140-title master catalogue (1939–2026) spanning Timely/Atlas/Marvel Age/Bronze Age/modern comics, classic and Fox/Sony films, MCU Phases 1–6, Marvel TV & Netflix Defenders, animated series, anime, manga, prose novels, audio dramas, web series, documentaries, and video games (906 total titles across 50 franchises)
- **v0.6** — Every franchise expanded to its full media catalog: 821 titles across 50 franchises (added video games as a media type, plus comics, TV specials, shorts, novels, animated series and previously missing films/shows for all franchises)
- **v0.5** — Expanded to 50 franchises / 495 titles (added Breaking Bad Universe, The Conjuring Universe, Pirates of the Caribbean, Planet of the Apes, Back to the Future, The Terminator, Mad Max, Toy Story, Shrek & Puss in Boots, How to Train Your Dragon, Demon Slayer, Jujutsu Kaisen, Bleach, The Walking Dead Universe, The Dark Tower, and Brandon Sanderson's Cosmere) + new Horror & Thriller category
- **v0.4** — Editorial, human-crafted UI redesign: neutral obsidian & warm cinema amber palette (replacing the purple theme), unobstructed poster-first cards, clean typography without emoji clutter, hairline list rows, circular check toggles, and matching dark app icon
- **v0.3** — Fixed real poster loading (Wikipedia `pilicense=any` + Wikimedia `User-Agent`), redesigned UI (poster-backed franchise cards, category filters, hero headers, in-franchise media filters, entry detail bottom sheet, scrollable search chips), and added 11 new franchises (34 total / 391 titles)
