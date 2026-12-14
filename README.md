# AllOrder 📚

**AllOrder** is an Android app that shows the correct viewing/reading order
for movies, books, comics, animations and cartoons across different franchises.

## Franchises (v0.3 — 34 franchises / 391 titles)

- **Superheroes:** Marvel Cinematic Universe (36), DC Universe, Marvel Animated Universe, X-Men, Batman (Live-Action), Spider-Man (All Eras), The Boys, Invincible
- **Sci-Fi & Fantasy:** Star Wars, Jurassic Park / World, Transformers, The Matrix, Alien & Predator, Godzilla & King Kong (Monsterverse)
- **Anime & Cartoons:** Avatar & Korra, Pokémon, Naruto → Boruto, One Piece, Dragon Ball, Studio Ghibli, Attack on Titan
- **Books & Sagas:** Harry Potter & Wizarding World, The Lord of the Rings / The Hobbit, Chronicles of Narnia, Dune, The Hunger Games, The Witcher, Percy Jackson, Game of Thrones / Westeros
- **Action:** James Bond (all 25), Fast & Furious, John Wick, Mission: Impossible (all 8), Indiana Jones (all 5)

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
- **v0.4** — Editorial, human-crafted UI redesign: neutral obsidian & warm cinema amber palette (replacing the purple theme), unobstructed poster-first cards, clean typography without emoji clutter, hairline list rows, circular check toggles, and matching dark app icon
- **v0.3** — Fixed real poster loading (Wikipedia `pilicense=any` + Wikimedia `User-Agent`), redesigned UI (poster-backed franchise cards, category filters, hero headers, in-franchise media filters, entry detail bottom sheet, scrollable search chips), and added 11 new franchises (34 total / 391 titles)
