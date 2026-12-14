# AllOrder 📚

**AllOrder** is an Android app that shows the correct viewing/reading order
for movies, books, comics, animations and cartoons across different franchises.

## Franchises (v0.7 — 50 franchises / 906 titles)

Every franchise now lists its **full media catalog**: films, TV series, animated shows, books, comics, video games, TV specials and shorts.

- **Superheroes:** Marvel (140 — 1939–2026 master catalogue: comics, MCU, classic & Sony/Fox films, Marvel TV, animation, novels, manga, audio dramas & games), DC Universe, Marvel Animated Universe, X-Men, Batman (Live-Action), Spider-Man (All Eras), The Boys, Invincible
- **Sci-Fi & Fantasy:** Star Wars (33), Jurassic Park / World, Transformers, The Matrix, Godzilla & King Kong (Monsterverse), Planet of the Apes, Back to the Future, Pirates of the Caribbean, Mad Max
- **Anime & Animation:** Avatar & Korra, Pokémon, Naruto → Boruto, One Piece, Dragon Ball, Studio Ghibli, Attack on Titan, Toy Story, Shrek & Puss in Boots, How to Train Your Dragon, Demon Slayer, Jujutsu Kaisen, Bleach
- **Books & Sagas:** Harry Potter & Wizarding World, The Lord of the Rings / The Hobbit, Chronicles of Narnia, Dune, The Hunger Games, The Witcher, Percy Jackson, Game of Thrones / Westeros, The Dark Tower, Brandon Sanderson's Cosmere
- **Action & Crime:** James Bond (all 25), Fast & Furious, John Wick, Mission: Impossible (all 8), Indiana Jones (all 5), Breaking Bad Universe
- **Horror & Thriller:** Alien & Predator, The Conjuring Universe, The Terminator, The Walking Dead Universe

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
- **v0.7** — Renamed MCU to **Marvel** and expanded it to a 140-title master catalogue (1939–2026) spanning Timely/Atlas/Marvel Age/Bronze Age/modern comics, classic and Fox/Sony films, MCU Phases 1–6, Marvel TV & Netflix Defenders, animated series, anime, manga, prose novels, audio dramas, web series, documentaries, and video games (906 total titles across 50 franchises)
- **v0.6** — Every franchise expanded to its full media catalog: 821 titles across 50 franchises (added video games as a media type, plus comics, TV specials, shorts, novels, animated series and previously missing films/shows for all franchises)
- **v0.5** — Expanded to 50 franchises / 495 titles (added Breaking Bad Universe, The Conjuring Universe, Pirates of the Caribbean, Planet of the Apes, Back to the Future, The Terminator, Mad Max, Toy Story, Shrek & Puss in Boots, How to Train Your Dragon, Demon Slayer, Jujutsu Kaisen, Bleach, The Walking Dead Universe, The Dark Tower, and Brandon Sanderson's Cosmere) + new Horror & Thriller category
- **v0.4** — Editorial, human-crafted UI redesign: neutral obsidian & warm cinema amber palette (replacing the purple theme), unobstructed poster-first cards, clean typography without emoji clutter, hairline list rows, circular check toggles, and matching dark app icon
- **v0.3** — Fixed real poster loading (Wikipedia `pilicense=any` + Wikimedia `User-Agent`), redesigned UI (poster-backed franchise cards, category filters, hero headers, in-franchise media filters, entry detail bottom sheet, scrollable search chips), and added 11 new franchises (34 total / 391 titles)
