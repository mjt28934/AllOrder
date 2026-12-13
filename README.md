# AllOrder 📚

**AllOrder** is an Android app that shows the correct viewing/reading order
for movies, books, comics, animations and cartoons across different franchises.

## Franchises (v0.2 — 21 franchises / 300+ titles)

- Marvel Cinematic Universe (36 films)
- Star Wars (films, series & cartoons)
- Harry Potter & Wizarding World (books + films + Fantastic Beasts)
- The Lord of the Rings / The Hobbit (books + films)
- DC Universe (films + animated series)
- Avatar: The Last Airbender + The Legend of Korra
- Jurassic Park / Jurassic World
- Marvel Animated Universe (X-Men TAS, Spider-Verse…)
- Transformers (films, 1986 movie, G1, Prime)
- Pokémon (anime arcs + movies)
- X-Men (films + animated series)
- The Chronicles of Narnia (books)
- Dune (books + films)
- James Bond — all 25 films
- Fast & Furious (incl. Hobbs & Shaw)
- John Wick (films + The Continental + Ballerina)
- The Hunger Games (books + films + prequels)
- Naruto → Shippuden → Boruto (+ movies)
- One Piece (anime sagas + films)
- Batman live-action eras (1966 → The Batman)
- Spider-Man — all eras (Raimi, Webb, MCU, Spider-Verse)
- The Witcher (books, Netflix series, games)
- Godzilla & King Kong (MonsterVerse + classics)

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
- **v0.2** — 21 franchises, 300+ titles (added Dune, Bond, Fast & Furious,
  John Wick, Hunger Games, Naruto, One Piece, Batman eras, Spider-Man eras,
  Witcher, Godzilla/Kong)
