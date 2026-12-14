package com.allorder.app

enum class MediaType(val label: String, val emoji: String) {
    MOVIE("Movie", "🎬"),
    BOOK("Book", "📚"),
    COMIC("Comic", "🦸"),
    ANIMATION("Animation", "🎨"),
    CARTOON("Cartoon", "📺"),
    SERIES("Series", "🍿"),
    GAME("Game", "🎮")
}

enum class OrderMode(val label: String) {
    RELEASE("Release Order"),
    CHRONOLOGICAL("Chronological")
}

enum class FranchiseCategory(val label: String, val emoji: String) {
    SUPERHERO("Superheroes", "🦸"),
    SCIFI_FANTASY("Sci-Fi & Fantasy", "🌌"),
    ANIME_CARTOON("Anime & Animation", "🎌"),
    BOOKS("Books & Sagas", "📚"),
    ACTION("Action & Crime", "💥"),
    HORROR("Horror & Thriller", "🕯️")
}

data class Entry(
    val id: String,
    val title: String,
    val type: MediaType,
    val year: Int,               // release year
    val chronologicalSort: Double, // story timeline position (lower = earlier in story)
    val runtimeNote: String = "",
    val synopsis: String = "",
    val phase: String = "",
    val coverUrl: String = ""    // real poster/cover image URL (loaded live)
)

data class Franchise(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    val colorHex: Long,
    val emoji: String,
    val entries: List<Entry>,
    val tip: String = ""
) {
    val category: FranchiseCategory
        get() = when (id) {
            "marvel", "dc", "animated_mcu", "xmen", "batman_live", "spiderman_all", "theboys", "invincible" ->
                FranchiseCategory.SUPERHERO
            "avatar", "pokemon", "naruto", "onepiece", "dragonball", "ghibli", "aot",
            "toystory", "shrek", "httyd", "demonslayer", "jjk", "bleach" ->
                FranchiseCategory.ANIME_CARTOON
            "bond", "fastfurious", "johnwick", "missionimpossible", "indianajones", "breakingbad" ->
                FranchiseCategory.ACTION
            "harrypotter", "lotr", "narnia", "dune", "hungergames", "witcher", "percyjackson", "got",
            "darktower", "cosmere" ->
                FranchiseCategory.BOOKS
            "alien", "conjuring", "terminator", "twd" ->
                FranchiseCategory.HORROR
            else -> FranchiseCategory.SCIFI_FANTASY
        }

    val heroEntry: Entry?
        get() = when (id) {
            "marvel" -> entries.firstOrNull { it.id == "mcu_im1" }
            else -> null
        } ?: entries.firstOrNull { it.type == MediaType.MOVIE } ?: entries.firstOrNull()
}

object FranchiseData {

    private fun e(id: String, t: String, type: MediaType, y: Int, chrono: Number, note: String = "", syn: String = "", phase: String = "", cover: String = "") =
        Entry(id, t, type, y, chrono.toDouble(), note, syn, phase, cover)

    // TMDB poster URL helper: tm("78lPtwv72eTNqFW9COBYI0dWDJa.jpg")
    private fun tm(path: String) = "https://image.tmdb.org/t/p/w342/$path"
    // TVMaze poster URL helper: tv("https://static.tvmaze.com/uploads/images/medium_portrait/...")
    private fun tv(url: String) = url

    val franchises: List<Franchise> = listOf(

        // ---------------- MARVEL ----------------
        Franchise(
            id = "marvel",
            name = "Marvel",
            tagline = "1939–2026 — comics, MCU, films, TV, animation & games",
            description = "The complete Marvel master catalogue from Timely Comics (1939) and the Marvel Age through classic films, animated universes, the MCU, novels, manga, audio dramas and video games.",
            colorHex = 0xFFED1D24,
            emoji = "🦸",
            tip = "Order tip: Switch to Release Order to explore Marvel from 1939 to 2026, or Chronological Order to follow eras and the MCU timeline (Captain America: The First Avenger in the 1940s, Captain Marvel in 1995, then the Infinity & Multiverse Sagas).",
            entries = listOf(
                // Timely & Atlas Eras (1939-1959)
                e("marvel_timely_comics","Timely Comics Era (1939–1949)",MediaType.COMIC,1939,0.01,"1939–1949","Marvel Comics #1 (Human Torch, Namor), Captain America Comics #1 (1941), All-Winners Squad.","Timely Era"),
                e("marvel_cap44","Captain America (1944 Serial)",MediaType.SERIES,1944,0.02,"15 chapters","Republic Pictures theatrical serial — first live-action Marvel screen adaptation.","Timely Era"),
                e("marvel_atlas_comics","Atlas Comics Era (1950–1959)",MediaType.COMIC,1950,0.03,"1950–1959","Monster, sci-fi, horror, war & romance anthologies: Journey into Mystery, Strange Tales, Tales to Astonish, Tales of Suspense.","Atlas Era"),

                // 1960s: The Marvel Age
                e("marvel_60s_comics","The Marvel Age of Comics (1961–1969)",MediaType.COMIC,1961,0.04,"1961–1969","Fantastic Four #1, Amazing Fantasy #15 (Spider-Man), Hulk, Thor, Iron Man, Avengers, X-Men, Daredevil, Doctor Strange, Black Panther.","1960s"),
                e("marvel_superheroes66","The Marvel Super Heroes (1966)",MediaType.CARTOON,1966,0.05,"65 episodes","Limited-animation anthology starring Captain America, Hulk, Iron Man, Thor and Namor.","1960s"),
                e("marvel_ff67","Fantastic Four (1967 Series)",MediaType.CARTOON,1967,0.06,"20 episodes","Hanna-Barbera animated adaptation of the Lee & Kirby run.","1960s"),
                e("marvel_spidey67","Spider-Man (1967 Series)",MediaType.CARTOON,1967,0.07,"52 episodes","Classic Grantray-Lawrence / Bakshi animated series with the iconic theme song.","1960s"),

                // 1970s: The Bronze Age
                e("marvel_70s_comics","Bronze Age Comics (1970–1979)",MediaType.COMIC,1970,0.08,"1970–1979","Conan, Tomb of Dracula, Ghost Rider, Luke Cage, Iron Fist, Punisher, Giant-Size X-Men #1, Ms. Marvel, Moon Knight, Spider-Woman.","1970s"),
                e("marvel_manga","Marvel Manga (1970–2020s)",MediaType.COMIC,1970,0.09,"Manga runs","Spider-Man: The Manga (Ikegami), Mangaverse, Spider-Man: Fake Red, Deadpool: Samurai, Secret Reverse.","Manga"),
                e("marvel_spidey77","The Amazing Spider-Man (1977 TV Series)",MediaType.SERIES,1977,0.10,"13 episodes","Nicholas Hammond as Peter Parker in CBS's live-action series.","1970s"),
                e("marvel_hulk77","The Incredible Hulk (1977–1982 TV Series)",MediaType.SERIES,1977,0.11,"5 seasons + TV films","Bill Bixby and Lou Ferrigno — iconic live-action drama and reunion TV movies.","1970s"),
                e("marvel_drstrange78","Dr. Strange (1978 TV Film)",MediaType.MOVIE,1978,0.12,"93 min","Peter Hooten as Stephen Strange in CBS's live-action pilot film.","1970s"),
                e("marvel_supaidaman","Supaidāman / Japanese Spider-Man (1978)",MediaType.SERIES,1978,0.13,"41 episodes","Toei tokusatsu series featuring giant mech Leopardon.","1970s"),
                e("marvel_ff78","The New Fantastic Four (1978)",MediaType.CARTOON,1978,0.14,"13 episodes","DePatie-Freleng animated series introducing H.E.R.B.I.E.","1970s"),
                e("marvel_novels","Marvel Prose Novels & Tie-In Books",MediaType.BOOK,1978,0.15,"1978–present","Pocket Books, Byron Preiss, Titan, Aconyte and MCU tie-in novels across Spider-Man, X-Men and Avengers.","Novels"),
                e("marvel_cap79","Captain America & Death Too Soon (1979)",MediaType.MOVIE,1979,0.16,"2 TV films","Reb Brown stars as Steve Rogers in two 1979 CBS television films.","1970s"),
                e("marvel_spiderwoman79","Spider-Woman (1979 Series)",MediaType.CARTOON,1979,0.17,"16 episodes","Jessica Drew's solo animated series.","1970s"),

                // 1980s
                e("marvel_80s_comics","1980s Comics & Events (1980–1989)",MediaType.COMIC,1980,0.18,"1980–1989","Dark Phoenix Saga, Days of Future Past, Miller's Daredevil, Secret Wars (1984), Kraven's Last Hunt, Simonson's Thor, Venom's debut.","1980s"),
                e("marvel_dracula80","Dracula: Sovereign of the Damned & Frankenstein",MediaType.ANIMATION,1980,0.19,"2 anime specials","Toei anime TV specials adapting Marvel's 1970s horror comics.","1980s"),
                e("marvel_spidey81","Spider-Man (1981) & Amazing Friends",MediaType.CARTOON,1981,0.20,"50 episodes total","Solo Spider-Man series and team-up with Iceman and Firestar.","1980s"),
                e("marvel_hulk82","The Incredible Hulk (1982 Series)",MediaType.CARTOON,1982,0.21,"13 episodes","Faithful comic-style animated series narrated by Stan Lee.","1980s"),
                e("marvel_games_retro","Classic & 1990s Marvel Games (1982–1999)",MediaType.GAME,1982,0.22,"Arcade & console","Spider-Man (Atari 2600), X-Men Arcade (1992), Maximum Carnage, X-Men: Children of the Atom, Marvel vs. Capcom (1998).","Games"),
                e("marvel_howard86","Howard the Duck (1986)",MediaType.MOVIE,1986,0.23,"110 min","First major theatrical Marvel feature film, produced by Lucasfilm.","1980s"),
                e("marvel_pryde89","X-Men: Pryde of the X-Men (1989)",MediaType.ANIMATION,1989,0.24,"23 min pilot","Animated pilot that inspired the classic 1992 Konami arcade beat-'em-up.","1980s"),
                e("marvel_punisher89","The Punisher (1989)",MediaType.MOVIE,1989,0.25,"89 min","Dolph Lundgren as Frank Castle.","1980s"),

                // 1990s
                e("marvel_90s_comics","1990s Comics & Events (1990–1999)",MediaType.COMIC,1990,0.26,"1990–1999","Infinity Gauntlet, X-Men #1 (1991), Age of Apocalypse, Clone Saga, Marvel 2099, Deadpool, Thunderbolts, Marvels, Marvel Knights.","1990s"),
                e("marvel_cap90","Captain America (1990)",MediaType.MOVIE,1990,0.27,"97 min","Matt Salinger as Steve Rogers vs. Red Skull.","1990s"),
                e("marvel_xmen92","X-Men: The Animated Series (1992–1997)",MediaType.CARTOON,1992,0.28,"76 episodes","Cornerstone of the 1990s Marvel Animated Universe.","1990s"),
                e("marvel_ff94_unreleased","The Fantastic Four (1994 Roger Corman)",MediaType.MOVIE,1994,0.29,"90 min","Famously unreleased low-budget cult adaptation.","1990s"),
                e("marvel_spidey94","Spider-Man: The Animated Series (1994–1998)",MediaType.CARTOON,1994,0.30,"65 episodes","Fox Kids classic with Secret Wars and X-Men crossovers.","1990s"),
                e("marvel_actionhour94","The Marvel Action Hour: Iron Man & Fantastic Four",MediaType.CARTOON,1994,0.31,"2 seasons each","1990s animated block pairing Iron Man and Fantastic Four.","1990s"),
                e("marvel_hulk96","The Incredible Hulk (1996) & Silver Surfer (1998)",MediaType.CARTOON,1996,0.32,"34 episodes total","Late-1990s animated series for Hulk and Jack Kirby-styled Silver Surfer.","1990s"),
                e("marvel_genx96","Generation X (1996) & Nick Fury (1998)",MediaType.MOVIE,1996,0.33,"2 TV films","Fox mutant TV pilot and David Hasselhoff as Nick Fury.","1990s"),
                e("marvel_blade98","Blade Trilogy (1998–2004)",MediaType.MOVIE,1998,0.34,"3 films","Wesley Snipes as the Daywalker — launched the modern Marvel theatrical era.","1990s"),
                e("marvel_spideyunl99","Spider-Man Unlimited & Avengers: United They Stand",MediaType.CARTOON,1999,0.35,"26 episodes total","1999 Fox Kids animated series set on Counter-Earth and with West Coast Avengers.","1990s"),

                // 2000s: Pre-MCU Films, Ultimate Comics & Animation
                e("marvel_2000s_comics","2000s Comics & Ultimate Universe (2000–2009)",MediaType.COMIC,2000,0.36,"2000–2009","Ultimate Spider-Man, The Ultimates, New X-Men, Civil War, House of M, Planet Hulk, Annihilation, Secret Invasion, Dark Reign.","2000s"),
                e("marvel_xmen_fox","X-Men Film Series (Fox, 2000–2020)",MediaType.MOVIE,2000,0.37,"13 films","X-Men (2000) through Days of Future Past, Logan, Deadpool 1–2, Dark Phoenix and The New Mutants.","2000s"),
                e("marvel_xmen_evo","X-Men: Evolution (2000–2003)",MediaType.CARTOON,2000,0.38,"52 episodes","Teen high-school reimagining of the X-Men.","2000s"),
                e("marvel_games_2000s","2000s Marvel Games (2000–2009)",MediaType.GAME,2000,0.39,"Console classics","Marvel vs. Capcom 2, Spider-Man 2 (2004), Ultimate Spider-Man, Hulk: Ultimate Destruction, X-Men Legends 1–2, Ultimate Alliance 1–2.","Games"),
                e("marvel_raimi_sm","Spider-Man Trilogy (Sam Raimi, 2002–2007)",MediaType.MOVIE,2002,0.40,"3 films","Tobey Maguire as Peter Parker — Spider-Man 1, 2 and 3.","2000s"),
                e("marvel_dd_elektra","Daredevil (2003) & Elektra (2005)",MediaType.MOVIE,2003,0.41,"2 films","Ben Affleck as Matt Murdock and Jennifer Garner as Elektra.","2000s"),
                e("marvel_hulk03","Hulk (2003)",MediaType.MOVIE,2003,0.42,"138 min","Ang Lee's comic-panel take starring Eric Bana.","2000s"),
                e("marvel_spidey_mtv","Spider-Man: The New Animated Series (2003)",MediaType.CARTOON,2003,0.43,"13 episodes","Cel-shaded MTV CGI series.","2000s"),
                e("marvel_punisher04","The Punisher (2004) & Punisher: War Zone (2008)",MediaType.MOVIE,2004,0.44,"2 films","Thomas Jane and Ray Stevenson portray Frank Castle.","2000s"),
                e("marvel_ff05","Fantastic Four (2005) & Rise of the Silver Surfer",MediaType.MOVIE,2005,0.45,"2 films","Tim Story's Fox films starring Ioan Gruffudd, Jessica Alba, Chris Evans and Michael Chiklis.","2000s"),
                e("marvel_blade_tv","Blade: The Series (2006)",MediaType.SERIES,2006,0.46,"12 episodes","Sticky Fingaz continues the Blade film continuity on Spike TV.","2000s"),
                e("marvel_anim_features","Marvel Animated Features (2006–2011)",MediaType.ANIMATION,2006,0.47,"8 DTV films","Ultimate Avengers 1–2, Invincible Iron Man, Doctor Strange, Next Avengers, Hulk Vs, Planet Hulk, Thor: Tales of Asgard.","2000s"),
                e("marvel_ff_wgh","Fantastic Four: World's Greatest Heroes (2006)",MediaType.CARTOON,2006,0.48,"26 episodes","Anime-influenced Fantastic Four animated series.","2000s"),
                e("marvel_ghostrider","Ghost Rider (2007) & Spirit of Vengeance (2011)",MediaType.MOVIE,2007,0.49,"2 films","Nicolas Cage as Johnny Blaze.","2000s"),
                e("marvel_spectacular_sm","The Spectacular Spider-Man (2008–2009)",MediaType.CARTOON,2008,0.50,"26 episodes","Widely acclaimed Greg Weisman animated Spider-Man series.","2000s"),
                e("marvel_wolv_xmen","Wolverine and the X-Men & Iron Man: Armored Adventures",MediaType.CARTOON,2009,0.51,"78 episodes total","2009 Nicktoons animated hits.","2000s"),
                e("marvel_shs","The Super Hero Squad Show (2009–2011)",MediaType.CARTOON,2009,0.52,"52 episodes","All-ages superhero comedy series.","2000s"),

                // 2010s Comics, Non-MCU Films, Marvel TV & Animation
                e("marvel_2010s_comics","2010s Comics & Events (2010–2019)",MediaType.COMIC,2010,0.53,"2010–2019","Miles Morales, Ms. Marvel, Jane Foster Thor, Hickman's Avengers & Secret Wars (2015), Immortal Hulk, House of X / Powers of X.","2010s"),
                e("marvel_emh","The Avengers: Earth's Mightiest Heroes (2010–2012)",MediaType.CARTOON,2010,0.54,"52 episodes","Fan-favorite classic Avengers animated series.","2010s"),
                e("marvel_anime_madhouse","Marvel Anime (Madhouse, 2010–2011) & Disk Wars",MediaType.ANIMATION,2010,0.55,"Anime series","Iron Man, Wolverine, X-Men and Blade anime series, plus Disk Wars: The Avengers and Future Avengers.","Anime"),
                e("marvel_games_2010s","2010s Marvel Games (2010–2019)",MediaType.GAME,2010,0.56,"Console & mobile","Spider-Man: Shattered Dimensions, Marvel vs. Capcom 3, LEGO Marvel Super Heroes 1–2, Contest of Champions, Future Fight, Ultimate Alliance 3.","Games"),
                e("marvel_tasm","The Amazing Spider-Man 1 & 2 (2012–2014)",MediaType.MOVIE,2012,0.57,"2 films","Andrew Garfield as Peter Parker.","2010s"),
                e("marvel_usm_aa","Ultimate Spider-Man, Avengers Assemble & Guardians",MediaType.CARTOON,2012,0.58,"Disney XD era","Shared 2012–2019 animated block including Hulk and the Agents of S.M.A.S.H.","2010s"),
                e("marvel_aos","Agents of S.H.I.E.L.D. (2013–2020)",MediaType.SERIES,2013,0.59,"7 seasons (136 eps)","Phil Coulson leads a S.H.I.E.L.D. team across Marvel Television.","Marvel TV"),
                e("marvel_bighero6","Big Hero 6 (2014) & Series",MediaType.ANIMATION,2014,0.60,"102 min + 3 seasons","Oscar-winning Disney animated adaptation of the Marvel team.","2010s"),
                e("marvel_agentcarter","Agent Carter (2015–2016)",MediaType.SERIES,2015,1.5,"2 seasons (18 eps)","Peggy Carter works for the SSR in postwar 1946–1947.","Marvel TV"),
                e("marvel_defenders_saga","The Defenders Saga (2015–2019)",MediaType.SERIES,2015,21.5,"6 series","Daredevil, Jessica Jones, Luke Cage, Iron Fist, The Defenders and The Punisher.","Marvel TV"),
                e("marvel_ff2015","Fantastic Four (2015)",MediaType.MOVIE,2015,0.61,"100 min","Josh Trank's darker Fox reboot.","2010s"),
                e("marvel_web_docs","Marvel Web Series & Documentaries",MediaType.SERIES,2015,0.62,"2015–present","WHIH Newsfront, TheDailyBugle.net, Marvel Studios: Assembled, Legends, Marvel's 616, Stan Lee (2023).","Docs & Web"),
                e("marvel_legion_gifted","Legion (2017–2019) & The Gifted (2017–2019)",MediaType.SERIES,2017,0.63,"5 seasons total","Surreal FX drama Legion and Fox mutant series The Gifted.","2010s"),
                e("marvel_inhumans_runaways","Inhumans, Runaways, Cloak & Dagger & Helstrom",MediaType.SERIES,2017,0.64,"4 series","Marvel Television ABC, Hulu and Freeform dramas (2017–2020).","Marvel TV"),
                e("marvel_sm_2017","Marvel's Spider-Man (2017) & Marvel Rising",MediaType.CARTOON,2017,0.65,"3 seasons + specials","Horizon High Peter Parker and Ms. Marvel / Squirrel Girl specials.","2010s"),
                e("marvel_ssu","Sony's Spider-Man Universe (2018–2024)",MediaType.MOVIE,2018,0.66,"6 films","Venom 1–3, Morbius, Madame Web and Kraven the Hunter.","Sony"),
                e("marvel_spiderverse","Spider-Man: Into & Across the Spider-Verse",MediaType.ANIMATION,2018,0.67,"2 films (+ Beyond)","Miles Morales's Oscar-winning animated multiverse saga.","Sony"),
                e("marvel_audio","Marvel Audio Dramas & Podcasts",MediaType.SERIES,2018,0.68,"Audio series","Wolverine: The Long Night & Lost Trail, Marvel's Wastelanders, Squirrel Girl: The Unbeatable Radio Show.","Audio"),
                e("marvel_games_insomniac","Marvel's Spider-Man Trilogy (Insomniac)",MediaType.GAME,2018,0.69,"3 games (2018–2023)","Marvel's Spider-Man, Miles Morales and Spider-Man 2 (Earth-1048).","Games"),

                // 2020s Comics, Animation & Modern Games
                e("marvel_2020s_comics","2020s Comics & New Ultimate Universe (2020–2026)",MediaType.COMIC,2020,0.70,"2020–2026","Krakoa Era, King in Black, A.X.E.: Judgment Day, Blood Hunt, One World Under Doom, new Ultimate Universe (Earth-6160).","2020s"),
                e("marvel_games_2020s","Modern Marvel Games (2020–2025)",MediaType.GAME,2020,0.71,"PC, console & mobile","Marvel's Avengers, Guardians of the Galaxy (2021), Midnight Suns, Marvel Snap, Marvel Rivals (2024), MvC Fighting Collection.","Games"),
                e("marvel_modok_hitmonkey","M.O.D.O.K. (2021) & Hit-Monkey (2021–2024)",MediaType.CARTOON,2021,0.72,"Hulu animation","Adult animated comedies starring M.O.D.O.K. and Hit-Monkey.","2020s"),
                e("marvel_spidey_friends","Spidey and His Amazing Friends & Moon Girl",MediaType.CARTOON,2021,0.73,"Disney animation","All-ages hits Spidey and His Amazing Friends and Moon Girl and Devil Dinosaur.","2020s"),
                e("marvel_xmen97","X-Men '97 (2024–2026)",MediaType.ANIMATION,2024,0.74,"2 seasons","Acclaimed revival of the 1992 series; Season 2 slated for 2026.","2020s"),

                // Marvel Cinematic Universe (MCU — Phases 1–6)
                e("mcu_im1","Iron Man",MediaType.MOVIE,2008,10,"126 min","Tony Stark builds the first Iron Man armour.","Phase One"),
                e("mcu_ih","The Incredible Hulk",MediaType.MOVIE,2008,13,"112 min","Bruce Banner is hunted while seeking a cure.","Phase One"),
                e("mcu_im2","Iron Man 2",MediaType.MOVIE,2010,14,"124 min","Tony fights Whiplash and rival Stark rivals.","Phase One"),
                e("mcu_thor","Thor",MediaType.MOVIE,2011,15,"115 min","Thor is banished to Earth and learns humility.","Phase One"),
                e("mcu_cafa","Captain America: The First Avenger",MediaType.MOVIE,2011,1,"124 min","Steve Rogers becomes Captain America in WWII.","Phase One"),
                e("mcu_aven","Marvel's The Avengers",MediaType.MOVIE,2012,16,"143 min","Earth's mightiest heroes assemble.","Phase One"),
                e("mcu_im3","Iron Man 3",MediaType.MOVIE,2013,17,"130 min","Tony faces the Mandarin after New York.","Phase Two"),
                e("mcu_thor2","Thor: The Dark World",MediaType.MOVIE,2013,18,"112 min","Thor and Loki face Malekith and the Aether.","Phase Two"),
                e("mcu_ws","Captain America: The Winter Soldier",MediaType.MOVIE,2014,19,"136 min","Steve uncovers HYDRA inside S.H.I.E.L.D.","Phase Two"),
                e("mcu_gotg","Guardians of the Galaxy",MediaType.MOVIE,2014,20,"121 min","A ragtag team protects the Power Stone.","Phase Two"),
                e("mcu_aou","Avengers: Age of Ultron",MediaType.MOVIE,2015,21,"141 min","The Avengers face Ultron.","Phase Two"),
                e("mcu_am","Ant-Man",MediaType.MOVIE,2015,22,"117 min","Scott Lang becomes Ant-Man.","Phase Two"),
                e("mcu_cw","Captain America: Civil War",MediaType.MOVIE,2016,23,"147 min","Avengers split over the Sokovia Accords.","Phase Three"),
                e("mcu_ds","Doctor Strange",MediaType.MOVIE,2016,24,"115 min","Stephen Strange learns the mystic arts.","Phase Three"),
                e("mcu_gotg2","Guardians of the Galaxy Vol. 2",MediaType.MOVIE,2017,25,"136 min","The Guardians meet Ego, Peter's father.","Phase Three"),
                e("mcu_smhome","Spider-Man: Homecoming",MediaType.MOVIE,2017,26,"133 min","Peter Parker balances school and Vulture.","Phase Three"),
                e("mcu_thorR","Thor: Ragnarok",MediaType.MOVIE,2017,27,"130 min","Thor faces Hela and Hulk on Sakaar.","Phase Three"),
                e("mcu_bp","Black Panther",MediaType.MOVIE,2018,28,"134 min","T'Challa returns to Wakanda as king.","Phase Three"),
                e("mcu_iw","Avengers: Infinity War",MediaType.MOVIE,2018,29,"149 min","Thanos collects the Infinity Stones.","Phase Three"),
                e("mcu_amw","Ant-Man and the Wasp",MediaType.MOVIE,2018,30,"118 min","Scott and Hope rescue Janet from the Quantum Realm.","Phase Three"),
                e("mcu_cm","Captain Marvel",MediaType.MOVIE,2019,5,"123 min","Carol Danvers in 1995. Sets up Avengers. Post-credit links to Endgame.","Phase Three"),
                e("mcu_eg","Avengers: Endgame",MediaType.MOVIE,2019,31,"181 min","The final battle against Thanos.","Phase Three"),
                e("mcu_ffh","Spider-Man: Far From Home",MediaType.MOVIE,2019,32,"129 min","Peter travels Europe after Endgame.","Phase Three"),
                e("mcu_bw","Black Widow",MediaType.MOVIE,2021,8,"134 min","Natasha's past — set before Infinity War, after Civil War.","Phase Four"),
                e("mcu_shang","Shang-Chi and the Legend of the Ten Rings",MediaType.MOVIE,2021,33,"132 min","Shang-Chi faces his father Wenwu.","Phase Four"),
                e("mcu_eternals","Eternals",MediaType.MOVIE,2021,34,"156 min","Immortal Eternals re-emerge.","Phase Four"),
                e("mcu_nwh","Spider-Man: No Way Home",MediaType.MOVIE,2021,35,"148 min","Multiverse breaks open.","Phase Four"),
                e("mcu_ds2","Doctor Strange in the Multiverse of Madness",MediaType.MOVIE,2022,36,"126 min","Strange traverses the multiverse.","Phase Four"),
                e("mcu_love","Thor: Love and Thunder",MediaType.MOVIE,2022,37,"119 min","Thor, Jane and Gorr the God Butcher.","Phase Four"),
                e("mcu_bp2","Black Panther: Wakanda Forever",MediaType.MOVIE,2022,38,"161 min","Wakanda mourns T'Challa.","Phase Four"),
                e("mcu_qm","Ant-Man and the Wasp: Quantumania",MediaType.MOVIE,2023,39,"125 min","Into the Quantum Realm vs Kang.","Phase Five"),
                e("mcu_gotg3","Guardians of the Galaxy Vol. 3",MediaType.MOVIE,2023,40,"150 min","Rocket's origin story.","Phase Five"),
                e("mcu_marvels","The Marvels",MediaType.MOVIE,2023,41,"105 min","Carol, Monica and Kamala swap places.","Phase Five"),
                e("mcu_deadpool","Deadpool & Wolverine",MediaType.MOVIE,2024,42,"128 min","Deadpool teams with Wolverine across the multiverse.","Phase Five"),
                e("mcu_brave","Captain America: Brave New World",MediaType.MOVIE,2025,43,"118 min","Sam Wilson as Captain America.","Phase Five"),
                e("mcu_thunder","Thunderbolts*",MediaType.MOVIE,2025,44,"127 min","A team of anti-heroes forced together.","Phase Five"),
                e("mcu_ff4","The Fantastic Four: First Steps",MediaType.MOVIE,2025,2.5,"115 min","1960s retro-futurist Earth-828 — Marvel's First Family.","Phase Six"),
                e("mcu_oneshots","Marvel One-Shots (Shorts)",MediaType.ANIMATION,2011,9.5,"5 shorts","Agent Carter, A Funny Thing Happened on the Way to Thor's Hammer, Item 47, All Hail the King."),
                e("mcu_groot","I Am Groot (Shorts)",MediaType.ANIMATION,2022,25.5,"2 seasons of shorts","Baby Groot animated micro-shorts."),
                e("mcu_wandavision","WandaVision",MediaType.SERIES,2021,32.5,"9 episodes","Wanda's sitcom reality; the Scarlet Witch is born.","Phase Four"),
                e("mcu_fatws","The Falcon and the Winter Soldier",MediaType.SERIES,2021,32.6,"6 episodes","Sam and Bucky vs. the Flag Smashers.","Phase Four"),
                e("mcu_loki","Loki",MediaType.SERIES,2021,32.7,"2 seasons","The TVA, variants, and He Who Remains.","Phase Four"),
                e("mcu_hawkeye","Hawkeye",MediaType.SERIES,2021,32.8,"6 episodes","Clint and Kate Bishop at Christmas; Kingpin returns.","Phase Four"),
                e("mcu_whatif_series","What If...?",MediaType.SERIES,2021,32.9,"3 seasons","Animated alternate-timeline anthology.","Phase Four"),
                e("mcu_moonknight","Moon Knight",MediaType.SERIES,2022,33.2,"6 episodes","Marc Spector, Steven Grant, and Khonshu.","Phase Four"),
                e("mcu_wbn","Werewolf by Night",MediaType.ANIMATION,2022,33.3,"53 min TV special","Black-and-white monster special.","Phase Four"),
                e("mcu_msmarvel","Ms. Marvel",MediaType.SERIES,2022,33.4,"6 episodes","Kamala Khan in Jersey City.","Phase Four"),
                e("mcu_shehulk","She-Hulk: Attorney at Law",MediaType.SERIES,2022,33.8,"9 episodes","Jennifer Walters, superhuman law.","Phase Four"),
                e("mcu_holiday","The Guardians of the Galaxy Holiday Special",MediaType.ANIMATION,2022,33.9,"44 min TV special","Mantis and Drax kidnap Kevin Bacon.","Phase Four"),
                e("mcu_secretinvasion","Secret Invasion",MediaType.SERIES,2023,35.5,"6 episodes","Skrull infiltration of Earth.","Phase Five"),
                e("mcu_echo","Echo",MediaType.SERIES,2024,35.6,"5 episodes","Maya Lopez returns to Oklahoma.","Phase Five"),
                e("mcu_agatha","Agatha All Along",MediaType.SERIES,2024,35.7,"9 episodes","Agatha's Witch's Road.","Phase Five"),
                e("mcu_daredevil","Daredevil: Born Again",MediaType.SERIES,2025,35.8,"18 episodes","Matt Murdock vs. Wilson Fisk in New York.","Phase Five"),
                e("marvel_friendly_sm","Your Friendly Neighborhood Spider-Man",MediaType.ANIMATION,2025,35.9,"Animated series","Alternate-timeline Peter Parker origin series.","2025"),
                e("marvel_eyes_wakanda","Eyes of Wakanda",MediaType.ANIMATION,2025,0.75,"4 episodes","Wakandan warriors recovering vibranium artifacts across history.","Phase Five"),
                e("marvel_ironheart","Ironheart",MediaType.SERIES,2025,38.5,"6 episodes","Riri Williams returns to Chicago after Wakanda Forever.","Phase Five"),
                e("marvel_zombies","Marvel Zombies",MediaType.ANIMATION,2025,32.95,"4 episodes","TV-MA animated horror spin-off from What If...?.","2025"),
                e("marvel_wonderman","Wonder Man",MediaType.SERIES,2026,44.2,"Upcoming / TBA","Simon Williams Hollywood satire (Marvel Spotlight).","Phase Six"),
                e("marvel_dd_s2","Daredevil: Born Again — Season 2",MediaType.SERIES,2026,44.3,"Upcoming","Matt Murdock continues his fight against Mayor Fisk.","Phase Six"),
                e("marvel_visionquest","VisionQuest",MediaType.SERIES,2026,44.4,"Upcoming / TBA","White Vision searches for his memory and humanity.","Phase Six"),
                e("marvel_sm_bnd","Spider-Man: Brand New Day",MediaType.MOVIE,2026,44.5,"Upcoming","Fourth MCU Spider-Man film.","Phase Six"),
                e("marvel_games_2026","Upcoming Marvel Games (2026+)",MediaType.GAME,2026,44.6,"Upcoming / TBA","Marvel's Wolverine (Insomniac), Marvel 1943: Rise of Hydra, Marvel's Blade, Iron Man (EA Motive).","Games"),
                e("mcu_doomsday","Avengers: Doomsday",MediaType.MOVIE,2026,45,"Upcoming","Robert Downey Jr. returns as Doctor Doom.","Phase Six"),
                e("mcu_secretwars","Avengers: Secret Wars",MediaType.MOVIE,2027,46,"Upcoming","The Multiverse Saga finale.","Phase Six")
            )
        ),

        // ---------------- STAR WARS ----------------
        Franchise(
            id = "starwars",
            name = "Star Wars",
            tagline = "Films, live-action series & animated shows",
            description = "From the High Republic to the sequel trilogy — films, live-action series and animated shows like The Clone Wars.",
            colorHex = 0xFFFFC907,
            emoji = "⭐",
            tip = "Chronological tip: Start with The Phantom Menace (32 BBY). Rogue One ends minutes before A New Hope. The Mandalorian sits between Return of the Jedi and The Force Awakens.",
            entries = listOf(
                e("sw_ep1","Episode I: The Phantom Menace",MediaType.MOVIE,1999,1,"136 min","Young Anakin, Qui-Gon and Obi-Wan. 32 BBY."),
                e("sw_ep2","Episode II: Attack of the Clones",MediaType.MOVIE,2002,2,"142 min","Anakin and Padmé, clones revealed. 22 BBY."),
                e("sw_cw_series","Star Wars: The Clone Wars (Series)",MediaType.SERIES,2008,3,"7 seasons","Animated series filling the Clone Wars gap."),
                e("sw_ep3","Episode III: Revenge of the Sith",MediaType.MOVIE,2005,4,"140 min","Anakin falls to the dark side. 19 BBY."),
                e("sw_badbatch","Star Wars: The Bad Batch",MediaType.SERIES,2021,5,"3 seasons","Clone Force 99 after Order 66."),
                e("sw_solo","Solo: A Star Wars Story",MediaType.MOVIE,2018,6,"135 min","Young Han Solo. ~13 BBY."),
                e("sw_kenobi","Obi-Wan Kenobi (Series)",MediaType.SERIES,2022,7,"6 episodes","Obi-Wan in hiding. 9 BBY."),
                e("sw_andor","Andor (Series)",MediaType.SERIES,2022,8,"2 seasons","Cassian Andor's path to rebellion. 5–0 BBY."),
                e("sw_rebels","Star Wars Rebels (Series)",MediaType.CARTOON,2014,9,"4 seasons","The Ghost crew, 5 BBY."),
                e("sw_rogue","Rogue One: A Star Wars Story",MediaType.MOVIE,2016,10,"133 min","Stealing the Death Star plans. Ends just before Episode IV."),
                e("sw_ep4","Episode IV: A New Hope",MediaType.MOVIE,1977,11,"121 min","Luke, Leia and the Death Star. 0 BBY."),
                e("sw_ep5","Episode V: The Empire Strikes Back",MediaType.MOVIE,1980,12,"124 min","Hoth, Dagobah and the revelation. 3 ABY."),
                e("sw_ep6","Episode VI: Return of the Jedi",MediaType.MOVIE,1983,13,"131 min","Endor and the fall of the Emperor. 4 ABY."),
                e("sw_mando","The Mandalorian (Series)",MediaType.SERIES,2019,14,"3 seasons","Mando and Grogu, ~9 ABY."),
                e("sw_boba","The Book of Boba Fett (Series)",MediaType.SERIES,2021,15,"7 episodes","Boba builds his empire on Tatooine."),
                e("sw_ahsoka","Ahsoka (Series)",MediaType.SERIES,2023,16,"1 season","Ahsoka hunts Thrawn's return."),
                e("sw_ep7","Episode VII: The Force Awakens",MediaType.MOVIE,2015,17,"138 min","Rey, Finn and a new Resistance. 34 ABY."),
                e("sw_ep8","Episode VIII: The Last Jedi",MediaType.MOVIE,2017,18,"152 min","Luke, Rey and Kylo Ren clash."),
                e("sw_ep9","Episode IX: The Rise of Skywalker",MediaType.MOVIE,2019,19,"141 min","The saga concludes. 35 ABY."),
                e("sw_cw_movie","Star Wars: The Clone Wars (Film)",MediaType.ANIMATION,2008,2.5,"98 min","Animated theatrical pilot for the series."),
                e("sw_tales_jedi","Star Wars: Tales of the Jedi",MediaType.ANIMATION,2022,2.6,"6 shorts","Ahsoka and Dooku anthology."),
                e("sw_tales_empire","Star Wars: Tales of the Empire",MediaType.ANIMATION,2024,4.5,"6 shorts","Morgan Elsbeth and Barriss Offee anthology."),
                e("sw_acolyte","The Acolyte",MediaType.SERIES,2024,0.5,"8 episodes","~100 BBY — the High Republic era on screen."),
                e("sw_holiday","The Star Wars Holiday Special",MediaType.ANIMATION,1978,12.5,"97 min","The infamous 1978 TV special. Curiosity only!"),
                e("sw_ewok1","Caravan of Courage: An Ewok Adventure",MediaType.MOVIE,1984,13.5,"96 min","1984 TV movie set on Endor."),
                e("sw_ewok2","Ewoks: The Battle for Endor",MediaType.MOVIE,1985,13.6,"94 min","Sequel TV movie."),
                e("sw_ewoks_series","Ewoks (Animated Series)",MediaType.CARTOON,1985,13.7,"2 seasons","1980s kids cartoon."),
                e("sw_droids","Star Wars: Droids",MediaType.CARTOON,1985,12.6,"13 episodes","R2-D2 and C-3PO's 1985 cartoon."),
                e("sw_resistance","Star Wars Resistance",MediaType.CARTOON,2018,16.5,"2 seasons","Kazuda Xiono spies on the First Order."),
                e("sw_visions","Star Wars: Visions",MediaType.ANIMATION,2021,14.5,"3 volumes","Anime anthology from global studios."),
                e("sw_youngjedi","Star Wars: Young Jedi Adventures",MediaType.CARTOON,2023,13.9,"2 seasons","Preschool series in the High Republic."),
                e("sw_skeleton","Star Wars: Skeleton Crew",MediaType.SERIES,2024,16.6,"8 episodes","Kids lost in the galaxy."),
                e("sw_mandogrogu","The Mandalorian & Grogu",MediaType.MOVIE,2026,16.8,"Upcoming","Feature film continuing The Mandalorian.")
            )
        ),

        // ---------------- HARRY POTTER ----------------
        Franchise(
            id = "harrypotter",
            name = "Harry Potter & Wizarding World",
            tagline = "Books, films, plays, games & Fantastic Beasts",
            description = "Read the novels or watch the films — and don't miss where Fantastic Beasts fits in the timeline.",
            colorHex = 0xFF740001,
            emoji = "⚡",
            tip = "Chronological tip: Fantastic Beasts (1926–1945) comes long before Harry starts school in 1991. Release and story order are almost identical for the main 8 films.",
            entries = listOf(
                e("hp_fb1","Fantastic Beasts and Where to Find Them",MediaType.MOVIE,2016,1,"133 min","Newt Scamander in 1926 New York."),
                e("hp_fb2","Fantastic Beasts: The Crimes of Grindelwald",MediaType.MOVIE,2018,2,"134 min","Grindelwald rises, 1927."),
                e("hp_fb3","Fantastic Beasts: The Secrets of Dumbledore",MediaType.MOVIE,2022,3,"142 min","Dumbledore vs Grindelwald, 1932."),
                e("hp_ps","Harry Potter and the Philosopher's Stone",MediaType.BOOK,1997,4,"309 pages / 152 min film","The book (1997) and film (2001) — start here. 1991."),
                e("hp_cs","Harry Potter and the Chamber of Secrets",MediaType.BOOK,1998,5,"251 pages / 161 min film","Second year at Hogwarts."),
                e("hp_poa","Harry Potter and the Prisoner of Azkaban",MediaType.BOOK,1999,6,"317 pages / 142 min film","Sirius Black and Dementors."),
                e("hp_gof","Harry Potter and the Goblet of Fire",MediaType.BOOK,2000,7,"636 pages / 157 min film","The Triwizard Tournament."),
                e("hp_ootp","Harry Potter and the Order of the Phoenix",MediaType.BOOK,2003,8,"766 pages / 138 min film","Umbridge, the prophecy, Dumbledore's Army."),
                e("hp_hbp","Harry Potter and the Half-Blood Prince",MediaType.BOOK,2005,9,"607 pages / 153 min film","Horcruxes and Snape."),
                e("hp_dh1","Harry Potter and the Deathly Hallows – Part 1",MediaType.BOOK,2007,10,"607 pages / 146 min film","The hunt for Horcruxes begins (book split)."),
                e("hp_dh2","Harry Potter and the Deathly Hallows – Part 2",MediaType.BOOK,2007,11,"607 pages / 130 min film","The Battle of Hogwarts."),
                e("hp_beedle","The Tales of Beedle the Bard",MediaType.BOOK,2008,11.5,"110 pages","Wizarding fairy tales — read inside Deathly Hallows."),
                e("hp_quidditch","Quidditch Through the Ages",MediaType.BOOK,2001,4.5,"128 pages","Hogwarts library companion book."),
                e("hp_fb_book","Fantastic Beasts and Where to Find Them (Book)",MediaType.BOOK,2001,1.5,"128 pages","Newt's in-universe textbook."),
                e("hp_cursed","Harry Potter and the Cursed Child (Play)",MediaType.BOOK,2016,12,"2-part play script","Nineteen years later — Albus and Scorpius."),
                e("hp_hogwarts_legacy","Hogwarts Legacy (Game)",MediaType.GAME,2023,3.5,"1800s open world","Set in the 1890s, centuries before Harry."),
                e("hp_lego","LEGO Harry Potter (Games)",MediaType.GAME,2010,9.5,"Years 1–7 collection","Playful retelling of all seven years."),
                e("hp_hogwarts_mystery","Harry Potter: Hogwarts Mystery (Game)",MediaType.GAME,2018,6.5,"Mobile RPG","Your own student years at Hogwarts."),
                e("hp_series","Harry Potter (HBO Series)",MediaType.SERIES,2027,4.6,"Upcoming","Seven-season remake of the books.")
            )
        ),

        // ---------------- LORD OF THE RINGS ----------------
        Franchise(
            id = "lotr",
            name = "The Lord of the Rings",
            tagline = "Books, films, series & games — Middle-earth in order",
            description = "Tolkien's legendarium in story order: Hobbit first, then the War of the Ring. Extended cuts recommended!",
            colorHex = 0xFF2E7D32,
            emoji = "💍",
            tip = "Chronological tip: The Hobbit films (2941) precede LOTR (3001–3021) by 60 years. Read The Hobbit book before The Fellowship.",
            entries = listOf(
                e("lotr_hobbit_book","The Hobbit (Book)",MediaType.BOOK,1937,1,"310 pages","Bilbo's unexpected journey, 2941 Third Age."),
                e("lotr_h1","The Hobbit: An Unexpected Journey",MediaType.MOVIE,2012,2,"169 min (182 extended)","Bilbo meets Thorin & Company."),
                e("lotr_h2","The Hobbit: The Desolation of Smaug",MediaType.MOVIE,2013,3,"161 min (186 extended)","Mirkwood and Laketown."),
                e("lotr_h3","The Hobbit: The Battle of the Five Armies",MediaType.MOVIE,2014,4,"144 min (164 extended)","Smaug falls; the battle for Erebor."),
                e("lotr_fotr_book","The Fellowship of the Ring (Book)",MediaType.BOOK,1954,5,"398 pages","Part 1 of LOTR. Frodo leaves the Shire, 3018."),
                e("lotr_fotr","LOTR: The Fellowship of the Ring",MediaType.MOVIE,2001,6,"178 min (208 extended)","The Fellowship is formed."),
                e("lotr_ttt_book","The Two Towers (Book)",MediaType.BOOK,1954,7,"352 pages","Part 2. The Fellowship breaks."),
                e("lotr_ttt","LOTR: The Two Towers",MediaType.MOVIE,2002,8,"179 min (235 extended)","Helm's Deep; Gollum guides Frodo."),
                e("lotr_rotk_book","The Return of the King (Book)",MediaType.BOOK,1955,8,"416 pages","Part 3. Minas Tirith and Mordor."),
                e("lotr_rotk","LOTR: The Return of the King",MediaType.MOVIE,2003,9,"201 min (263 extended)","The Ring is destroyed; Aragorn crowned."),
                e("lotr_silmarillion","The Silmarillion",MediaType.BOOK,1977,0.5,"365 pages","The Elder Days — creation myth and the First Age."),
                e("lotr_hurin","The Children of Húrin",MediaType.BOOK,2007,0.6,"313 pages","Tragic First Age tale of Túrin Turambar."),
                e("lotr_beren","Beren and Lúthien",MediaType.BOOK,2017,0.7,"288 pages","The great love story of the First Age."),
                e("lotr_gondolin","The Fall of Gondolin",MediaType.BOOK,2018,0.8,"304 pages","The hidden city's fall."),
                e("lotr_unfinished","Unfinished Tales",MediaType.BOOK,1980,0.9,"611 pages","Essays and fragments across all ages."),
                e("lotr_rings_of_power","The Lord of the Rings: The Rings of Power",MediaType.SERIES,2022,1.5,"2+ seasons","Second Age — the forging of the Rings."),
                e("lotr_rohirrim","The Lord of the Rings: The War of the Rohirrim",MediaType.ANIMATION,2024,6.5,"134 min","Anime film — Helm Hammerhand, 183 years before."),
                e("lotr_gollum","The Lord of the Rings: The Hunt for Gollum",MediaType.MOVIE,2027,10.5,"Upcoming","Andy Serkis directs and stars."),
                e("lotr_shadow_mordor","Middle-earth: Shadow of Mordor (Game)",MediaType.GAME,2014,4.5,"Action RPG","Talion and Celebrimbor between Hobbit and LOTR."),
                e("lotr_shadow_war","Middle-earth: Shadow of War (Game)",MediaType.GAME,2017,4.6,"Action RPG","Sequel — the siege of Minas Ithil.")
            )
        ),

        // ---------------- DC ----------------
        Franchise(
            id = "dc",
            name = "DC Universe",
            tagline = "Batman, Superman, Justice League & more",
            description = "The DCEU / DCU films in release order, with the animated classics every fan should watch.",
            colorHex = 0xFF1565C0,
            emoji = "🦇",
            tip = "Chronological tip: Wonder Woman (1918) and The Batman (2022, separate timeline) sit outside the main DCEU flow. Man of Steel → Batman v Superman → Justice League is the core arc.",
            entries = listOf(
                e("dc_ww","Wonder Woman",MediaType.MOVIE,2017,1,"141 min","Diana in WWI, 1918. Earliest DCEU-set film."),
                e("dc_mos","Man of Steel",MediaType.MOVIE,2013,2,"143 min","Superman's origin and Zod's invasion."),
                e("dc_bvs","Batman v Superman: Dawn of Justice",MediaType.MOVIE,2016,3,"151 min (Ultimate 183)","The Trinity's rift — watch the Ultimate Cut."),
                e("dc_ss","Suicide Squad",MediaType.MOVIE,2016,4,"123 min","Task Force X formed."),
                e("dc_ww84","Wonder Woman 1984",MediaType.MOVIE,2020,5,"151 min","Diana in 1984."),
                e("dc_jl","Justice League (Snyder Cut)",MediaType.MOVIE,2021,6,"242 min","The Snyder Cut — the full vision."),
                e("dc_aquaman","Aquaman",MediaType.MOVIE,2018,7,"143 min","Arthur Curry claims Atlantis."),
                e("dc_shazam","Shazam!",MediaType.MOVIE,2019,8,"132 min","Billy Batson gains powers."),
                e("dc_boP","Birds of Prey",MediaType.MOVIE,2020,9,"109 min","Harley Quinn and Gotham's women."),
                e("dc_batman","The Batman",MediaType.MOVIE,2022,10,"176 min","A younger Batman, separate timeline (Earth-2)."),
                e("dc_flash","The Flash",MediaType.MOVIE,2023,11,"144 min","Flashpoint resets the timeline."),
                e("dc_blue","Blue Beetle",MediaType.MOVIE,2023,12,"127 min","Jaime Reyes becomes Blue Beetle."),
                e("dc_aqua2","Aquaman and the Lost Kingdom",MediaType.MOVIE,2023,13,"124 min","Arthur vs Black Manta."),
                e("dc_tbtb","Superman (2025)",MediaType.MOVIE,2025,14,"129 min","James Gunn's new DCU begins."),
                e("dc_btas","Batman: The Animated Series",MediaType.CARTOON,1992,15,"85 episodes","The definitive animated Batman (1992–95)."),
                e("dc_justice_anim","Justice League (Animated Series)",MediaType.CARTOON,2001,16,"91 episodes","The classic DCAU Justice League."),
                e("dc_dark_knight","The Dark Knight Trilogy",MediaType.MOVIE,2005,17,"Batman Begins → Dark Knight → Rises (2005–2012)","Nolan's grounded Batman trilogy — watch in order."),
                e("dc_teen","Teen Titans (2003)",MediaType.CARTOON,2003,18,"65 episodes","Robin, Starfire, Raven, Beast Boy & Cyborg."),
                e("dc_superman78","Superman: The Movie (1978)",MediaType.MOVIE,1978,19,"143 min","Christopher Reeve — the classic origin."),
                e("dc_superman2","Superman II",MediaType.MOVIE,1980,20,"127 min","Zod and the Kryptonian villains."),
                e("dc_joker","Joker",MediaType.MOVIE,2019,21,"122 min","Arthur Fleck — standalone Elseworlds."),
                e("dc_joker2","Joker: Folie à Deux",MediaType.MOVIE,2024,22,"138 min","Musical sequel with Harley Quinn."),
                e("dc_tss","The Suicide Squad (2021)",MediaType.MOVIE,2021,23,"132 min","Gunn's soft reboot — Bloodsport, Peacemaker, King Shark."),
                e("dc_peacemaker","Peacemaker",MediaType.SERIES,2022,24,"2 seasons","HBO series following The Suicide Squad."),
                e("dc_penguin","The Penguin",MediaType.SERIES,2024,25,"8 episodes","Oz Cobb rises after The Batman."),
                e("dc_creature","Creature Commandos",MediaType.ANIMATION,2024,26,"7 episodes","First DCU animated series."),
                e("dc_harley","Harley Quinn (Animated Series)",MediaType.CARTOON,2019,27,"5 seasons","Adult animated comedy."),
                e("dc_young_justice","Young Justice",MediaType.CARTOON,2010,28,"4 seasons","Sidekicks grow into the Justice League."),
                e("dc_batman_beyond","Batman Beyond",MediaType.CARTOON,1999,29,"52 episodes","Terry McGinnis in neo-Gotham."),
                e("dc_mask","Batman: Mask of the Phantasm",MediaType.ANIMATION,1993,30,"76 min","Theatrical DCAU film — Batman's origin revealed."),
                e("dc_flashpoint","Justice League: The Flashpoint Paradox",MediaType.ANIMATION,2013,31,"81 min","The animated film that reboots the DCAU."),
                e("dc_arkham","Batman: Arkham (Games)",MediaType.GAME,2009,32,"4 games","Asylum → City → Origins → Knight.")
            )
        ),

        // ---------------- AVATAR: THE LAST AIRBENDER ----------------
        Franchise(
            id = "avatar",
            name = "Avatar: The Last Airbender",
            tagline = "Cartoons & Legend of Korra",
            description = "The animated saga in story order — Aang's journey, then Korra's era a generation later.",
            colorHex = 0xFF0277BD,
            emoji = "🌊",
            tip = "Chronological tip: Watch Avatar (2005) fully before Korra (2012) — Korra is set ~70 years later and assumes you know Aang's story.",
            entries = listOf(
                e("atla_s1","Avatar: The Last Airbender — Book 1: Water",MediaType.CARTOON,2005,1,"20 episodes","Aang awakens; journey to the Water Tribes."),
                e("atla_s2","Avatar: The Last Airbender — Book 2: Earth",MediaType.CARTOON,2006,2,"20 episodes","Toph joins; Ba Sing Se and the Avatar State."),
                e("atla_s3","Avatar: The Last Airbender — Book 3: Fire",MediaType.CARTOON,2007,3,"21 episodes","Sozin's Comet; the final battle."),
                e("atla_movie","Avatar: The Last Airbender (2010 film)",MediaType.MOVIE,2010,4,"103 min","Live-action adaptation — optional, animated preferred."),
                e("korra_s1","The Legend of Korra — Book 1: Air",MediaType.CARTOON,2012,5,"12 episodes","Korra in Republic City vs the Equalists."),
                e("korra_s2","The Legend of Korra — Book 2: Spirits",MediaType.CARTOON,2013,6,"14 episodes","Raava, Vaatu and the spirit portals."),
                e("korra_s3","The Legend of Korra — Book 3: Change",MediaType.CARTOON,2014,7,"13 episodes","The Red Lotus and airbenders return."),
                e("korra_s4","The Legend of Korra — Book 4: Balance",MediaType.CARTOON,2014,8,"13 episodes","Kuvira and the Earth Empire."),
                e("atla_liveaction","Avatar: The Last Airbender (Netflix Series)",MediaType.SERIES,2024,1.5,"2 seasons","Live-action remake of Book 1 and beyond."),
                e("atla_comics","The Promise / The Search / The Rift (Comics)",MediaType.COMIC,2012,3.5,"Graphic novels","Zuko's mother and the Harmony Restoration Movement."),
                e("atla_comics2","Smoke and Shadow / North and South / Imbalance",MediaType.COMIC,2015,3.6,"Graphic novels","Post-war Republic City politics."),
                e("atla_kyoshi","The Rise of Kyoshi (Novel)",MediaType.BOOK,2019,0.5,"442 pages","Kyoshi's origin, centuries before Aang."),
                e("atla_yangchen","The Dawn of Yangchen (Novel)",MediaType.BOOK,2022,0.4,"336 pages","The airbending Avatar before Kyoshi."),
                e("atla_yangchen2","The Legacy of Yangchen (Novel)",MediaType.BOOK,2023,0.45,"352 pages","Sequel to Dawn of Yangchen."),
                e("korra_turf","The Legend of Korra: Turf Wars (Comics)",MediaType.COMIC,2017,8.5,"Graphic novels","Korra and Asami after the finale."),
                e("korra_ruins","The Legend of Korra: Ruins of the Empire (Comics)",MediaType.COMIC,2019,8.6,"Graphic novels","Kuvira's trial and redemption.")
            )
        ),

        // ---------------- JURASSIC PARK ----------------
        Franchise(
            id = "jurassic",
            name = "Jurassic Park / World",
            tagline = "The dinosaur saga in order",
            description = "From Hammond's park to Dominion — watch in release order; story and release are the same here.",
            colorHex = 0xFF558B2F,
            emoji = "🦖",
            tip = "Chronological tip: Release order IS chronological order for Jurassic. Camp Cretaceous (animated series) runs parallel to the Jurassic World films.",
            entries = listOf(
                e("jp1","Jurassic Park",MediaType.MOVIE,1993,1,"127 min","Crichton's park opens — and fails."),
                e("jp2","The Lost World: Jurassic Park",MediaType.MOVIE,1997,2,"129 min","Site B and the T. rex chick."),
                e("jp3","Jurassic Park III",MediaType.MOVIE,2001,3,"92 min","Isla Sorna again; Spinosaurus."),
                e("jw_camp","Jurassic World: Camp Cretaceous",MediaType.CARTOON,2020,4,"5 seasons","Animated — kids stranded during Jurassic World events."),
                e("jw1","Jurassic World",MediaType.MOVIE,2015,5,"124 min","The park reopens with Indominus rex."),
                e("jw2","Jurassic World: Fallen Kingdom",MediaType.MOVIE,2018,6,"128 min","The island erupts; dinosaurs reach the mainland."),
                e("jw3","Jurassic World: Dominion",MediaType.MOVIE,2022,7,"147 min","Original cast returns; locust plague."),
                e("jp_book","Jurassic Park (Novel)",MediaType.BOOK,1990,0.5,"448 pages","Michael Crichton's original novel."),
                e("jp_book2","The Lost World (Novel)",MediaType.BOOK,1995,0.6,"416 pages","Crichton's sequel novel."),
                e("jw_chaos","Jurassic World: Chaos Theory",MediaType.CARTOON,2024,8,"2 seasons","Animated sequel to Camp Cretaceous."),
                e("jw_rebirth","Jurassic World Rebirth",MediaType.MOVIE,2025,9,"134 min","Scarlett Johansson — new island, new dinosaurs."),
                e("jw_evolution","Jurassic World Evolution (Games)",MediaType.GAME,2018,10,"2 games","Build and manage your own dinosaur park.")
            )
        ),

        // ---------------- THE AVENGERS ANIMATED ----------------
        Franchise(
            id = "animated_mcu",
            name = "Marvel Animated Universe",
            tagline = "Cartoons & animated films",
            description = "Essential Marvel cartoons and animated movies, from the 90s classics to modern series.",
            colorHex = 0xFFEF6C00,
            emoji = "🎨",
            tip = "Chronological tip: X-Men: TAS (1992) and Spider-Man: TAS (1994) share a universe. Earth's Mightiest Heroes is the best standalone Avengers cartoon.",
            entries = listOf(
                e("am_xmen","X-Men: The Animated Series",MediaType.CARTOON,1992,1,"76 episodes (1992–97)","The definitive X-Men cartoon."),
                e("am_spidertas","Spider-Man: The Animated Series",MediaType.CARTOON,1994,2,"65 episodes (1994–98)","Peter Parker in the 90s, same universe as X-Men."),
                e("am_hulk","The Incredible Hulk (1996)",MediaType.CARTOON,1996,3,"21 episodes","Hulk's animated adventures."),
                e("am_emh","The Avengers: Earth's Mightiest Heroes",MediaType.CARTOON,2010,4,"52 episodes (2010–13)","Best Avengers cartoon — 2 seasons complete arc."),
                e("am_ussm","Ultimate Spider-Man",MediaType.CARTOON,2012,5,"104 episodes","Miles Morales era Spider-Man (with Avengers)."),
                e("am_avengers2013","Avengers Assemble (2013)",MediaType.CARTOON,2013,6,"5 seasons","Modern Avengers with Iron Man, Cap, Thor, Hulk."),
                e("am_ironman","Iron Man (Armored Adventures)",MediaType.CARTOON,2009,7,"26 episodes","Teen Tony Stark."),
                e("am_whatif","Marvel's What If...?",MediaType.ANIMATION,2021,8,"3 seasons","Animated anthology — alternate MCU timelines."),
                e("am_spiderverse","Spider-Man: Into the Spider-Verse",MediaType.ANIMATION,2019,9,"117 min","Miles Morales' origin — Oscar winner."),
                e("am_spiderverse2","Spider-Man: Across the Spider-Verse",MediaType.ANIMATION,2023,10,"140 min","The multiverse saga continues."),
                e("am_spiderman67","Spider-Man (1967 Series)",MediaType.CARTOON,1967,0.5,"52 episodes","The original animated Spider-Man."),
                e("am_spiderman81","Spider-Man and His Amazing Friends",MediaType.CARTOON,1981,0.6,"24 episodes","Iceman and Firestar team-up show."),
                e("am_spectacular","The Spectacular Spider-Man",MediaType.CARTOON,2008,0.7,"26 episodes","Widely praised modern retelling."),
                e("am_unlimited","Spider-Man Unlimited",MediaType.CARTOON,1999,0.8,"13 episodes","Counter-Earth spin-off of the 90s series."),
                e("am_ultimate_avengers","Ultimate Avengers (Films)",MediaType.ANIMATION,2006,0.9,"2 films","Direct-to-video Avengers films."),
                e("am_planet_hulk","Planet Hulk",MediaType.ANIMATION,2010,1.2,"81 min","Hulk exiled to Sakaar."),
                e("am_muva","Marvel Animated Features (2007–11)",MediaType.ANIMATION,2007,1.3,"6 films","Iron Man, Doctor Strange, Next Avengers, Hulk Vs, Thor: Tales of Asgard."),
                e("am_spiderman2017","Marvel's Spider-Man (2017)",MediaType.CARTOON,2017,11,"3 seasons","Horizon High era Peter Parker."),
                e("am_marvelzombies","Marvel Zombies",MediaType.ANIMATION,2025,12,"4 episodes","Adult animated horror series."),
                e("am_friendly","Your Friendly Neighborhood Spider-Man",MediaType.ANIMATION,2025,13,"2 seasons","Alternate-universe origin series."),
                e("am_bighero6","Big Hero 6",MediaType.ANIMATION,2014,14,"102 min","Baymax and Hiro — Marvel-based Disney film."),
                e("am_insomniac","Marvel's Spider-Man (Games)",MediaType.GAME,2018,15,"3 games","2018 → Miles Morales → Spider-Man 2.")
            )
        ),

        // ---------------- TRANSFORMERS ----------------
        Franchise(
            id = "transformers",
            name = "Transformers",
            tagline = "Movies, cartoons & comics",
            description = "The full saga — Bay films, Bumblebee's prequel, the classic 1986 movie and G1 cartoon.",
            colorHex = 0xFFB71C1C,
            emoji = "🤖",
            tip = "Chronological tip: Bumblebee (1987) is a prequel to the 2007 movie. Transformers: One (2024, animated) is set on Cybertron long before Earth. The 1986 animated film is a separate G1 timeline.",
            entries = listOf(
                e("tf_one","Transformers One",MediaType.ANIMATION,2024,1,"104 min","Animated origin on Cybertron — earliest story-wise."),
                e("tf_bumblebee","Bumblebee",MediaType.MOVIE,2018,2,"114 min","1987 prequel — Bumblebee hides in California."),
                e("tf_2007","Transformers (2007)",MediaType.MOVIE,2007,3,"144 min","Sam Witwicky and the AllSpark."),
                e("tf_rotf","Transformers: Revenge of the Fallen",MediaType.MOVIE,2009,4,"150 min","Egypt and the Fallen."),
                e("tf_dotm","Transformers: Dark of the Moon",MediaType.MOVIE,2011,5,"154 min","Chicago battle; Sentinel Prime."),
                e("tf_aoe","Transformers: Age of Extinction",MediaType.MOVIE,2014,6,"165 min","Mark Wahlberg era; Dinobots."),
                e("tf_tlk","Transformers: The Last Knight",MediaType.MOVIE,2017,7,"154 min","Arthurian legend meets Cybertron."),
                e("tf_86","Transformers: The Movie (1986)",MediaType.ANIMATION,1986,8,"84 min","G1 classic — separate timeline (Unicron)."),
                e("tf_g1","Transformers: Generation 1 (Series)",MediaType.CARTOON,1984,9,"98 episodes (1984–87)","The original cartoon series."),
                e("tf_prime","Transformers: Prime",MediaType.CARTOON,2010,10,"65 episodes","Most acclaimed modern TF cartoon."),
                e("tf_beastwars","Transformers: Beast Wars",MediaType.CARTOON,1996,10.5,"52 episodes","CGI sequel to G1 — Maximals vs Predacons."),
                e("tf_armada","Transformers: Armada",MediaType.CARTOON,2002,10.6,"52 episodes","Unicron trilogy begins."),
                e("tf_animated","Transformers: Animated",MediaType.CARTOON,2007,10.7,"42 episodes","Stylized Cartoon Network series."),
                e("tf_cyberverse","Transformers: Cyberverse",MediaType.CARTOON,2018,10.8,"4 seasons","Bumblebee loses his memory."),
                e("tf_wfc","Transformers: War for Cybertron Trilogy",MediaType.CARTOON,2020,11,"3 chapters","Netflix anime — Siege, Earthrise, Kingdom."),
                e("tf_earthspark","Transformers: EarthSpark",MediaType.CARTOON,2022,12,"3 seasons","Terrans born on Earth."),
                e("tf_risebeasts","Transformers: Rise of the Beasts",MediaType.MOVIE,2023,12.5,"127 min","Beast Wars crossover sequel to Bumblebee."),
                e("tf_comics","Transformers (IDW Comics)",MediaType.COMIC,2005,13,"Ongoing runs","More Than Meets the Eye and Lost Light."),
                e("tf_fall","Transformers: Fall of Cybertron (Game)",MediaType.GAME,2012,13.5,"Campaign","High Moon's Cybertron duology.")
            )
        ),

        // ---------------- POKÉMON ----------------
        Franchise(
            id = "pokemon",
            name = "Pokémon",
            tagline = "Anime films & series in order",
            description = "Ash's journey from Pallet Town to champion — series arcs and the movies that tie in.",
            colorHex = 0xFFF9A825,
            emoji = "⚡",
            tip = "Chronological tip: Indigo League → Orange Islands → Johto → Hoenn → Sinnoh → Unova → Kalos → Alola → Galar. Movies slot into whichever region Ash is in at the time.",
            entries = listOf(
                e("pk_indigo","Pokémon: Indigo League",MediaType.CARTOON,1997,1,"Season 1 — 52 eps","Ash starts his journey; Kanto."),
                e("pk_m1","Pokémon: The First Movie",MediaType.MOVIE,1998,2,"75 min","Mewtwo strikes back (after Indigo League start)."),
                e("pk_orange","Pokémon: Adventures in the Orange Islands",MediaType.CARTOON,1999,3,"Season 2 — 36 eps","Orange Archipelago."),
                e("pk_m2","Pokémon: The Movie 2000",MediaType.MOVIE,1999,4,"101 min","Lugia awakens."),
                e("pk_johto","Pokémon: The Johto Journeys",MediaType.CARTOON,1999,5,"Seasons 3–5","Johto League Champions arc."),
                e("pk_m3","Pokémon 3: The Movie",MediaType.MOVIE,2000,6,"74 min","Entei and Spell of the Unown."),
                e("pk_hoenn","Pokémon: Advanced (Hoenn)",MediaType.CARTOON,2002,7,"Seasons 6–9","Hoenn region — May joins."),
                e("pk_m4","Destiny Deoxys / Jirachi Wish Maker",MediaType.MOVIE,2003,8,"Movies 6–7","Hoenn-era films."),
                e("pk_sinnoh","Pokémon: Diamond and Pearl (Sinnoh)",MediaType.CARTOON,2006,9,"Seasons 10–13","Sinnoh with Dawn."),
                e("pk_unova","Pokémon: Black & White (Unova)",MediaType.CARTOON,2010,10,"Seasons 14–16","Unova — Iris and Cilan."),
                e("pk_kalos","Pokémon: XY (Kalos)",MediaType.CARTOON,2013,11,"Seasons 17–19","Serena arc; Mega Evolution."),
                e("pk_alola","Pokémon: Sun & Moon (Alola)",MediaType.CARTOON,2016,12,"Seasons 20–22","School in Alola; still an anime reboot tone."),
                e("pk_journeys","Pokémon Journeys (Galar)",MediaType.CARTOON,2019,13,"Seasons 23-25","World travel; Ash becomes Champion."),
                e("pk_horizons","Pokémon Horizons",MediaType.CARTOON,2023,14,"New series","New protagonists Liko & Roy - post-Ash era."),
                e("pk_games","Pokémon (Main Games)",MediaType.GAME,1996,15,"Gen 1-9","Red/Blue through Scarlet/Violet, plus Legends: Arceus."),
                e("pk_adventures","Pokémon Adventures (Manga)",MediaType.COMIC,1997,16,"64+ volumes","The long-running manga adaptation."),
                e("pk_origins","Pokémon Origins",MediaType.ANIMATION,2013,17,"4 episodes","Red's journey — faithful to the games."),
                e("pk_generations","Pokémon Generations",MediaType.CARTOON,2016,18,"18 shorts","Animated vignettes across all regions."),
                e("pk_twilight","Pokémon: Twilight Wings",MediaType.CARTOON,2020,19,"7 shorts","Galar-focused web series."),
                e("pk_concierge","Pokémon Concierge",MediaType.ANIMATION,2023,20,"4 episodes","Stop-motion resort series."),
                e("pk_detective","Detective Pikachu",MediaType.MOVIE,2019,21,"104 min","Live-action mystery film."),
                e("pk_m20","Pokémon the Movie: I Choose You! & Remakes",MediaType.MOVIE,2017,22,"Films 20-23","Alternate-continuity movie reboot series.")
            )
        ),

        // ---------------- X-MEN ----------------
        Franchise(
            id = "xmen",
            name = "X-Men",
            tagline = "Films & animated series",
            description = "The Fox X-Men films, Deadpool, and the beloved animated series — in full timeline order.",
            colorHex = 0xFF6A1B9A,
            emoji = "✖️",
            tip = "Chronological tip: First Class (1962) → Days of Future Past fixes the timeline → Apocalypse → Dark Phoenix → the original trilogy plays differently after the reset. Deadpool (2016+) is its own branch.",
            entries = listOf(
                e("x_fc","X-Men: First Class",MediaType.MOVIE,2011,1,"132 min","1962 — Xavier & Magneto meet."),
                e("x_origins","X-Men Origins: Wolverine",MediaType.MOVIE,2009,2,"107 min","Logan's weapon X story (prequel-ish)."),
                e("xmen_tas","X-Men: The Animated Series",MediaType.CARTOON,1992,3,"76 episodes","The 90s classic — separate animated timeline."),
                e("x1","X-Men (2000)",MediaType.MOVIE,2000,4,"104 min","The modern era begins."),
                e("x2","X2: X-Men United",MediaType.MOVIE,2003,5,"134 min"),
                e("x3","X-Men: The Last Stand",MediaType.MOVIE,2006,6,"104 min"),
                e("x_wolverine","The Wolverine",MediaType.MOVIE,2013,7,"126 min","Japan — after Last Stand."),
                e("x_dofp","X-Men: Days of Future Past",MediaType.MOVIE,2014,8,"132 min","Time travel resets the timeline."),
                e("x_apoc","X-Men: Apocalypse",MediaType.MOVIE,2016,9,"144 min","1983 — the new team faces Apocalypse."),
                e("x_phoenix","X-Men: Dark Phoenix",MediaType.MOVIE,2019,10,"114 min","1992 — Jean Grey's saga."),
                e("x_dp","Deadpool",MediaType.MOVIE,2016,11,"108 min","Wade Wilson — separate, meta timeline."),
                e("x_dp2","Deadpool 2",MediaType.MOVIE,2018,12,"119 min"),
                e("x_newmutants","The New Mutants",MediaType.MOVIE,2020,13,"94 min","Horror-tinged mutant film."),
                e("x97","X-Men '97",MediaType.CARTOON,2024,14,"2 seasons so far","Direct revival of the 90s series."),
                e("x_dp3","Deadpool & Wolverine",MediaType.MOVIE,2024,15,"128 min","Joins the MCU multiverse."),
                e("x_evolution","X-Men: Evolution",MediaType.CARTOON,2000,15.5,"4 seasons","Teen X-Men in high school."),
                e("x_wolverine_animated","Wolverine and the X-Men",MediaType.CARTOON,2009,15.6,"26 episodes","Logan leads after the team disbands."),
                e("x_legion","Legion",MediaType.SERIES,2017,15.7,"3 seasons","David Haller — surreal FX series."),
                e("x_gifted","The Gifted",MediaType.SERIES,2017,15.8,"2 seasons","Mutant family on the run."),
                e("x_comics","X-Men (Comics)",MediaType.COMIC,1963,15.9,"Ongoing runs","Claremont's run, House of X/Powers of X, Krakoa era."),
                e("x_games","X-Men (Games)",MediaType.GAME,1992,16,"Arcade to console","X-Men Arcade, Mutant Apocalypse, Legends, Marvel's Midnight Suns.")
            )
        ),

        // ---------------- NARNIA & OTHER BOOKS ----------------
        Franchise(
            id = "narnia",
            name = "Chronicles of Narnia",
            tagline = "Books & films in reading order",
            description = "C.S. Lewis's seven books — publication order vs. chronological (Narnia-time) order.",
            colorHex = 0xFF4E342E,
            emoji = "🦁",
            tip = "Chronological tip: Start with The Magician's Nephew (the creation of Narnia) if you prefer story order. Publication order starts with The Lion, the Witch and the Wardrobe.",
            entries = listOf(
                e("nar_lww","The Lion, the Witch and the Wardrobe",MediaType.BOOK,1950,2,"172 pages / 2005 film 143 min","Published first; set ~1000 years after creation."),
                e("nar_pc","Prince Caspian",MediaType.BOOK,1951,3,"195 pages / 2008 film 150 min","1300 years after creation."),
                e("nar_voyage","The Voyage of the Dawn Treader",MediaType.BOOK,1952,4,"208 pages / 2010 film 113 min","Caspian's sea voyage."),
                e("nar_silver","The Silver Chair",MediaType.BOOK,1953,5,"211 pages","Eustace & Jill rescue Rilian."),
                e("nar_hb","The Horse and His Boy",MediaType.BOOK,1950,6,"199 pages","Side-story set during LWW era (written later)."),
                e("nar_mage","The Magician's Nephew",MediaType.BOOK,1955,1,"183 pages","Chronologically FIRST — Narnia is created."),
                e("nar_last","The Last Battle",MediaType.BOOK,1956,7,"184 pages","The end of Narnia - final book."),
                e("nar_bbc","BBC Narnia Adaptations (1988-90)",MediaType.SERIES,1988,7.5,"4 serials","LWW, Prince Caspian, Dawn Treader, Silver Chair."),
                e("nar_radio","BBC Radio 4 Dramatisations",MediaType.SERIES,1981,7.6,"7 radio plays","Full-cast audio adaptations of all seven books."),
                e("nar_boxen","Boxen: The Imaginary World",MediaType.BOOK,1985,0.5,"Short stories","Lewis's childhood stories of Boxen.")
            )
        ),

        // ---------------- DUNE ----------------
        Franchise(
            id = "dune",
            name = "Dune",
            tagline = "Books & films — Arrakis saga",
            description = "Frank Herbert's epic read in publication order, then Villeneuve's films. The spice must flow!",
            colorHex = 0xFFC67B3C,
            emoji = "🏜️",
            tip = "Chronological tip: Dune: Part Two adapts the second half of the first novel. Sequels (Messiah, Children…) continue Paul's story decades later — read the books in order, they are chronological.",
            entries = listOf(
                e("dune_1984","Dune (1984 film)",MediaType.MOVIE,1984,1,"137 min","David Lynch's cult adaptation of the first novel."),
                e("dune_book1","Dune (1965 novel)",MediaType.BOOK,1965,2,"688 pages","Book 1 — Paul Atreides and Arrakis."),
                e("dune_p1","Dune: Part One",MediaType.MOVIE,2021,3,"155 min","Villeneuve's first half."),
                e("dune_p2","Dune: Part Two",MediaType.MOVIE,2024,4,"166 min","Villeneuve's second half — Paul rises."),
                e("dune_messiah","Dune Messiah (1969)",MediaType.BOOK,1969,5,"331 pages","Book 2 — Paul's reign and its cost."),
                e("dune_children","Children of Dune (1976)",MediaType.BOOK,1976,6,"444 pages","Book 3 — the twins Leto II & Ghanima."),
                e("dune_god","God Emperor of Dune (1981)",MediaType.BOOK,1981,7,"496 pages","Book 4 — 3,500 years later."),
                e("dune_heretics","Heretics of Dune (1984)",MediaType.BOOK,1984,8,"480 pages","Book 5 — the Bene Gesserit return."),
                e("dune_chapter","Chapterhouse: Dune (1985)",MediaType.BOOK,1985,9,"432 pages","Book 6 (final Herbert) - cliffhanger ending."),
                e("dune_prophecy","Dune: Prophecy",MediaType.SERIES,2024,0.5,"2 seasons","HBO series - the Bene Gesserit 10,000 years earlier."),
                e("dune_2000","Frank Herbert's Dune (2000 Miniseries)",MediaType.SERIES,2000,10,"3 parts","Sci-Fi Channel adaptation of book 1."),
                e("dune_cod_series","Frank Herbert's Children of Dune (2003)",MediaType.SERIES,2003,11,"3 parts","Adapts Messiah and Children of Dune."),
                e("dune_hunters","Hunters of Dune (2006)",MediaType.BOOK,2006,12,"524 pages","Brian Herbert & Kevin J. Anderson - Book 7."),
                e("dune_sandworms","Sandworms of Dune (2007)",MediaType.BOOK,2007,13,"496 pages","Book 8 - concludes the saga."),
                e("dune_atreides","Prelude to Dune: House Atreides",MediaType.BOOK,1999,0.6,"608 pages","Prequel trilogy on House Atreides."),
                e("dune_awakening","Dune: Awakening (Game)",MediaType.GAME,2025,14,"Survival MMO","Open-world Arrakis survival."),
                e("dune_spicewars","Dune: Spice Wars (Game)",MediaType.GAME,2023,15,"RTS","4X strategy take on Arrakis.")
            )
        ),

        // ---------------- JAMES BOND ----------------
        Franchise(
            id = "bond",
            name = "James Bond (007)",
            tagline = "All 25 films in order",
            description = "From Connery to Craig — every official Bond film in release order. Daniel Craig's era is one continuous story.",
            colorHex = 0xFF37474F,
            emoji = "🎩",
            tip = "Chronological tip: Craig's five films (Casino → Quantum → Skyfall → Spectre → No Time To Die) form one arc. All other eras are standalone adventures — release order is the way to go.",
            entries = listOf(
                e("bond_drno","Dr. No",MediaType.MOVIE,1962,1,"110 min","Sean Connery debuts as Bond."),
                e("bond_frwl","From Russia with Love",MediaType.MOVIE,1963,2,"115 min"),
                e("bond_gf","Goldfinger",MediaType.MOVIE,1964,3,"110 min","The classic — Oddjob's hat."),
                e("bond_tb","Thunderball",MediaType.MOVIE,1965,4,"130 min"),
                e("bond_yolt","You Only Live Twice",MediaType.MOVIE,1967,5,"117 min","Bond fakes his death in Japan."),
                e("bond_ohmss","On Her Majesty's Secret Service",MediaType.MOVIE,1969,6,"142 min","George Lazenby; wedding ending."),
                e("bond_daf","Diamonds Are Forever",MediaType.MOVIE,1971,7,"120 min","Connery returns."),
                e("bond_lald","Live and Let Die",MediaType.MOVIE,1973,8,"121 min","Roger Moore era begins."),
                e("bond_tmwtgg","The Man with the Golden Gun",MediaType.MOVIE,1974,9,"125 min","Scaramanga."),
                e("bond_tspy","The Spy Who Loved Me",MediaType.MOVIE,1977,10,"125 min"),
                e("bond_mr","Moonraker",MediaType.MOVIE,1979,11,"126 min","Space station finale."),
                e("bond_fyeo","For Your Eyes Only",MediaType.MOVIE,1981,12,"127 min"),
                e("bond_op","Octopussy",MediaType.MOVIE,1983,13,"131 min"),
                e("bond_avtak","A View to a Kill",MediaType.MOVIE,1985,14,"131 min","Christopher Walken as Zorin."),
                e("bond_tld","The Living Daylights",MediaType.MOVIE,1987,15,"130 min","Timothy Dalton era."),
                e("bond_ltk","Licence to Kill",MediaType.MOVIE,1989,16,"133 min"),
                e("bond_ge","GoldenEye",MediaType.MOVIE,1995,17,"130 min","Pierce Brosnan debuts."),
                e("bond_tnd","Tomorrow Never Dies",MediaType.MOVIE,1997,18,"119 min"),
                e("bond_twatw","The World Is Not Enough",MediaType.MOVIE,1999,19,"128 min"),
                e("bond_dad","Die Another Day",MediaType.MOVIE,2002,20,"133 min","20th Bond film; Brosnan's last."),
                e("bond_cr","Casino Royale",MediaType.MOVIE,2006,21,"144 min","Daniel Craig — reboot, continuous arc starts."),
                e("bond_qos","Quantum of Solace",MediaType.MOVIE,2008,22,"106 min","Direct sequel to Casino Royale."),
                e("bond_sf","Skyfall",MediaType.MOVIE,2012,23,"143 min","Silva; M's past."),
                e("bond_sp","Spectre",MediaType.MOVIE,2015,24,"148 min","Blofeld revealed."),
                e("bond_nttd","No Time to Die",MediaType.MOVIE,2021,25,"163 min","Craig's final film - the arc ends."),
                e("bond_67","Casino Royale (1967)",MediaType.MOVIE,1967,26,"131 min","Satirical non-Eon spoof."),
                e("bond_nsna","Never Say Never Again",MediaType.MOVIE,1983,27,"134 min","Unofficial Connery return (Thunderball remake)."),
                e("bond_books","Ian Fleming's Novels",MediaType.BOOK,1953,0.5,"14 books","Casino Royale (1953) through Octopussy (1966)."),
                e("bond_goldeneye_game","GoldenEye 007 (Game)",MediaType.GAME,1997,28,"N64 classic","The FPS that defined the genre."),
                e("bond_games","Bond Video Games",MediaType.GAME,2002,29,"Multiple titles","Nightfire, Everything or Nothing, Blood Stone.")
            )
        ),

        // ---------------- FAST & FURIOUS ----------------
        Franchise(
            id = "fastfurious",
            name = "Fast & Furious",
            tagline = "The family saga in order",
            description = "Street racing to globe-trotting heists — watch in release order; Fast X is the current finale.",
            colorHex = 0xFF00695C,
            emoji = "🏎️",
            tip = "Chronological tip: Tokyo Drift (2006) is set AFTER Fast & Furious 4–6. Hobbs & Shaw is a spin-off. Release order works perfectly — Tokyo Drift's ending pays off in Furious 7.",
            entries = listOf(
                e("ff1","The Fast and the Furious",MediaType.MOVIE,2001,1,"106 min","Brian meets Dom. Where it all began."),
                e("ff2","2 Fast 2 Furious",MediaType.MOVIE,2003,2,"107 min","Roman joins; Miami."),
                e("ff_td","The Fast and the Furious: Tokyo Drift",MediaType.MOVIE,2006,3,"104 min","Han in Tokyo — later revealed as mid-saga."),
                e("ff4","Fast & Furious (2009)",MediaType.MOVIE,2009,4,"107 min","Dom & Brian reunite."),
                e("ff5","Fast Five",MediaType.MOVIE,2011,5,"130 min","Rio heist — the series goes big."),
                e("ff6","Fast & Furious 6",MediaType.MOVIE,2013,6,"130 min","Deckard Shaw teased in post-credits."),
                e("ff7","Furious 7",MediaType.MOVIE,2015,7,"137 min","Farewell to Paul Walker (Brian O'Conner)."),
                e("ff8","The Fate of the Furious",MediaType.MOVIE,2017,8,"136 min","Dom turns villain."),
                e("ff_hs","Fast & Furious Presents: Hobbs & Shaw",MediaType.MOVIE,2019,9,"137 min","Spin-off — Dwayne Johnson & Jason Statham."),
                e("ff9","F9: The Fast Saga",MediaType.MOVIE,2021,10,"143 min","Jakob revealed; space car."),
                e("ff10","Fast X",MediaType.MOVIE,2023,11,"141 min","Dante Reyes seeks revenge - cliffhanger."),
                e("ff_losbandoleros","Los Bandoleros (Short)",MediaType.MOVIE,2009,11.5,"20 min","Short bridging Tokyo Drift and Fast & Furious."),
                e("ff_spyracers","Fast & Furious: Spy Racers",MediaType.CARTOON,2019,12,"6 seasons","Animated series - Dom's cousin Tony Toretto."),
                e("ff11","Fast X: Part 2",MediaType.MOVIE,2026,13,"Upcoming","The final chapter of the main saga."),
                e("ff_games","Fast & Furious (Games)",MediaType.GAME,2013,14,"Multiple titles","Showdown, Crossroads, Spy Racers: Rise of SH1FT3R.")
            )
        ),

        // ---------------- JOHN WICK ----------------
        Franchise(
            id = "johnwick",
            name = "John Wick",
            tagline = "The Baba Yaga saga",
            description = "Four films, one relentless revenge story — release and story order are identical.",
            colorHex = 0xFF263238,
            emoji = "🔫",
            tip = "Chronological tip: John Wick 2 is set days after 1, 3 (Parabellum) hours after 2, and 4 picks up after that. The Continental spin-off series sits before JW4.",
            entries = listOf(
                e("wick1","John Wick",MediaType.MOVIE,2014,1,"101 min","They took his dog. Mistake."),
                e("wick2","John Wick: Chapter 2",MediaType.MOVIE,2017,2,"122 min","The blood oath comes due."),
                e("wick3","John Wick: Chapter 3 – Parabellum",MediaType.MOVIE,2019,3,"130 min","Excommunicado — everyone hunts John."),
                e("jw_continental","The Continental (Series)",MediaType.SERIES,2023,4,"3 episodes","Prequel series — 1970s origin of the hotel."),
                e("jw_ballerina","Ballerina",MediaType.MOVIE,2025,5,"125 min","Spin-off assassin (Ana de Armas) — set during JW3 era."),
                e("jw4","John Wick: Chapter 4",MediaType.MOVIE,2023,6,"169 min","The Osaka / Berlin / Paris journey."),
                e("jw_comics","John Wick (Comics)",MediaType.COMIC,2017,6.5,"Dynamite series","Expanded canon stories."),
                e("jw_hex","John Wick Hex (Game)",MediaType.GAME,2019,7,"Tactical strategy","Timeline-driven tactical combat."),
                e("jw_caine","John Wick Presents: Caine",MediaType.MOVIE,2026,8,"Upcoming","Donnie Yen spin-off."),
                e("jw5","John Wick: Chapter 5",MediaType.MOVIE,2027,9,"Upcoming","Confirmed fifth chapter.")
            )
        ),

        // ---------------- THE HUNGER GAMES ----------------
        Franchise(
            id = "hungergames",
            name = "The Hunger Games",
            tagline = "Books & films — Panem in order",
            description = "Suzanne Collins' trilogy plus the prequels. Read/watch in publication order, or start 64 years earlier with Ballad.",
            colorHex = 0xFFE65100,
            emoji = "🏹",
            tip = "Chronological tip: The Ballad of Songbirds and Snakes (film 2023) is set 64 years before Katniss — watch it last for the full picture, or first for pure timeline order. Sunrise on the Reaping (2026 film) covers Haymitch's Games.",
            entries = listOf(
                e("hg_book1","The Hunger Games (Book)",MediaType.BOOK,2008,2,"374 pages","Katniss volunteers for Peeta."),
                e("hg_f1","The Hunger Games (Film)",MediaType.MOVIE,2012,3,"142 min","Film adaptation of book 1."),
                e("hg_book2","Catching Fire (Book)",MediaType.BOOK,2009,4,"391 pages","The Quarter Quell."),
                e("hg_f2","The Hunger Games: Catching Fire",MediaType.MOVIE,2013,5,"146 min"),
                e("hg_book3","Mockingjay (Book)",MediaType.BOOK,2010,6,"390 pages","Rebellion — split into two films."),
                e("hg_f3a","Mockingjay – Part 1",MediaType.MOVIE,2014,7,"123 min"),
                e("hg_f3b","Mockingjay – Part 2",MediaType.MOVIE,2015,8,"137 min"),
                e("hg_ballad_book","The Ballad of Songbirds and Snakes (Book)",MediaType.BOOK,2020,1,"517 pages","Young Coriolanus Snow — 64 years earlier."),
                e("hg_ballad","The Ballad of Songbirds and Snakes (Film)",MediaType.MOVIE,2023,9,"157 min","Film of the prequel."),
                e("hg_sunrise_book","Sunrise on the Reaping (Book)",MediaType.BOOK,2025,10,"400 pages","Haymitch's Hunger Games (50th)."),
                e("hg_sunrise","Sunrise on the Reaping (Film)",MediaType.MOVIE,2026,11,"Upcoming","Film adaptation - releasing 2026."),
                e("hg_illustrated","The Hunger Games: Illustrated Edition",MediaType.BOOK,2023,11.5,"512 pages","Illustrated anniversary edition of book 1."),
                e("hg_world","The World of the Hunger Games",MediaType.BOOK,2012,12,"192 pages","Official companion guide to Panem."),
                e("hg_games","The Hunger Games: Panem Rising (Game)",MediaType.GAME,2016,13,"Mobile","Strategy game set in Panem.")
            )
        ),

        // ---------------- NARUTO ----------------
        Franchise(
            id = "naruto",
            name = "Naruto",
            tagline = "Anime series & movies in order",
            description = "Naruto → Shippuden → Boruto, with the movies slotted into their arcs. Believe it!",
            colorHex = 0xFFF57F17,
            emoji = "🍥",
            tip = "Chronological tip: Watch the original Naruto (2002) first, then Shippuden. Movies fit after the arcs noted — The Last (2014) bridges Shippuden's ending and Boruto. Boruto is the next generation.",
            entries = listOf(
                e("naruto_orig","Naruto (Original Series)",MediaType.CARTOON,2002,1,"220 episodes","Naruto becomes a ninja; Sasuke rivalry."),
                e("naruto_m1","Naruto the Movie: Ninja Clash in the Land of Snow",MediaType.MOVIE,2004,2,"86 min","After the Land of Waves arc."),
                e("naruto_legend","Naruto: Legend of the Stone of Gelel",MediaType.MOVIE,2005,3,"96 min","Original-series film 2."),
                e("naruto_guardians","Naruto: Guardians of the Crescent Moon Kingdom",MediaType.MOVIE,2006,4,"95 min","Original-series film 3."),
                e("naruto_ship","Naruto Shippuden",MediaType.CARTOON,2007,5,"500 episodes","Older Naruto returns; Akatsuki & war arcs."),
                e("naruto_ship_m1","Naruto Shippuden the Movie",MediaType.MOVIE,2007,6,"95 min","Early Shippuden."),
                e("naruto_bonds","Naruto Shippuden the Movie: Bonds",MediaType.MOVIE,2008,7,"93 min"),
                e("naruto_willoffire","Naruto Shippuden the Movie: The Will of Fire",MediaType.MOVIE,2009,8,"96 min"),
                e("naruto_losttower","Naruto Shippuden the Movie: The Lost Tower",MediaType.MOVIE,2010,9,"85 min","Time travel to Minato's era."),
                e("naruto_bloodprison","Naruto Shippuden the Movie: Blood Prison",MediaType.MOVIE,2011,10,"102 min"),
                e("naruto_road","Naruto the Movie: Road to Ninja",MediaType.MOVIE,2012,11,"110 min","Alternate Konoha — Kurama's story."),
                e("naruto_last","The Last: Naruto the Movie",MediaType.MOVIE,2014,12,"112 min","Bridges Shippuden's ending to Boruto."),
                e("naruto_boruto_movie","Boruto: Naruto the Movie",MediaType.MOVIE,2015,13,"96 min","Boruto's prologue film."),
                e("boruto","Boruto: Naruto Next Generations",MediaType.CARTOON,2017,14,"293 episodes","The new generation — Naruto is Hokage."),
                e("naruto_gaiden","Naruto Gaiden (Manga)",MediaType.COMIC,2015,15,"10 chapters","Sarada's story - bridges to Boruto."),
                e("naruto_manga","Naruto (Manga)",MediaType.COMIC,1999,0.5,"700 chapters","Kishimoto's original manga."),
                e("naruto_rocklee","Rock Lee & His Ninja Pals",MediaType.CARTOON,2012,16,"51 episodes","Comedy spin-off series."),
                e("boruto_manga","Boruto (Manga)",MediaType.COMIC,2016,17,"80 chapters","Monthly manga, separate from the anime."),
                e("boruto_tbv","Boruto: Two Blue Vortex",MediaType.COMIC,2023,18,"Ongoing","Time-skip continuation of the manga."),
                e("naruto_storm","Naruto Ultimate Ninja Storm (Games)",MediaType.GAME,2008,19,"5 games","Storm 1-4 plus Connections."),
                e("naruto_boruto_s2","Boruto: Naruto Next Generations (Part 2)",MediaType.CARTOON,2024,20,"Ongoing","Post-timeskip anime continuation.")
            )
        ),

        // ---------------- ONE PIECE ----------------
        Franchise(
            id = "onepiece",
            name = "One Piece",
            tagline = "Anime arcs & movies in order",
            description = "The Straw Hats' voyage saga by saga — anime arcs in order, with key movies slotted in.",
            colorHex = 0xFFEF5350,
            emoji = "🏴‍☠️",
            tip = "Chronological tip: East Blue → Alabasta → Skypeia → Water 7/Enies Lobby → Thriller Bark → Sabaody/War of Marineford → Fish-Man Island → Punk Hazard → Dressrosa → Zou → Whole Cake → Wano → Egghead. Strong World (2009) fits after Thriller Bark; Film Z after Punk Hazard.",
            entries = listOf(
                e("op_eastblue","East Blue Saga",MediaType.CARTOON,1999,1,"Arcs: Romance Dawn → Loguetown (eps 1–61)","Luffy recruits Zoro, Nami, Usopp, Sanji."),
                e("op_alabasta","Alabasta Saga (incl. Skypiea)",MediaType.CARTOON,2001,2,"Arcs: Reverse Mountain → Skypiea (eps 62–195)","Chopper, Robin, Enel."),
                e("op_water7","Water 7 & Enies Lobby Saga",MediaType.CARTOON,2004,3,"Arcs: Long Ring Long Land → Enies Lobby (eps 196–325)","Franky; declares war on the World Government."),
                e("op_strongworld","One Piece Film: Strong World",MediaType.MOVIE,2009,4,"113 min","Film — after Thriller Bark."),
                e("op_thriller","Thriller Bark Saga",MediaType.CARTOON,2007,5,"Arcs: Thriller Bark → Sabaody (eps 326–384)","Brook joins."),
                e("op_marineford","Marineford Saga",MediaType.CARTOON,2009,6,"Arcs: Amazon Lily → Marineford (eps 385–516)","Ace's rescue; Whitebeard war."),
                e("op_fishman","Fish-Man Island Saga",MediaType.CARTOON,2011,7,"Arcs: Return to Sabaody → Fish-Man Island (eps 517–574)","Time-skip reunion arc."),
                e("op_z","One Piece Film: Z",MediaType.MOVIE,2012,8,"107 min","Film — after Punk Hazard begins."),
                e("op_punkhazard","Punk Hazard Saga",MediaType.CARTOON,2012,9,"Arcs: Punk Hazard → Dressrosa (eps 575–746)","Law alliance; Doflamingo."),
                e("op_gold","One Piece Film: Gold",MediaType.MOVIE,2016,10,"120 min","Gran Tesoro — after Dressrosa."),
                e("op_zou","Zou Saga",MediaType.CARTOON,2015,11,"Arcs: Zou → Whole Cake Island (eps 747–891)","Sanji rescue; Big Mom."),
                e("op_stampede","One Piece: Stampede",MediaType.MOVIE,2019,12,"101 min","Pirate festival — after Whole Cake."),
                e("op_wano","Wano Country Saga",MediaType.CARTOON,2019,13,"Arcs: Reverie → Wano (eps 892–1085)","Kaido's defeat; Luffy's Gear 5 debut."),
                e("op_red","One Piece Film: Red",MediaType.MOVIE,2022,14,"115 min","Uta & Shanks — after Wano."),
                e("op_egghead","Egghead Arc",MediaType.CARTOON,2024,15,"Arcs: Egghead (eps 1086+)","Dr. Vegapunk's island; the outside world moves."),
                e("op_manga","One Piece (Manga)",MediaType.COMIC,1997,0.5,"1100+ chapters","Eiichiro Oda's original manga."),
                e("op_heartofgold","One Piece: Heart of Gold (TV Special)",MediaType.ANIMATION,2016,16,"105 min","TV special tying into Film Gold."),
                e("op_liveaction","One Piece (Netflix Series)",MediaType.SERIES,2023,17,"2+ seasons","Live-action East Blue adaptation."),
                e("op_odyssey","One Piece Odyssey (Game)",MediaType.GAME,2023,18,"JRPG","Original story with Oda-designed monsters."),
                e("op_piratewarriors","One Piece: Pirate Warriors (Games)",MediaType.GAME,2012,19,"5 games","Musou action series.")
            )
        ),

        // ---------------- BATMAN (LIVE-ACTION) ----------------
        Franchise(
            id = "batman_live",
            name = "Batman (Live-Action Films)",
            tagline = "Every Batman era in order",
            description = "From 1966 camp to Pattinson's detective — all the live-action Batman films in release order.",
            colorHex = 0xFF455A64,
            emoji = "🦇",
            tip = "Chronological tip: Burton's and Nolan's trilogies are self-contained. The Dark Knight Trilogy is its own timeline. Lego Batman is a comedy spin-off — watch anytime after the Burton films.",
            entries = listOf(
                e("bat_66","Batman: The Movie (1966)",MediaType.MOVIE,1966,1,"105 min","Adam West — camp classic."),
                e("bat_89","Batman (1989)",MediaType.MOVIE,1989,2,"126 min","Tim Burton; Michael Keaton."),
                e("bat_returns","Batman Returns",MediaType.MOVIE,1992,3,"126 min","Penguin & Catwoman."),
                e("bat_forever","Batman Forever",MediaType.MOVIE,1995,4,"121 min","Val Kilmer; Two-Face & Riddler."),
                e("bat_robin","Batman & Robin",MediaType.MOVIE,1997,5,"125 min","George Clooney; Mr. Freeze."),
                e("bat_begins","Batman Begins",MediaType.MOVIE,2005,6,"140 min","Nolan trilogy begins."),
                e("bat_tdk","The Dark Knight",MediaType.MOVIE,2008,7,"152 min","Joker (Ledger) — all-time great."),
                e("bat_tdkR","The Dark Knight Rises",MediaType.MOVIE,2012,8,"164 min","Bane; Nolan trilogy ends."),
                e("bat_vsuperman","Batman v Superman: Dawn of Justice",MediaType.MOVIE,2016,9,"151 min (Ultimate 183)","Affleck's Batman meets Superman."),
                e("bat_lego","The Lego Batman Movie",MediaType.ANIMATION,2017,10,"104 min","Comedy spin-off."),
                e("bat_justice","Justice League (Snyder Cut)",MediaType.MOVIE,2021,11,"242 min","The 4-hour Snyder Cut."),
                e("bat_thebatman","The Batman",MediaType.MOVIE,2022,12,"176 min","Pattinson's detective Batman - separate timeline."),
                e("bat_serial43","Batman (1943 Serial)",MediaType.SERIES,1943,13,"15 chapters","First live-action Batman."),
                e("bat_serial49","Batman and Robin (1949 Serial)",MediaType.SERIES,1949,14,"15 chapters","Second Columbia serial."),
                e("bat66_series","Batman (1966 TV Series)",MediaType.SERIES,1966,15,"120 episodes","Adam West and Burt Ward."),
                e("bat_animated_movies","Batman: The Killing Joke & Long Halloween",MediaType.ANIMATION,2016,16,"Animated films","Mature animated adaptations."),
                e("bat_arkham_games","Batman: Arkham (Games)",MediaType.GAME,2009,17,"4 games","Asylum, City, Origins, Knight."),
                e("bat_part2","The Batman Part II",MediaType.MOVIE,2027,18,"Upcoming","Reeves' sequel.")
            )
        ),

        // ---------------- SPIDER-MAN (ALL ERAS) ----------------
        Franchise(
            id = "spiderman_all",
            name = "Spider-Man (All Eras)",
            tagline = "Raimi, Webb, MCU & Spider-Verse",
            description = "Every live-action Spider-Man in release order, plus the animated Spider-Verse films and cartoons.",
            colorHex = 0xFFC62828,
            emoji = "🕷️",
            tip = "Chronological tip: Each era is its own universe — Raimi (2002–07), Webb (2012–14), MCU Holland (2017+) and Miles Morales (animated) run in parallel. No Way Home connects them!",
            entries = listOf(
                e("sm_raimi1","Spider-Man (2002)",MediaType.MOVIE,2002,1,"121 min","Sam Raimi; Tobey Maguire."),
                e("sm_raimi2","Spider-Man 2",MediaType.MOVIE,2004,2,"127 min","Doctor Octopus — often ranked best."),
                e("sm_raimi3","Spider-Man 3",MediaType.MOVIE,2007,3,"139 min","Venom & Sandman."),
                e("sm_tas","Spider-Man: The Animated Series",MediaType.CARTOON,1994,4,"65 episodes (1994–98)","90s cartoon classic."),
                e("sm_webb1","The Amazing Spider-Man (2012)",MediaType.MOVIE,2012,5,"136 min","Marc Webb; Andrew Garfield."),
                e("sm_webb2","The Amazing Spider-Man 2",MediaType.MOVIE,2014,6,"142 min"),
                e("sm_mcu1","Spider-Man: Homecoming",MediaType.MOVIE,2017,7,"133 min","Tom Holland joins the MCU."),
                e("sm_verse1","Spider-Man: Into the Spider-Verse",MediaType.ANIMATION,2019,8,"117 min","Miles Morales — Oscar winner."),
                e("sm_ffh","Spider-Man: Far From Home",MediaType.MOVIE,2019,9,"129 min"),
                e("sm_nwh","Spider-Man: No Way Home",MediaType.MOVIE,2021,10,"148 min","All three Spider-Men together."),
                e("sm_verse2","Spider-Man: Across the Spider-Verse",MediaType.ANIMATION,2023,11,"140 min","Multiverse saga pt. 1."),
                e("sm_atsv3","Spider-Man: Beyond the Spider-Verse",MediaType.ANIMATION,2027,12,"Upcoming","Finale of the Miles trilogy."),
                e("sm_brandnew","Spider-Man: Brand New Day",MediaType.MOVIE,2026,13,"Upcoming","Next MCU Spider-Man film."),
                e("sm_spectacular","The Spectacular Spider-Man",MediaType.CARTOON,2008,14,"26 episodes","Critically acclaimed animated series."),
                e("sm_newanimated","Spider-Man: The New Animated Series",MediaType.CARTOON,2003,15,"13 episodes","CGI series continuing the 2002 film."),
                e("sm_ultimate_comics","Ultimate Spider-Man (Comics)",MediaType.COMIC,2000,16,"Ongoing runs","Bendis' Ultimate and Miles Morales runs."),
                e("sm_insomniac","Marvel's Spider-Man (Games)",MediaType.GAME,2018,17,"3 games","2018 → Miles Morales → Spider-Man 2."),
                e("sm_shattered","Spider-Man: Shattered Dimensions & Edge of Time",MediaType.GAME,2010,18,"2 games","Multiverse action games.")
            )
        ),

        // ---------------- THE WITCHER ----------------
        Franchise(
            id = "witcher",
            name = "The Witcher",
            tagline = "Books, games & series order",
            description = "Sapkowski's saga in reading order — and where the games and Netflix series fit.",
            colorHex = 0xFF4A148C,
            emoji = "⚔️",
            tip = "Chronological tip: Read the books in this order (short-story collections first). The Netflix series loosely adapts them; the games continue AFTER the books' ending.",
            entries = listOf(
                e("witch_lastwish","The Last Wish (1993)",MediaType.BOOK,1993,1,"283 pages","Short stories 1 — Geralt meets Ciri/Yennefer."),
                e("witch_sword","Sword of Destiny (1992)",MediaType.BOOK,1992,2,"384 pages","Short stories 2 (written before Last Wish, read after)."),
                e("witch_blood","Blood of Elves (1994)",MediaType.BOOK,1994,3,"320 pages","Saga 1 — Ciri under Geralt's training."),
                e("witch_time","Time of Contempt (1995)",MediaType.BOOK,1995,4,"320 pages"),
                e("witch_baptism","Baptism of Fire (1996)",MediaType.BOOK,1996,5,"360 pages"),
                e("witch_swallow","The Tower of the Swallow (1997)",MediaType.BOOK,1997,6,"412 pages"),
                e("witch_lady","The Lady of the Lake (1999)",MediaType.BOOK,1999,7,"531 pages","Saga finale — the books end."),
                e("witch_season","Season of Storms (2013)",MediaType.BOOK,2013,8,"404 pages","Interquel set during saga."),
                e("witch_series","The Witcher (Netflix Series)",MediaType.SERIES,2019,9,"3 seasons so far","Loose adaptation of the books."),
                e("witch_game1","The Witcher (2007 Game)",MediaType.GAME,2007,10,"Game","Continues after the books."),
                e("witch_game2","The Witcher 2: Assassins of Kings",MediaType.GAME,2011,11,"Game"),
                e("witch_game3","The Witcher 3: Wild Hunt",MediaType.GAME,2015,12,"Game","Most famous entry - Blood and Wine DLC last."),
                e("witch_nightmare","The Witcher: Nightmare of the Wolf",MediaType.ANIMATION,2021,13,"83 min","Animated prequel film (Vesemir)."),
                e("witch_bloodorigin","The Witcher: Blood Origin",MediaType.SERIES,2022,0.5,"4 episodes","1200 years before Geralt - the first Witcher."),
                e("witch_sirens","The Witcher: Sirens of the Deep",MediaType.ANIMATION,2025,13.5,"91 min","Animated film between books 1 and 2."),
                e("witch_comics","The Witcher (Dark Horse Comics)",MediaType.COMIC,2014,14,"Graphic novels","House of Glass, Fox Children, Curse of Crows."),
                e("witch_gwent","Gwent & Thronebreaker (Games)",MediaType.GAME,2018,15,"Card games","Standalone card game and RPG."),
                e("witch4","The Witcher IV",MediaType.GAME,2027,16,"Upcoming","Ciri's new saga.")
            )
        ),

        // ---------------- KING KONG / GODZILLA ----------------
        Franchise(
            id = "kaiju",
            name = "Godzilla & King Kong (Monsterverse)",
            tagline = "Kong, Godzilla & the Titans",
            description = "Legendary's MonsterVerse in release order — plus Toho's original classics.",
            colorHex = 0xFF006064,
            emoji = "🦍",
            tip = "Chronological tip: Skull Island (1973) is set decades before Godzilla (2014). Godzilla: King of the Monsters leads into Godzilla vs. Kong; The New Empire continues that story.",
            entries = listOf(
                e("kaiju_1954","Godzilla (1954)",MediaType.MOVIE,1954,1,"96 min","Toho's original — Godzilla awakens."),
                e("kaiju_kong33","King Kong (1933)",MediaType.MOVIE,1933,2,"100 min","The original King Kong."),
                e("kaiju_skull","Kong: Skull Island",MediaType.MOVIE,2017,3,"118 min","1973 — sets up the MonsterVerse."),
                e("kaiju_g14","Godzilla (2014)",MediaType.MOVIE,2014,4,"123 min","Legendary's Godzilla returns."),
                e("kaiju_kotm","Godzilla: King of the Monsters",MediaType.MOVIE,2019,5,"132 min","Ghidorah, Mothra, Rodan."),
                e("kaiju_vskong","Godzilla vs. Kong",MediaType.MOVIE,2021,6,"113 min","The big crossover."),
                e("kaiju_newempire","Godzilla x Kong: The New Empire",MediaType.MOVIE,2024,7,"115 min","They team up against the Skar King."),
                e("kaiju_minusone","Godzilla Minus One",MediaType.MOVIE,2023,8,"124 min","Standalone Toho film — 1945 Japan."),
                e("kaiju_son","Monarch: Legacy of Monsters",MediaType.SERIES,2023,9,"2 seasons","Series bridging the films (spans 1950s-2010s)."),
                e("kaiju_1956","Godzilla, King of the Monsters! (1956)",MediaType.MOVIE,1956,9.5,"80 min","American re-edit of the 1954 film."),
                e("kaiju_mothra","Mothra (1961)",MediaType.MOVIE,1961,9.6,"101 min","Toho's kaiju classic."),
                e("kaiju_kvsg","King Kong vs. Godzilla (1962)",MediaType.MOVIE,1962,9.7,"97 min","The original crossover."),
                e("kaiju_98","Godzilla (1998)",MediaType.MOVIE,1998,9.8,"139 min","Roland Emmerich's divisive remake."),
                e("kaiju_shin","Shin Godzilla (2016)",MediaType.MOVIE,2016,9.9,"120 min","Hideaki Anno's acclaimed reboot."),
                e("kaiju_anime","Godzilla Anime Trilogy",MediaType.ANIMATION,2017,10,"3 films","Planet of the Monsters, City on the Edge of Battle, The Planet Eater."),
                e("kaiju_singular","Godzilla Singular Point",MediaType.CARTOON,2021,10.5,"13 episodes","Anime series."),
                e("kaiju_skullseries","Skull Island (Animated Series)",MediaType.CARTOON,2023,10.6,"8 episodes","Netflix anime spin-off."),
                e("kaiju_games","Godzilla (Games)",MediaType.GAME,2014,11,"Multiple titles","Godzilla, Godzilla 2, Godzilla: Battle Line.")
            )
        ),

        // ---------------- DRAGON BALL ----------------
        Franchise(
            id = "dragonball",
            name = "Dragon Ball",
            tagline = "Anime series & movies in order",
            description = "Goku's journey from kid martial artist to fighting gods — Dragon Ball, Z, Daima, Super, and key films.",
            colorHex = 0xFFFF6D00,
            emoji = "🐉",
            tip = "Chronological tip: Watch Dragon Ball → Dragon Ball Z (or Kai) → Dragon Ball Daima (between Z & Super) → Battle of Gods / Resurrection 'F' → Dragon Ball Super → Broly → Super Hero. GT is an alternate timeline.",
            entries = listOf(
                e("db_orig","Dragon Ball",MediaType.CARTOON,1986,1,"153 episodes","Young Goku meets Bulma and hunts the Dragon Balls."),
                e("db_z","Dragon Ball Z",MediaType.CARTOON,1989,2,"291 episodes (or Kai 167)","Saiyans, Frieza, Cell, and Majin Buu."),
                e("db_daima","Dragon Ball Daima",MediaType.CARTOON,2024,3,"20 episodes","Set shortly after the Majin Buu saga."),
                e("db_bog","Dragon Ball Z: Battle of Gods",MediaType.ANIMATION,2013,4,"85 min","Beerus, God of Destruction, arrives."),
                e("db_rf","Dragon Ball Z: Resurrection 'F'",MediaType.ANIMATION,2015,5,"93 min","Frieza returns with Golden form."),
                e("db_super","Dragon Ball Super",MediaType.CARTOON,2015,6,"131 episodes","Universe 6, Goku Black, Tournament of Power."),
                e("db_broly","Dragon Ball Super: Broly",MediaType.ANIMATION,2018,7,"100 min","Canon Broly origin and Gogeta."),
                e("db_superhero","Dragon Ball Super: Super Hero",MediaType.ANIMATION,2022,8,"100 min","Gohan & Piccolo vs the Red Ribbon Army."),
                e("db_gt","Dragon Ball GT",MediaType.CARTOON,1996,9,"64 episodes","Alternate timeline sequel to DBZ."),
                e("db_kai","Dragon Ball Z: Kai",MediaType.CARTOON,2009,9.5,"167 episodes","Recut Z without filler."),
                e("db_manga","Dragon Ball (Manga)",MediaType.COMIC,1984,0.5,"519 chapters","Toriyama's original manga."),
                e("db_super_manga","Dragon Ball Super (Manga)",MediaType.COMIC,2015,10,"Ongoing","Continues past the anime - Moro and Granolah arcs."),
                e("db_movies_z","Dragon Ball Z Movies (1989-1995)",MediaType.ANIMATION,1989,10.5,"15 films","Dead Zone through Wrath of the Dragon, incl. Broly trilogy."),
                e("db_movies_orig","Dragon Ball Movies (1986-1996)",MediaType.ANIMATION,1986,10.6,"4 films","Curse of the Blood Rubies through Path to Power."),
                e("db_kakarot","Dragon Ball Z: Kakarot (Game)",MediaType.GAME,2020,11,"Action RPG","Retells Z with side stories."),
                e("db_fighterz","Dragon Ball FighterZ (Game)",MediaType.GAME,2018,12,"Fighting game","Arc System Works 3v3 fighter."),
                e("db_sparking","Dragon Ball: Sparking! Zero (Game)",MediaType.GAME,2024,13,"Fighting game","Budokai Tenkaichi successor.")
            )
        ),

        // ---------------- STUDIO GHIBLI ----------------
        Franchise(
            id = "ghibli",
            name = "Studio Ghibli",
            tagline = "Essential animated films in release order",
            description = "Hayao Miyazaki and Isao Takahata's masterpieces — standalone worlds best enjoyed in release order.",
            colorHex = 0xFF2E7D32,
            emoji = "🌿",
            tip = "Watch order tip: Each film is standalone (except Whisper of the Heart → The Cat Returns). Release order lets you see Ghibli's artistry evolve.",
            entries = listOf(
                e("gh_nausicaa","Nausicaä of the Valley of the Wind",MediaType.ANIMATION,1984,1,"117 min","Pre-Ghibli Miyazaki sci-fi fantasy."),
                e("gh_laputa","Castle in the Sky",MediaType.ANIMATION,1986,2,"125 min","First official Studio Ghibli film."),
                e("gh_totoro","My Neighbor Totoro",MediaType.ANIMATION,1988,3,"86 min","Satsuki, Mei, and the forest spirit."),
                e("gh_fireflies","Grave of the Fireflies",MediaType.ANIMATION,1988,4,"89 min","Takahata's heartbreaking WWII drama."),
                e("gh_kiki","Kiki's Delivery Service",MediaType.ANIMATION,1989,5,"103 min","A young witch starts a flying courier business."),
                e("gh_porco","Porco Rosso",MediaType.ANIMATION,1992,6,"94 min","An Italian WWI ace turned into a pig."),
                e("gh_whisper","Whisper of the Heart",MediaType.ANIMATION,1995,7,"111 min","Shizuku discovers writing and Baron."),
                e("gh_mononoke","Princess Mononoke",MediaType.ANIMATION,1997,8,"134 min","Humans vs forest gods in feudal Japan."),
                e("gh_spirited","Spirited Away",MediaType.ANIMATION,2001,9,"125 min","Oscar winner — Chihiro in the spirit bathhouse."),
                e("gh_cat","The Cat Returns",MediaType.ANIMATION,2002,10,"75 min","Spin-off featuring Baron from Whisper of the Heart."),
                e("gh_howl","Howl's Moving Castle",MediaType.ANIMATION,2004,11,"119 min","Sophie, Calcifer, and wizard Howl."),
                e("gh_ponyo","Ponyo",MediaType.ANIMATION,2008,12,"101 min","A goldfish princess wants to be human."),
                e("gh_wind","The Wind Rises",MediaType.ANIMATION,2013,13,"126 min","Aircraft designer Jiro Horikoshi."),
                e("gh_boyheron","The Boy and the Heron",MediaType.ANIMATION,2023,14,"124 min","Oscar winner - Miyazaki's grand return."),
                e("gh_cagliostro","The Castle of Cagliostro",MediaType.ANIMATION,1979,0.5,"100 min","Miyazaki's pre-Ghibli Lupin film."),
                e("gh_ocean","Ocean Waves",MediaType.ANIMATION,1993,15,"72 min","Takahata-produced TV film."),
                e("gh_pom_poko","Pom Poko",MediaType.ANIMATION,1994,16,"119 min","Tanuki vs. suburban development."),
                e("gh_yamadas","My Neighbors the Yamadas",MediaType.ANIMATION,1999,17,"104 min","Comic-strip family life."),
                e("gh_earthsea","Tales from Earthsea",MediaType.ANIMATION,2006,18,"115 min","Goro Miyazaki's Le Guin adaptation."),
                e("gh_arrietty","The Secret World of Arrietty",MediaType.ANIMATION,2010,19,"94 min","Borrowers in a suburban house."),
                e("gh_poppy","From Up on Poppy Hill",MediaType.ANIMATION,2011,20,"91 min","1963 Yokohama school romance."),
                e("gh_kaguya","The Tale of the Princess Kaguya",MediaType.ANIMATION,2013,21,"137 min","Takahata's bamboo-cutter masterpiece."),
                e("gh_marnie","When Marnie Was There",MediaType.ANIMATION,2014,22,"103 min","Hiromasa Yonebayashi's seaside mystery."),
                e("gh_redturtle","The Red Turtle",MediaType.ANIMATION,2016,23,"80 min","Studio Ghibli / Wild Bunch co-production."),
                e("gh_earwig","Earwig and the Witch",MediaType.ANIMATION,2020,24,"82 min","First Ghibli 3D CG film.")
            )
        ),

        // ---------------- PERCY JACKSON ----------------
        Franchise(
            id = "percyjackson",
            name = "Percy Jackson & Camp Half-Blood",
            tagline = "Books, Disney+ series & films",
            description = "Rick Riordan's Greek mythology saga — start with the original 5 books, then Heroes of Olympus.",
            colorHex = 0xFF0288D1,
            emoji = "🔱",
            tip = "Chronological tip: Read Percy Jackson & the Olympians (books 1–5) first, then The Heroes of Olympus, then The Trials of Apollo. The Disney+ series adapts one book per season.",
            entries = listOf(
                e("pj_b1","The Lightning Thief",MediaType.BOOK,2005,1,"377 pages","Book 1 — Percy discovers he is Poseidon's son."),
                e("pj_b2","The Sea of Monsters",MediaType.BOOK,2006,2,"279 pages","Book 2 — Quest for the Golden Fleece."),
                e("pj_b3","The Titan's Curse",MediaType.BOOK,2007,3,"312 pages","Book 3 — Artemis and Annabeth are captured."),
                e("pj_b4","The Battle of the Labyrinth",MediaType.BOOK,2008,4,"361 pages","Book 4 — Inside Daedalus' maze."),
                e("pj_b5","The Last Olympian",MediaType.BOOK,2009,5,"381 pages","Book 5 — The Battle of Manhattan."),
                e("pj_hoo1","The Lost Hero",MediaType.BOOK,2010,6,"557 pages","Heroes of Olympus Book 1 — Roman camp introduced."),
                e("pj_hoo2","The Son of Neptune",MediaType.BOOK,2011,7,"521 pages","Heroes of Olympus Book 2 — Percy at Camp Jupiter."),
                e("pj_series","Percy Jackson and the Olympians (Series)",MediaType.SERIES,2023,8,"Disney+ Series","Faithful TV adaptation of the original books."),
                e("pj_f1","Percy Jackson & the Olympians: The Lightning Thief",MediaType.MOVIE,2010,9,"118 min","2010 film adaptation."),
                e("pj_hoo3","The Mark of Athena",MediaType.BOOK,2012,10,"586 pages","Heroes of Olympus Book 3."),
                e("pj_hoo4","The House of Hades",MediaType.BOOK,2013,11,"597 pages","Heroes of Olympus Book 4."),
                e("pj_hoo5","The Blood of Olympus",MediaType.BOOK,2014,12,"516 pages","Heroes of Olympus finale."),
                e("pj_f2","Percy Jackson: Sea of Monsters (Film)",MediaType.MOVIE,2013,13,"106 min","2013 film sequel."),
                e("pj_kane1","The Red Pyramid",MediaType.BOOK,2010,14,"516 pages","The Kane Chronicles - Egyptian myth."),
                e("pj_kane2","The Throne of Fire",MediaType.BOOK,2011,15,"452 pages","Kane Chronicles Book 2."),
                e("pj_kane3","The Serpent's Shadow",MediaType.BOOK,2012,16,"406 pages","Kane Chronicles finale."),
                e("pj_apollo1","The Hidden Oracle",MediaType.BOOK,2016,17,"376 pages","The Trials of Apollo Book 1."),
                e("pj_apollo2","The Dark Prophecy",MediaType.BOOK,2017,18,"414 pages","Trials of Apollo Book 2."),
                e("pj_apollo3","The Burning Maze",MediaType.BOOK,2018,19,"405 pages","Trials of Apollo Book 3."),
                e("pj_apollo4","The Tyrant's Tomb",MediaType.BOOK,2019,20,"448 pages","Trials of Apollo Book 4."),
                e("pj_apollo5","The Tower of Nero",MediaType.BOOK,2020,21,"434 pages","Trials of Apollo finale."),
                e("pj_chalice","The Chalice of the Gods",MediaType.BOOK,2023,22,"272 pages","Percy's senior year quest."),
                e("pj_wrath","Wrath of the Triple Goddess",MediaType.BOOK,2024,23,"304 pages","Percy's second senior-year quest."),
                e("pj_magnus1","Magnus Chase: The Sword of Summer",MediaType.BOOK,2015,24,"512 pages","Norse mythology spin-off."),
                e("pj_series_s2","Percy Jackson and the Olympians (Season 2+)",MediaType.SERIES,2025,25,"Ongoing","Sea of Monsters season and beyond.")
            )
        ),

        // ---------------- THE MATRIX ----------------
        Franchise(
            id = "matrix",
            name = "The Matrix",
            tagline = "Films & The Animatrix",
            description = "Take the red pill — Neo's story across all four films plus the essential animated anthology.",
            colorHex = 0xFF00C853,
            emoji = "🕶️",
            tip = "Chronological tip: Watch The Animatrix between The Matrix (1999) and Reloaded — 'Final Flight of the Osiris' leads directly into Reloaded.",
            entries = listOf(
                e("mtx_1","The Matrix",MediaType.MOVIE,1999,1,"136 min","Thomas Anderson wakes up to the real world."),
                e("mtx_anim","The Animatrix",MediaType.ANIMATION,2003,2,"100 min","9 animated shorts covering the machine war & Osiris."),
                e("mtx_2","The Matrix Reloaded",MediaType.MOVIE,2003,3,"138 min","Zion prepares; Neo meets the Architect."),
                e("mtx_3","The Matrix Revolutions",MediaType.MOVIE,2003,4,"129 min","The final stand against Smith and the machines."),
                e("mtx_4","The Matrix Resurrections",MediaType.MOVIE,2021,5,"148 min","Neo returns to the Matrix decades later."),
                e("mtx_comics","The Matrix Comics",MediaType.COMIC,1999,5.5,"2 volumes","Short stories from the Wachowskis' collaborators."),
                e("mtx_enter","Enter the Matrix (Game)",MediaType.GAME,2003,5.6,"Action game","Niobe and Ghost's side of Reloaded."),
                e("mtx_pathneo","The Matrix: Path of Neo (Game)",MediaType.GAME,2005,5.7,"Action game","Retells the trilogy as Neo."),
                e("mtx_5","The Matrix 5",MediaType.MOVIE,2027,6,"Upcoming","New film with Drew Goddard directing.")
            )
        ),

        // ---------------- ALIEN & PREDATOR ----------------
        Franchise(
            id = "alien",
            name = "Alien & Predator",
            tagline = "Sci-fi horror saga in order",
            description = "From Prometheus and Prey to Alien: Romulus — watch in release order or pure sci-fi timeline order.",
            colorHex = 0xFF33691E,
            emoji = "👾",
            tip = "Chronological tip: Prometheus (2093) → Alien: Covenant (2104) → Alien (2122) → Alien: Romulus (2142) → Aliens (2179) → Alien 3 → Resurrection. Prey (1719) is the earliest Predator film.",
            entries = listOf(
                e("al_prey","Prey",MediaType.MOVIE,2022,1,"100 min","1719 — Comanche warrior Naru faces a Predator."),
                e("al_pred1","Predator",MediaType.MOVIE,1987,2,"107 min","1987 — Dutch's team hunted in the jungle."),
                e("al_prom","Prometheus",MediaType.MOVIE,2012,3,"124 min","2093 — The Engineers and the black goo."),
                e("al_cov","Alien: Covenant",MediaType.MOVIE,2017,4,"122 min","2104 — David's experiments on Planet 4."),
                e("al_1","Alien",MediaType.MOVIE,1979,5,"117 min","2122 — The Nostromo answers a distress call."),
                e("al_romulus","Alien: Romulus",MediaType.MOVIE,2024,6,"119 min","2142 — Set directly between Alien and Aliens."),
                e("al_2","Aliens",MediaType.MOVIE,1986,7,"137 min","2179 — Ripley returns to LV-426 with Colonial Marines."),
                e("al_3","Alien 3",MediaType.MOVIE,1992,8,"114 min","2179 — Prison planet Fiorina 161."),
                e("al_4","Alien Resurrection",MediaType.MOVIE,1997,9,"109 min","2381 - Ripley cloned 200 years later."),
                e("al_pred2","Predator 2",MediaType.MOVIE,1990,9.5,"108 min","1997 Los Angeles - City Hunter."),
                e("al_avp","Alien vs. Predator",MediaType.MOVIE,2004,9.6,"101 min","2004 Antarctica - pyramid discovered."),
                e("al_avp2","Aliens vs. Predator: Requiem",MediaType.MOVIE,2007,9.7,"94 min","2004 small-town sequel."),
                e("al_predators","Predators",MediaType.MOVIE,2010,9.8,"107 min","Game reserve planet."),
                e("al_thepredator","The Predator",MediaType.MOVIE,2018,9.9,"107 min","Shane Black's sequel."),
                e("al_earth","Alien: Earth",MediaType.SERIES,2025,9.95,"8 episodes","FX series set two years before Alien."),
                e("al_comics","Aliens & Predator (Comics)",MediaType.COMIC,1988,10,"Dark Horse runs","Expanded universe stories."),
                e("al_isolation","Alien: Isolation (Game)",MediaType.GAME,2014,7.5,"Survival horror","Amanda Ripley, 15 years after Alien."),
                e("al_fireteam","Aliens: Fireteam Elite (Game)",MediaType.GAME,2021,10.5,"Co-op shooter")
            )
        ),

        // ---------------- MISSION: IMPOSSIBLE ----------------
        Franchise(
            id = "missionimpossible",
            name = "Mission: Impossible",
            tagline = "All 8 Ethan Hunt films",
            description = "From the 1996 spy thriller to The Final Reckoning — every IMF mission in order.",
            colorHex = 0xFFD84315,
            emoji = "💣",
            tip = "Chronological tip: Release order IS chronological order. Rogue Nation → Fallout → Dead Reckoning → The Final Reckoning form a tightly linked multi-film arc.",
            entries = listOf(
                e("mi_1","Mission: Impossible",MediaType.MOVIE,1996,1,"110 min","Ethan Hunt is framed for a mole hunt."),
                e("mi_2","Mission: Impossible 2",MediaType.MOVIE,2000,2,"123 min","Chimera virus in Sydney."),
                e("mi_3","Mission: Impossible III",MediaType.MOVIE,2006,3,"126 min","Owen Davian and the Rabbit's Foot."),
                e("mi_4","Mission: Impossible – Ghost Protocol",MediaType.MOVIE,2011,4,"132 min","Burj Khalifa climb; IMF disavowed."),
                e("mi_5","Mission: Impossible – Rogue Nation",MediaType.MOVIE,2015,5,"131 min","The Syndicate and Ilsa Faust."),
                e("mi_6","Mission: Impossible – Fallout",MediaType.MOVIE,2018,6,"147 min","Solomon Lane and the Apostles."),
                e("mi_7","Mission: Impossible – Dead Reckoning Part One",MediaType.MOVIE,2023,7,"163 min","The Entity AI and the cruciform key."),
                e("mi_8","Mission: Impossible - The Final Reckoning",MediaType.MOVIE,2025,8,"169 min","Ethan's final mission against the Entity."),
                e("mi_tv66","Mission: Impossible (1966 TV Series)",MediaType.SERIES,1966,0.5,"171 episodes","The original IMF team."),
                e("mi_tv88","Mission: Impossible (1988 TV Series)",MediaType.SERIES,1988,0.6,"35 episodes","Revival series."),
                e("mi_games","Mission: Impossible (Games)",MediaType.GAME,1998,9,"Multiple titles","N64, Operation Surma, Dead Reckoning VR.")
            )
        ),

        // ---------------- INDIANA JONES ----------------
        Franchise(
            id = "indianajones",
            name = "Indiana Jones",
            tagline = "All 5 adventure films",
            description = "Archaeology, Nazis, and ancient relics — note that Temple of Doom is actually a prequel to Raiders!",
            colorHex = 0xFF8D6E63,
            emoji = "🤠",
            tip = "Chronological tip: Temple of Doom (1935) happens ONE YEAR BEFORE Raiders of the Lost Ark (1936). The rest follow in release order.",
            entries = listOf(
                e("ij_2","Indiana Jones and the Temple of Doom",MediaType.MOVIE,1984,1,"118 min","1935 — Chronologically FIRST; Sankara Stones in India."),
                e("ij_1","Raiders of the Lost Ark",MediaType.MOVIE,1981,2,"115 min","1936 — The Ark of the Covenant."),
                e("ij_3","Indiana Jones and the Last Crusade",MediaType.MOVIE,1989,3,"127 min","1938 — Indy & Henry Jones Sr. hunt the Holy Grail."),
                e("ij_4","Indiana Jones and the Kingdom of the Crystal Skull",MediaType.MOVIE,2008,4,"122 min","1957 — Cold War & Akator."),
                e("ij_5","Indiana Jones and the Dial of Destiny",MediaType.MOVIE,2023,5,"154 min","1969 - Archimedes' Antikythera dial."),
                e("ij_young","The Young Indiana Jones Chronicles",MediaType.SERIES,1992,0.5,"44 episodes","Indy's youth, 1908-1920."),
                e("ij_fate","Indiana Jones and the Fate of Atlantis (Game)",MediaType.GAME,1992,6,"Point-and-click","LucasArts classic adventure."),
                e("ij_greatcircle","Indiana Jones and the Great Circle (Game)",MediaType.GAME,2024,7,"Action adventure","Set between Raiders and Last Crusade."),
                e("ij_novels","Indiana Jones (Novels & Comics)",MediaType.BOOK,1991,8,"Expanded universe","Bantam novels and Dark Horse comics.")
            )
        ),

        // ---------------- ATTACK ON TITAN ----------------
        Franchise(
            id = "aot",
            name = "Attack on Titan",
            tagline = "Complete anime & OVA watch order",
            description = "Humanity behind the Walls — every season, OVA, and final special in the exact order to watch.",
            colorHex = 0xFF5D4037,
            emoji = "⚔️",
            tip = "Watch order tip: Watch 'No Regrets' (Levi's backstory) after Season 1, and 'Lost Girls' after Season 2 for zero spoilers.",
            entries = listOf(
                e("aot_s1","Attack on Titan — Season 1",MediaType.CARTOON,2013,1,"25 episodes","Fall of Shiganshina; Eren joins the Survey Corps."),
                e("aot_ova_levi","Attack on Titan: No Regrets (OVA)",MediaType.ANIMATION,2014,2,"2 episodes","Captain Levi's underground origin."),
                e("aot_s2","Attack on Titan — Season 2",MediaType.CARTOON,2017,3,"12 episodes","Titans inside Wall Rose; identity reveals."),
                e("aot_s3p1","Attack on Titan — Season 3 Part 1",MediaType.CARTOON,2018,4,"12 episodes","Royal government conspiracy; Kenny."),
                e("aot_s3p2","Attack on Titan — Season 3 Part 2",MediaType.CARTOON,2019,5,"10 episodes","Return to Shiganshina and the basement truth."),
                e("aot_s4p1","Attack on Titan — The Final Season Part 1",MediaType.CARTOON,2020,6,"16 episodes","Marley arc; 4-year time skip."),
                e("aot_s4p2","Attack on Titan — The Final Season Part 2",MediaType.CARTOON,2022,7,"12 episodes","The Rumbling begins."),
                e("aot_s4p3","Attack on Titan - The Final Chapters",MediaType.ANIMATION,2023,8,"2 specials (145 min)","The epic conclusion to Eren's story."),
                e("aot_manga","Attack on Titan (Manga)",MediaType.COMIC,2009,0.5,"139 chapters","Hajime Isayama's original manga."),
                e("aot_lostgirls","Attack on Titan: Lost Girls (OVA)",MediaType.ANIMATION,2017,3.5,"3 episodes","Annie and Mikasa side stories."),
                e("aot_junior","Attack on Titan: Junior High",MediaType.CARTOON,2015,9,"12 episodes","Comedy spin-off."),
                e("aot_chronicle","Attack on Titan: Chronicle",MediaType.ANIMATION,2020,9.5,"122 min","Recap film of seasons 1-3."),
                e("aot_lastattack","Attack on Titan: The Last Attack",MediaType.ANIMATION,2024,9.6,"145 min","Theatrical cut of the finale."),
                e("aot_games","Attack on Titan (Games)",MediaType.GAME,2016,10,"2 games","A.O.T.: Wings of Freedom and A.O.T. 2."),
                e("aot_beforefall","Before the Fall (Novel)",MediaType.BOOK,2011,0.4,"Novel series","Prequel about early ODM gear.")
            )
        ),

        // ---------------- THE BOYS ----------------
        Franchise(
            id = "theboys",
            name = "The Boys",
            tagline = "Series, Gen V, Diabolical & comics",
            description = "Vought's corrupt superheroes — how The Boys, Gen V, and Diabolical interlock.",
            colorHex = 0xFFB71C1C,
            emoji = "⚡",
            tip = "Chronological tip: Watch Gen V Season 1 right between The Boys Season 3 and Season 4 — its finale ties directly into Season 4!",
            entries = listOf(
                e("boys_comic","The Boys (Comic Series)",MediaType.COMIC,2006,1,"72 issues (2006–12)","Garth Ennis' original comic."),
                e("boys_s1","The Boys — Season 1",MediaType.SERIES,2019,2,"8 episodes","Hughie joins Butcher against The Seven."),
                e("boys_s2","The Boys — Season 2",MediaType.SERIES,2020,3,"8 episodes","Stormfront joins Vought."),
                e("boys_diab","The Boys Presents: Diabolical",MediaType.ANIMATION,2022,4,"8 animated shorts","Episodes 6–8 are canon (Homelander origin)."),
                e("boys_s3","The Boys — Season 3",MediaType.SERIES,2022,5,"8 episodes","Soldier Boy and Temp V."),
                e("boys_genv","Gen V — Season 1",MediaType.SERIES,2023,6,"8 episodes","Godolkin University — watch before Season 4!"),
                e("boys_s4","The Boys - Season 4",MediaType.SERIES,2024,7,"8 episodes","Homelander consolidates power."),
                e("boys_genv2","Gen V - Season 2",MediaType.SERIES,2025,8,"8 episodes","Godolkin returns."),
                e("boys_s5","The Boys - Season 5",MediaType.SERIES,2026,9,"Final season","The series finale."),
                e("boys_dearbecky","The Boys: Dear Becky (Comic)",MediaType.COMIC,2020,10,"8 issues","Comic epilogue set 12 years later."),
                e("boys_vought","Vought Rising",MediaType.SERIES,2027,11,"Upcoming","Prequel series - Soldier Boy and Stormfront in the 1950s.")
            )
        ),

        // ---------------- GAME OF THRONES ----------------
        Franchise(
            id = "got",
            name = "Game of Thrones / Westeros",
            tagline = "Books & HBO series in timeline order",
            description = "George R.R. Martin's Westeros — House of the Dragon, A Song of Ice and Fire novels, and Game of Thrones.",
            colorHex = 0xFF37474F,
            emoji = "👑",
            tip = "Chronological tip: House of the Dragon is set ~172 years before Game of Thrones. Read the 5 main novels in publication order (A Game of Thrones → A Dance with Dragons).",
            entries = listOf(
                e("got_fireblood","Fire & Blood",MediaType.BOOK,2018,1,"736 pages","Targaryen history — source for House of the Dragon."),
                e("got_hotd","House of the Dragon",MediaType.SERIES,2022,2,"2 seasons so far","The Dance of the Dragons (~172 years before GoT)."),
                e("got_b1","A Game of Thrones",MediaType.BOOK,1996,3,"694 pages","Book 1 — Ned Stark goes to King's Landing."),
                e("got_b2","A Clash of Kings",MediaType.BOOK,1998,4,"768 pages","Book 2 — War of the Five Kings."),
                e("got_b3","A Storm of Swords",MediaType.BOOK,2000,5,"973 pages","Book 3 — The Red Wedding & the Wall."),
                e("got_b4","A Feast for Crows",MediaType.BOOK,2005,6,"753 pages","Book 4 — King's Landing, Dorne & Iron Islands."),
                e("got_b5","A Dance with Dragons",MediaType.BOOK,2011,7,"1056 pages","Book 5 — The North & Essos."),
                e("got_tv","Game of Thrones (HBO Series)",MediaType.SERIES,2011,8,"8 seasons (73 eps)","The full television adaptation."),
                e("got_world","The World of Ice & Fire",MediaType.BOOK,2014,0.5,"336 pages","Illustrated history of Westeros."),
                e("got_dunk","A Knight of the Seven Kingdoms (Book)",MediaType.BOOK,2015,0.6,"355 pages","Dunk and Egg novellas, 90 years before."),
                e("got_dunk_tv","A Knight of the Seven Kingdoms (Series)",MediaType.SERIES,2025,0.7,"6 episodes","HBO adaptation of the Dunk and Egg tales."),
                e("got_hotd_s3","House of the Dragon - Season 3+",MediaType.SERIES,2026,0.8,"Ongoing","Continues the Dance of the Dragons."),
                e("got_telltale","Game of Thrones: A Telltale Games Series",MediaType.GAME,2014,9,"6 episodes","Forrester family adventure."),
                e("got_ck2","Game of Thrones: The Board Game & CK2 Mod",MediaType.GAME,2012,10,"Strategy","Tabletop and strategy game adaptations.")
            )
        ),

        // ---------------- INVINCIBLE ----------------
        Franchise(
            id = "invincible",
            name = "Invincible",
            tagline = "Comics, animated series & specials",
            description = "Mark Grayson inherits his father Omni-Man's powers — comics and Prime Video series in order.",
            colorHex = 0xFFFBC02D,
            emoji = "💛",
            tip = "Watch order tip: Watch the Atom Eve special right between Season 1 and Season 2!",
            entries = listOf(
                e("inv_comic","Invincible (Comic Series)",MediaType.COMIC,2003,1,"144 issues (2003–18)","Robert Kirkman's complete superhero comic."),
                e("inv_s1","Invincible — Season 1",MediaType.ANIMATION,2021,2,"8 episodes","Mark gets his powers; Omni-Man's secret."),
                e("inv_eve","Invincible: Atom Eve (Special)",MediaType.ANIMATION,2023,3,"54 min","Prequel special — watch between S1 & S2."),
                e("inv_s2","Invincible — Season 2",MediaType.ANIMATION,2023,4,"8 episodes","Angstrom Levy & the Viltrum Empire."),
                e("inv_s3","Invincible - Season 3",MediaType.ANIMATION,2025,5,"8 episodes","Blue suit era; Conquest arrives."),
                e("inv_comics_spin","Invincible Universe (Comics)",MediaType.COMIC,2013,6,"Spin-off series","Guarding the Globe and Invincible Universe."),
                e("inv_game","Invincible Presents: Atom Eve (Game)",MediaType.GAME,2023,7,"Visual novel","Choice-driven Atom Eve story."),
                e("inv_s4","Invincible - Season 4",MediaType.ANIMATION,2026,8,"Upcoming","Continues the Viltrum War.")
            )
        ),

        // ---------------- BREAKING BAD UNIVERSE ----------------
        Franchise(
            id = "breakingbad",
            name = "Breaking Bad Universe",
            tagline = "Better Call Saul, Breaking Bad & El Camino",
            description = "Vince Gilligan's Albuquerque crime saga across two acclaimed series and the follow-up film.",
            colorHex = 0xFF2E7D32,
            emoji = "🧪",
            tip = "First-time viewers should watch in release order (Breaking Bad, El Camino, Better Call Saul) because Better Call Saul's final episodes spoil Breaking Bad's ending.",
            entries = listOf(
                e("bb_bcs1","Better Call Saul — Seasons 1–5",MediaType.SERIES,2015,1,"50 episodes","2002–2004 — Jimmy McGill becomes Saul Goodman."),
                e("bb_bcs6a","Better Call Saul — Season 6 (Eps 1–9)",MediaType.SERIES,2022,2,"9 episodes","2004 — The prequel timeline concludes before Breaking Bad."),
                e("bb_s1","Breaking Bad — Season 1",MediaType.SERIES,2008,3,"7 episodes","2008 — Walter White and Jesse Pinkman start cooking."),
                e("bb_s2","Breaking Bad — Season 2",MediaType.SERIES,2009,4,"13 episodes","2009 — Saul Goodman and Gus Fring enter the picture."),
                e("bb_s3","Breaking Bad — Season 3",MediaType.SERIES,2010,5,"13 episodes","2009 — The superlab and the cartel."),
                e("bb_s4","Breaking Bad — Season 4",MediaType.SERIES,2011,6,"13 episodes","2009 — Walt vs. Gus Fring."),
                e("bb_s5","Breaking Bad — Season 5",MediaType.SERIES,2012,7,"16 episodes","2009–2010 — Heisenberg's empire and downfall."),
                e("bb_elcamino","El Camino: A Breaking Bad Movie",MediaType.MOVIE,2019,8,"122 min","2010 — Picks up immediately after the Breaking Bad finale."),
                e("bb_bcs6b","Better Call Saul - Season 6 (Eps 10-13)",MediaType.SERIES,2022,9,"4 episodes","2010 - Gene Takavic epilogue set after Breaking Bad."),
                e("bb_minisodes","Breaking Bad: Original Minisodes",MediaType.SERIES,2009,10,"34 shorts","Comedy web shorts released between seasons."),
                e("bb_slippin","Slippin' Jimmy (Animated Shorts)",MediaType.ANIMATION,2022,11,"6 shorts","Kid Jimmy and Marco in animated form."),
                e("bb_bcs_shorts","Better Call Saul: Employee Training",MediaType.ANIMATION,2015,12,"6 shorts","In-universe Los Pollos and Cinnabon training videos.")
            )
        ),

        // ---------------- THE CONJURING UNIVERSE ----------------
        Franchise(
            id = "conjuring",
            name = "The Conjuring Universe",
            tagline = "All supernatural horror films in timeline order",
            description = "Ed and Lorraine Warren's case files, plus the Annabelle and The Nun prequels.",
            colorHex = 0xFF4E342E,
            emoji = "🕯️",
            tip = "Chronological order spans 1952 to 1986, starting with The Nun in Romania and ending with The Conjuring: Last Rites.",
            entries = listOf(
                e("conj_nun1","The Nun",MediaType.MOVIE,2018,1,"96 min","1952 — Origin of Valak at Cârța Monastery in Romania."),
                e("conj_ann2","Annabelle: Creation",MediaType.MOVIE,2017,2,"109 min","1955 — How the Annabelle doll became possessed."),
                e("conj_nun2","The Nun II",MediaType.MOVIE,2023,3,"110 min","1956 — Sister Irene faces Valak again in France."),
                e("conj_ann1","Annabelle",MediaType.MOVIE,2014,4,"99 min","1967 — Mia and John Form bring the doll home."),
                e("conj_1","The Conjuring",MediaType.MOVIE,2013,5,"112 min","1971 — The Warrens investigate the Perron farmhouse."),
                e("conj_ann3","Annabelle Comes Home",MediaType.MOVIE,2019,6,"106 min","1972 — One night inside the Warrens' artifact room."),
                e("conj_llorona","The Curse of La Llorona",MediaType.MOVIE,2019,7,"93 min","1973 — Connected spin-off featuring Father Perez."),
                e("conj_2","The Conjuring 2",MediaType.MOVIE,2016,8,"134 min","1977 — The Enfield poltergeist in London."),
                e("conj_3","The Conjuring: The Devil Made Me Do It",MediaType.MOVIE,2021,9,"112 min","1981 — The trial of Arne Cheyenne Johnson."),
                e("conj_4","The Conjuring: Last Rites",MediaType.MOVIE,2025,10,"135 min","1986 - The Warrens' final major case."),
                e("conj_crooked","The Crooked Man",MediaType.MOVIE,2026,11,"Upcoming","Spin-off from The Conjuring 2."),
                e("conj_comics","The Conjuring (Comics)",MediaType.COMIC,2024,12,"Graphic novels","Official tie-in stories from the Warren files.")
            )
        ),

        // ---------------- PIRATES OF THE CARIBBEAN ----------------
        Franchise(
            id = "pirates",
            name = "Pirates of the Caribbean",
            tagline = "All 5 Jack Sparrow adventures",
            description = "Curse of the Black Pearl through Dead Men Tell No Tales — high-seas fantasy in order.",
            colorHex = 0xFF6D4C41,
            emoji = "🏴‍☠️",
            tip = "Release order and chronological order match. The first three films form one continuous trilogy.",
            entries = listOf(
                e("potc_1","Pirates of the Caribbean: The Curse of the Black Pearl",MediaType.MOVIE,2003,1,"143 min","Jack Sparrow, Will Turner, and Captain Barbossa."),
                e("potc_2","Pirates of the Caribbean: Dead Man's Chest",MediaType.MOVIE,2006,2,"151 min","Davy Jones, the Flying Dutchman, and the Kraken."),
                e("potc_3","Pirates of the Caribbean: At World's End",MediaType.MOVIE,2007,3,"169 min","The Brethren Court stands against Beckett and Davy Jones."),
                e("potc_4","Pirates of the Caribbean: On Stranger Tides",MediaType.MOVIE,2011,4,"136 min","Blackbeard and the Fountain of Youth."),
                e("potc_5","Pirates of the Caribbean: Dead Men Tell No Tales",MediaType.MOVIE,2017,5,"129 min","Captain Salazar and the Trident of Poseidon."),
                e("potc_tales","Pirates of the Caribbean: Tales of the Code",MediaType.MOVIE,2011,6,"Short films","Two in-universe shorts with Jack."),
                e("potc_games","Pirates of the Caribbean (Games)",MediaType.GAME,2003,7,"Multiple titles","The Legend of Jack Sparrow, At World's End, Online."),
                e("potc_6","Pirates of the Caribbean 6",MediaType.MOVIE,2027,8,"Upcoming","Reboot in development.")
            )
        ),

        // ---------------- PLANET OF THE APES ----------------
        Franchise(
            id = "planetoftheapes",
            name = "Planet of the Apes",
            tagline = "Modern Caesar saga & the 1968 classic",
            description = "From Caesar's uprising to Kingdom of the Planet of the Apes, plus the original 1968 landmark.",
            colorHex = 0xFF455A64,
            emoji = "🦧",
            tip = "Watch the modern reboot series (Rise, Dawn, War, Kingdom) straight through in order; the 1968 original is its own timeline set centuries later.",
            entries = listOf(
                e("apes_rise","Rise of the Planet of the Apes",MediaType.MOVIE,2011,1,"105 min","Caesar gains intelligence and sparks the ape revolution."),
                e("apes_dawn","Dawn of the Planet of the Apes",MediaType.MOVIE,2014,2,"130 min","Ten years later — fragile peace between Caesar and human survivors."),
                e("apes_war","War for the Planet of the Apes",MediaType.MOVIE,2017,3,"140 min","Caesar confronts the Colonel in the trilogy finale."),
                e("apes_kingdom","Kingdom of the Planet of the Apes",MediaType.MOVIE,2024,4,"145 min","300 years after Caesar — Noa faces Proximus Caesar."),
                e("apes_1968","Planet of the Apes (1968)",MediaType.MOVIE,1968,5,"112 min","Original classic - astronaut Taylor crash-lands in 3978."),
                e("apes_beneath","Beneath the Planet of the Apes (1970)",MediaType.MOVIE,1970,6,"95 min","Original sequel - the Forbidden Zone."),
                e("apes_escape","Escape from the Planet of the Apes (1971)",MediaType.MOVIE,1971,7,"98 min","Zira and Cornelius flee to 1973."),
                e("apes_conquest","Conquest of the Planet of the Apes (1972)",MediaType.MOVIE,1972,8,"88 min","Ape uprising in 1991."),
                e("apes_battle","Battle for the Planet of the Apes (1973)",MediaType.MOVIE,1973,9,"93 min","Final original sequel."),
                e("apes_tv","Planet of the Apes (1974 TV Series)",MediaType.SERIES,1974,10,"14 episodes","Live-action television series."),
                e("apes_animated","Return to the Planet of the Apes",MediaType.CARTOON,1975,11,"13 episodes","1975 animated series."),
                e("apes_burton","Planet of the Apes (2001)",MediaType.MOVIE,2001,12,"119 min","Tim Burton's remake."),
                e("apes_comics","Planet of the Apes (Comics)",MediaType.COMIC,1974,13,"Multiple runs","Marvel, Dark Horse, BOOM!, Marvel revival."),
                e("apes_game","Planet of the Apes: Last Frontier (Game)",MediaType.GAME,2017,14,"Narrative game")
            )
        ),

        // ---------------- BACK TO THE FUTURE ----------------
        Franchise(
            id = "backtothefuture",
            name = "Back to the Future",
            tagline = "The complete time-travel trilogy",
            description = "Marty McFly and Doc Brown across 1985, 1955, 2015, and 1885 — one seamless story.",
            colorHex = 0xFFEF6C00,
            emoji = "⚡",
            tip = "Always watch in release order (I, II, III) — each sequel picks up the exact second the previous film ends.",
            entries = listOf(
                e("bttf_1","Back to the Future",MediaType.MOVIE,1985,1,"116 min","Marty travels from 1985 to 1955 in Doc's DeLorean."),
                e("bttf_2","Back to the Future Part II",MediaType.MOVIE,1989,2,"108 min","2015, alternate 1985, and back to 1955."),
                e("bttf_3","Back to the Future Part III",MediaType.MOVIE,1990,3,"118 min","Marty heads to the Old West of 1885 to save Doc."),
                e("bttf_animated","Back to the Future (Animated Series)",MediaType.CARTOON,1991,4,"2 seasons","Doc and Marty's kids cartoon."),
                e("bttf_telltale","Back to the Future: The Game",MediaType.GAME,2010,5,"5 episodes","Telltale adventure set after Part III."),
                e("bttf_ride","Back to the Future: The Ride",MediaType.MOVIE,1991,6,"Simulator film","Universal Studios attraction."),
                e("bttf_comics","Back to the Future (Comics)",MediaType.COMIC,2015,7,"IDW series","Continuation stories.")
            )
        ),

        // ---------------- THE TERMINATOR ----------------
        Franchise(
            id = "terminator",
            name = "The Terminator",
            tagline = "Films & Terminator Zero anime",
            description = "Skynet vs. the Resistance across branching timelines — from 1984 to Dark Fate and Terminator Zero.",
            colorHex = 0xFF37474F,
            emoji = "🤖",
            tip = "T1 and T2 are the core story. Dark Fate is a direct sequel to T2 that ignores T3, Salvation, and Genisys.",
            entries = listOf(
                e("term_1","The Terminator",MediaType.MOVIE,1984,1,"107 min","1984 — A T-800 is sent back to kill Sarah Connor."),
                e("term_2","Terminator 2: Judgment Day",MediaType.MOVIE,1991,2,"137 min","1995 — Reprogrammed T-800 protects young John Connor from the T-1000."),
                e("term_zero","Terminator Zero",MediaType.ANIMATION,2024,3,"8 episodes","1997 Tokyo — Anime set on the eve of Judgment Day."),
                e("term_3","Terminator 3: Rise of the Machines",MediaType.MOVIE,2003,4,"109 min","2004 — Alternate timeline where Judgment Day still arrives."),
                e("term_4","Terminator Salvation",MediaType.MOVIE,2009,5,"115 min","2018 — Future war against Skynet."),
                e("term_5","Terminator Genisys",MediaType.MOVIE,2015,6,"126 min","Fractured timeline reboot."),
                e("term_6","Terminator: Dark Fate",MediaType.MOVIE,2019,7,"128 min","Direct sequel to T2 - Sarah Connor returns against the Rev-9."),
                e("term_scc","Terminator: The Sarah Connor Chronicles",MediaType.SERIES,2008,8,"2 seasons","TV series set after T2."),
                e("term_resistance","Terminator: Resistance (Game)",MediaType.GAME,2019,9,"FPS RPG","Future war, 2028."),
                e("term_comics","Terminator (Comics)",MediaType.COMIC,1990,10,"Multiple runs","Dark Horse, NOW, Dynamite series."),
                e("term_7","Terminator 7",MediaType.MOVIE,2028,11,"Upcoming","In development.")
            )
        ),

        // ---------------- MAD MAX ----------------
        Franchise(
            id = "madmax",
            name = "Mad Max",
            tagline = "George Miller's Wasteland saga",
            description = "From the collapse of society in 1979 to Furiosa and Fury Road.",
            colorHex = 0xFFD84315,
            emoji = "🔥",
            tip = "Furiosa: A Mad Max Saga is a direct prequel whose final scene leads straight into the opening of Mad Max: Fury Road.",
            entries = listOf(
                e("mm_1","Mad Max",MediaType.MOVIE,1979,1,"93 min","Max Rockatansky as an MFP interceptor officer before the apocalypse."),
                e("mm_2","Mad Max 2: The Road Warrior",MediaType.MOVIE,1981,2,"96 min","Max helps a desert refinery defend its fuel."),
                e("mm_3","Mad Max Beyond Thunderdome",MediaType.MOVIE,1985,3,"107 min","Bartertown, Aunty Entity, and the Thunderdome."),
                e("mm_furiosa","Furiosa: A Mad Max Saga",MediaType.MOVIE,2024,4,"148 min","Prequel — Young Furiosa's 15-year odyssey against Dementus."),
                e("mm_fury","Mad Max: Fury Road",MediaType.MOVIE,2015,5,"120 min","Max and Imperator Furiosa flee Immortan Joe across the Wasteland."),
                e("mm_game","Mad Max (Game)",MediaType.GAME,2015,6,"Open world","Set between Mad Max 2 and Thunderdome."),
                e("mm_comics","Mad Max: Fury Road (Comics)",MediaType.COMIC,2015,7,"4 issues","Prequel one-shots for Furiosa, Nux, Immortan Joe."),
                e("mm_blackchrome","Mad Max: The Wasteland",MediaType.MOVIE,2027,8,"Upcoming","Miller's next Wasteland film.")
            )
        ),

        // ---------------- TOY STORY ----------------
        Franchise(
            id = "toystory",
            name = "Toy Story",
            tagline = "Pixar films & Lightyear in order",
            description = "Woody, Buzz, and the gang from Andy's room to Bonnie's — plus the in-universe Buzz Lightyear film.",
            colorHex = 0xFF1565C0,
            emoji = "🚀",
            tip = "Lightyear (2022) is the in-universe sci-fi movie that Andy saw in 1995 before asking for a Buzz Lightyear toy.",
            entries = listOf(
                e("ts_lightyear","Lightyear",MediaType.ANIMATION,2022,1,"105 min","In-universe 1995 movie that inspired the Buzz Lightyear toy."),
                e("ts_1","Toy Story",MediaType.ANIMATION,1995,2,"81 min","Woody and Buzz Lightyear learn to work together."),
                e("ts_2","Toy Story 2",MediaType.ANIMATION,1999,3,"92 min","Woody is stolen by a toy collector; Jessie and Bullseye join."),
                e("ts_3","Toy Story 3",MediaType.ANIMATION,2010,4,"103 min","Andy heads to college; escape from Sunnyside Daycare."),
                e("ts_4","Toy Story 4",MediaType.ANIMATION,2019,5,"100 min","Forky, Bo Peep's return, and Woody's new path."),
                e("ts_toons","Toy Story Toons (Shorts)",MediaType.ANIMATION,2011,6,"3 shorts","Hawaiian Vacation, Small Fry, Partysaurus Rex."),
                e("ts_specials","Toy Story of Terror! & That Time Forgot",MediaType.ANIMATION,2013,7,"2 TV specials","Half-hour holiday specials."),
                e("ts_starcommand","Buzz Lightyear of Star Command",MediaType.CARTOON,2000,8,"65 episodes","Animated spin-off series."),
                e("ts_5","Toy Story 5",MediaType.MOVIE,2026,9,"Upcoming","Woody and the gang vs. tablets."),
                e("ts_games","Toy Story (Games)",MediaType.GAME,1995,10,"Multiple titles","Toy Story 2, Toy Story 3, Toy Story Mania.")
            )
        ),

        // ---------------- SHREK & PUSS IN BOOTS ----------------
        Franchise(
            id = "shrek",
            name = "Shrek & Puss in Boots",
            tagline = "DreamWorks fairy-tale saga",
            description = "Every Shrek film and Puss in Boots adventure in release or story order.",
            colorHex = 0xFF558B2F,
            emoji = "🧅",
            tip = "Puss in Boots (2011) is a prequel set before Puss meets Shrek in Shrek 2. Puss in Boots: The Last Wish takes place after Shrek Forever After.",
            entries = listOf(
                e("shrk_pib1","Puss in Boots",MediaType.ANIMATION,2011,1,"90 min","Prequel — Puss, Kitty Softpaws, and Humpty Dumpty hunt the Golden Goose."),
                e("shrk_1","Shrek",MediaType.ANIMATION,2001,2,"90 min","Shrek and Donkey rescue Princess Fiona from Lord Farquaad."),
                e("shrk_2","Shrek 2",MediaType.ANIMATION,2004,3,"93 min","Far Far Away, Fairy Godmother, and Puss in Boots joins."),
                e("shrk_3","Shrek the Third",MediaType.ANIMATION,2007,4,"93 min","Searching for Arthur while Prince Charming plots."),
                e("shrk_4","Shrek Forever After",MediaType.ANIMATION,2010,5,"93 min","Rumpelstiltskin's deal creates an alternate timeline."),
                e("shrk_pib2","Puss in Boots: The Last Wish",MediaType.ANIMATION,2022,6,"102 min","Puss is down to his last life and seeks the Wishing Star."),
                e("shrk_halls","Shrek the Halls",MediaType.ANIMATION,2007,7,"21 min TV special","Christmas special."),
                e("shrk_scared","Scared Shrekless",MediaType.ANIMATION,2010,8,"21 min TV special","Halloween special."),
                e("shrk_thrilling","Shrek's Thrilling Tales & Swamp Stories",MediaType.ANIMATION,2012,9,"3 shorts","Spooky and comic shorts."),
                e("shrk_4d","Shrek 4-D",MediaType.ANIMATION,2003,10,"Simulator film","Theme park attraction."),
                e("shrk_5","Shrek 5",MediaType.MOVIE,2026,11,"Upcoming","Original cast returns."),
                e("shrk_games","Shrek (Games)",MediaType.GAME,2001,12,"Multiple titles","Shrek, Shrek 2, SuperSlam, Forever After.")
            )
        ),

        // ---------------- HOW TO TRAIN YOUR DRAGON ----------------
        Franchise(
            id = "httyd",
            name = "How to Train Your Dragon",
            tagline = "Animated films, series & original books",
            description = "Hiccup and Toothless on Berk — films, bridging TV series, and Cressida Cowell's book series.",
            colorHex = 0xFF00695C,
            emoji = "🐉",
            tip = "For the full animated story, watch Riders of Berk and Race to the Edge between Movie 1 and Movie 2.",
            entries = listOf(
                e("httyd_book","How to Train Your Dragon (Book Series)",MediaType.BOOK,2003,1,"12 books (2003–15)","Cressida Cowell's original novels (separate canon from films)."),
                e("httyd_1","How to Train Your Dragon",MediaType.ANIMATION,2010,2,"98 min","Hiccup befriends Toothless and changes Berk forever."),
                e("httyd_riders","DreamWorks Dragons: Riders & Defenders of Berk",MediaType.CARTOON,2012,3,"40 episodes","Bridges the first and second films."),
                e("httyd_rtte","Dragons: Race to the Edge",MediaType.CARTOON,2015,4,"78 episodes","Six seasons leading directly into the second film."),
                e("httyd_2","How to Train Your Dragon 2",MediaType.ANIMATION,2014,5,"102 min","Five years later — Valka, Drago Bludvist, and the Alpha."),
                e("httyd_3","How to Train Your Dragon: The Hidden World",MediaType.ANIMATION,2019,6,"104 min","Grimmel, the Light Fury, and the Hidden World."),
                e("httyd_home","How to Train Your Dragon: Homecoming",MediaType.ANIMATION,2019,7,"22 min","Holiday epilogue short set 10 years after The Hidden World."),
                e("httyd_shorts","Dragons Shorts (Book of Dragons, Gift of the Night Fury)",MediaType.ANIMATION,2011,8,"4 shorts","Legend of the Boneknapper, Book of Dragons, Gift of the Night Fury, Dawn of the Dragon Racers."),
                e("httyd_ninerealms","Dragons: The Nine Realms",MediaType.CARTOON,2021,9,"8 seasons","Modern-day descendants of Hiccup's dragons."),
                e("httyd_liveaction","How to Train Your Dragon (2025)",MediaType.MOVIE,2025,10,"125 min","Live-action remake of the 2010 film."),
                e("httyd_games","How to Train Your Dragon (Games)",MediaType.GAME,2010,11,"Multiple titles","School of Dragons, Dawn of the New Rider.")
            )
        ),

        // ---------------- DEMON SLAYER ----------------
        Franchise(
            id = "demonslayer",
            name = "Demon Slayer",
            tagline = "Kimetsu no Yaiba anime & films",
            description = "Tanjiro Kamado's quest to cure Nezuko and defeat Muzan Kibutsuji — every season and film in order.",
            colorHex = 0xFF00897B,
            emoji = "🗡️",
            tip = "After Season 1, watch the Mugen Train movie (or the 7-episode Mugen Train TV arc), then Entertainment District, Swordsmith Village, Hashira Training, and Infinity Castle.",
            entries = listOf(
                e("ds_s1","Demon Slayer — Season 1",MediaType.CARTOON,2019,1,"26 episodes","Tanjiro joins the Demon Slayer Corps; Mount Natagumo."),
                e("ds_mugen","Demon Slayer: Mugen Train",MediaType.ANIMATION,2020,2,"117 min","Flame Hashira Rengoku aboard the Infinity Train."),
                e("ds_s2","Demon Slayer — Entertainment District Arc",MediaType.CARTOON,2021,3,"11 episodes","Tengen Uzui vs. Upper Six in Yoshiwara."),
                e("ds_s3","Demon Slayer — Swordsmith Village Arc",MediaType.CARTOON,2023,4,"11 episodes","Mitsuri and Muichiro defend the hidden village."),
                e("ds_s4","Demon Slayer — Hashira Training Arc",MediaType.CARTOON,2024,5,"8 episodes","Final preparation before the assault on Muzan."),
                e("ds_castle","Demon Slayer: Infinity Castle",MediaType.ANIMATION,2025,6,"Film trilogy","The final battle inside Muzan's Infinity Castle."),
                e("ds_manga","Demon Slayer (Manga)",MediaType.COMIC,2016,0.5,"205 chapters","Koyoharu Gotouge's original manga."),
                e("ds_gakuen","Kimetsu Gakuen (Shorts)",MediaType.CARTOON,2021,7,"Comedy shorts","High-school alternate universe."),
                e("ds_s3_recap","Swordsmith Village (Theatrical Cut)",MediaType.ANIMATION,2023,7.5,"Recap film"),
                e("ds_games","Demon Slayer (Games)",MediaType.GAME,2021,8,"2 games","Hinokami Chronicles 1 and 2.")
            )
        ),

        // ---------------- JUJUTSU KAISEN ----------------
        Franchise(
            id = "jjk",
            name = "Jujutsu Kaisen",
            tagline = "Anime seasons & JJK 0 prequel",
            description = "Yuji Itadori, Gojo Satoru, and cursed spirits — release order vs. pure chronological order.",
            colorHex = 0xFF283593,
            emoji = "👁️",
            tip = "Chronologically, Gojo's Hidden Inventory arc (Season 2, Eps 1–5) happens in 2006, JJK 0 in 2017, then Season 1 and the Shibuya Incident in 2018.",
            entries = listOf(
                e("jjk_s2a","Jujutsu Kaisen — Season 2: Hidden Inventory",MediaType.CARTOON,2023,1,"5 episodes","2006 — Teenage Gojo Satoru, Suguru Geto, and Toji Fushiguro."),
                e("jjk_0","Jujutsu Kaisen 0",MediaType.ANIMATION,2021,2,"105 min","2017 — Yuta Okkotsu and Rika; prequel to Season 1."),
                e("jjk_s1","Jujutsu Kaisen — Season 1",MediaType.CARTOON,2020,3,"24 episodes","2018 — Yuji swallows Sukuna's finger and joins Jujutsu High."),
                e("jjk_s2b","Jujutsu Kaisen - Season 2: Shibuya Incident",MediaType.CARTOON,2023,4,"18 episodes","Halloween 2018 - The all-out battle in Shibuya."),
                e("jjk_manga","Jujutsu Kaisen (Manga)",MediaType.COMIC,2018,0.5,"271 chapters","Gege Akutami's original manga."),
                e("jjk_0_manga","Jujutsu Kaisen 0 (Manga)",MediaType.COMIC,2017,1.5,"4 chapters","The prequel one-shot and volume."),
                e("jjk_s3","Jujutsu Kaisen - Season 3: Culling Game",MediaType.CARTOON,2026,5,"Upcoming","Adapts the Culling Game arc."),
                e("jjk_games","Jujutsu Kaisen (Games)",MediaType.GAME,2024,6,"2 games","Cursed Clash and Phantom Parade.")
            )
        ),

        // ---------------- BLEACH ----------------
        Franchise(
            id = "bleach",
            name = "Bleach",
            tagline = "Original anime arcs & Thousand-Year Blood War",
            description = "Ichigo Kurosaki's journey as a Soul Reaper — canonical story arcs without filler, through TYBW.",
            colorHex = 0xFFFF6F00,
            emoji = "⚔️",
            tip = "You can skip filler arcs (Bount, New Captain, Zanpakuto Rebellion, Reigai) and jump straight from Fullbring into Thousand-Year Blood War.",
            entries = listOf(
                e("bl_ss","Bleach — Substitute & Soul Society Arcs",MediaType.CARTOON,2004,1,"Eps 1–63","Ichigo gets Rukia's powers and invades Soul Society."),
                e("bl_arrancar","Bleach — Arrancar & Hueco Mundo Arcs",MediaType.CARTOON,2006,2,"Eps 110–310 (canon)","Aizen, the Espada, and the battle for Karakura Town."),
                e("bl_fullbring","Bleach — The Lost Agent (Fullbring Arc)",MediaType.CARTOON,2011,3,"Eps 343–366","Ichigo regains his Soul Reaper powers."),
                e("bl_tybw1","Bleach: Thousand-Year Blood War — Part 1",MediaType.CARTOON,2022,4,"13 episodes","The Wandenreich Quincy invade Soul Society."),
                e("bl_tybw2","Bleach: Thousand-Year Blood War — The Separation",MediaType.CARTOON,2023,5,"13 episodes","Second invasion; Squad Zero steps in."),
                e("bl_tybw3","Bleach: Thousand-Year Blood War - The Conflict",MediaType.CARTOON,2024,6,"14 episodes","War inside the Soul King Palace."),
                e("bl_tybw4","Bleach: Thousand-Year Blood War - The Calamity",MediaType.CARTOON,2025,7,"Ongoing","Final part of TYBW."),
                e("bl_manga","Bleach (Manga)",MediaType.COMIC,2001,0.4,"686 chapters","Tite Kubo's original manga."),
                e("bl_burnwitch","Burn the Witch",MediaType.ANIMATION,2020,8,"1 film + series","Spin-off set in London's Reverse London."),
                e("bl_games","Bleach (Games)",MediaType.GAME,2005,9,"Multiple titles","Brave Souls, Rebirth of Souls.")
            )
        ),

        // ---------------- THE WALKING DEAD UNIVERSE ----------------
        Franchise(
            id = "twd",
            name = "The Walking Dead Universe",
            tagline = "Comics, flagship series & spin-offs",
            description = "Robert Kirkman's zombie apocalypse — the original comics, main series, prequels, and sequel spin-offs.",
            colorHex = 0xFF4E342E,
            emoji = "🧟",
            tip = "Watch the flagship 11-season Walking Dead series first, then the three direct sequels: The Ones Who Live, Daryl Dixon, and Dead City.",
            entries = listOf(
                e("twd_comic","The Walking Dead (Comic Series)",MediaType.COMIC,2003,1,"193 issues (2003–19)","Original black-and-white comic run by Robert Kirkman."),
                e("twd_ftwd","Fear the Walking Dead",MediaType.SERIES,2015,2,"8 seasons","Starts in Los Angeles at the very beginning of the outbreak."),
                e("twd_main","The Walking Dead (Main Series)",MediaType.SERIES,2010,3,"11 seasons (177 eps)","Rick Grimes, Daryl, Michonne, and Negan."),
                e("twd_wb","The Walking Dead: World Beyond",MediaType.SERIES,2020,4,"2 seasons","Sets up the Civic Republic Military (CRM) before The Ones Who Live."),
                e("twd_towl","The Walking Dead: The Ones Who Live",MediaType.SERIES,2024,5,"6 episodes","Rick and Michonne's direct sequel."),
                e("twd_daryl","The Walking Dead: Daryl Dixon",MediaType.SERIES,2023,6,"2+ seasons","Daryl washes ashore in France."),
                e("twd_deadcity","The Walking Dead: Dead City",MediaType.SERIES,2023,7,"2+ seasons","Maggie and Negan in post-apocalyptic Manhattan."),
                e("twd_tales","Tales of the Walking Dead",MediaType.SERIES,2022,8,"6 episodes","Anthology of standalone stories."),
                e("twd_webisodes","The Walking Dead: Webisodes",MediaType.SERIES,2011,9,"4 web series","Torn Apart, Cold Storage, The Oath, Red Machete."),
                e("twd_telltale","The Walking Dead: A Telltale Games Series",MediaType.GAME,2012,10,"5 seasons","Clementine's story."),
                e("twd_spinoffs","The Walking Dead: Destinies & Saints & Sinners",MediaType.GAME,2020,11,"2 games","VR and action titles.")
            )
        ),

        // ---------------- THE DARK TOWER (STEPHEN KING) ----------------
        Franchise(
            id = "darktower",
            name = "The Dark Tower",
            tagline = "Stephen King's 8-book magnum opus",
            description = "Roland Deschain, the last Gunslinger, quests across Mid-World toward the Dark Tower.",
            colorHex = 0xFF3E2723,
            emoji = "🗼",
            tip = "The Wind Through the Keyhole was published last (2012) as 'Book 4.5' — chronologically it sits between Wizard and Glass and Wolves of the Calla.",
            entries = listOf(
                e("dt_1","The Gunslinger",MediaType.BOOK,1982,1,"231 pages","Book 1 — The man in black fled across the desert."),
                e("dt_2","The Drawing of the Three",MediaType.BOOK,1987,2,"400 pages","Book 2 — Roland draws Eddie, Susannah, and Jake's world."),
                e("dt_3","The Waste Lands",MediaType.BOOK,1991,3,"512 pages","Book 3 — The ka-tet boards Blaine the Mono."),
                e("dt_4","Wizard and Glass",MediaType.BOOK,1997,4,"787 pages","Book 4 — Roland's tragic youth in Mejis."),
                e("dt_45","The Wind Through the Keyhole",MediaType.BOOK,2012,5,"336 pages","Book 4.5 — Chronologically set between Books 4 and 5."),
                e("dt_5","Wolves of the Calla",MediaType.BOOK,2003,6,"714 pages","Book 5 — Defending Calla Bryn Sturgis."),
                e("dt_6","Song of Susannah",MediaType.BOOK,2004,7,"432 pages","Book 6 — Keystone Earth and the Dixie Pig."),
                e("dt_7","The Dark Tower",MediaType.BOOK,2004,8,"845 pages","Book 7 - The Crimson King and the Tower itself."),
                e("dt_littlesisters","The Little Sisters of Eluria",MediaType.BOOK,1998,0.5,"Novella","Roland story set before The Gunslinger."),
                e("dt_stand","The Stand",MediaType.BOOK,1978,0.6,"1153 pages","Related King epic - Randall Flagg's debut."),
                e("dt_insomnia","Insomnia",MediaType.BOOK,1994,0.7,"787 pages","Ties into the Crimson King."),
                e("dt_hearts","Hearts in Atlantis",MediaType.BOOK,1999,0.8,"523 pages","Low Men in Yellow Coats connects to the series."),
                e("dt_comics","The Dark Tower (Comics)",MediaType.COMIC,2007,9,"Marvel run","The Gunslinger Born and related arcs."),
                e("dt_film","The Dark Tower (2017 Film)",MediaType.MOVIE,2017,10,"95 min","Idris Elba and Matthew McConaughey adaptation.")
            )
        ),

        // ---------------- BRANDON SANDERSON'S COSMERE ----------------
        Franchise(
            id = "cosmere",
            name = "Brandon Sanderson's Cosmere",
            tagline = "Mistborn, Stormlight Archive & standalone novels",
            description = "An interconnected fantasy universe spanning multiple worlds — start with Mistborn Era 1 or The Way of Kings.",
            colorHex = 0xFF1A237E,
            emoji = "✨",
            tip = "Best starting path: Mistborn Era 1 (books 1–3) → Warbreaker → The Stormlight Archive (Way of Kings through Wind and Truth) → Mistborn Era 2.",
            entries = listOf(
                e("cos_elantris","Elantris",MediaType.BOOK,2005,1,"592 pages","Earliest Cosmere novel — the fallen city of Sel."),
                e("cos_mb1","Mistborn: The Final Empire",MediaType.BOOK,2006,2,"541 pages","Mistborn Era 1, Book 1 — Vin and Kelsier's heist."),
                e("cos_mb2","The Well of Ascension",MediaType.BOOK,2007,3,"590 pages","Mistborn Era 1, Book 2 — Defending Luthadel."),
                e("cos_mb3","The Hero of Ages",MediaType.BOOK,2008,4,"572 pages","Mistborn Era 1, Book 3 — Ruin and Preservation."),
                e("cos_warbreaker","Warbreaker",MediaType.BOOK,2009,5,"592 pages","Standalone on Nalthis — read before Words of Radiance!"),
                e("cos_sa1","The Way of Kings",MediaType.BOOK,2010,6,"1007 pages","Stormlight Archive Book 1 — Kaladin, Shallan, and Dalinar."),
                e("cos_sa2","Words of Radiance",MediaType.BOOK,2014,7,"1087 pages","Stormlight Archive Book 2 — The Shattered Plains."),
                e("cos_sa3","Oathbringer",MediaType.BOOK,2017,8,"1243 pages","Stormlight Archive Book 3 — Urithiru and Dalinar's past."),
                e("cos_sa4","Rhythm of War",MediaType.BOOK,2020,9,"1232 pages","Stormlight Archive Book 4 — The occupation of Urithiru."),
                e("cos_sa5","Wind and Truth",MediaType.BOOK,2024,10,"1344 pages","Stormlight Archive Book 5 — Finale of the first five-book arc."),
                e("cos_mb4","The Alloy of Law (Mistborn Era 2)",MediaType.BOOK,2011,11,"332 pages","300 years after Era 1 - Wax and Wayne (4 books through The Lost Metal)."),
                e("cos_emperor","The Emperor's Soul",MediaType.BOOK,2012,12,"175 pages","Elantris-world novella - Hugo winner."),
                e("cos_edgedancer","Edgedancer",MediaType.BOOK,2016,13,"272 pages","Stormlight novella - Lift's story (Book 2.5)."),
                e("cos_dawnshard","Dawnshard",MediaType.BOOK,2020,14,"228 pages","Stormlight novella set after Oathbringer."),
                e("cos_silence","Shadows for Silence in the Forests of Hell",MediaType.BOOK,2013,15,"Novella","Threnody - the Evil and silver."),
                e("cos_sixth","Sixth of the Dusk",MediaType.BOOK,2014,16,"Novella","First of the Sun."),
                e("cos_tress","Tress of the Emerald Sea",MediaType.BOOK,2023,17,"432 pages","Secret Project 1 - Cosmere standalone."),
                e("cos_yumi","Yumi and the Nightmare Painter",MediaType.BOOK,2023,18,"432 pages","Secret Project 3."),
                e("cos_sunlit","The Sunlit Man",MediaType.BOOK,2023,19,"416 pages","Secret Project 4 - connects to Stormlight."),
                e("cos_whitesand","White Sand (Graphic Novels)",MediaType.COMIC,2016,20,"3 volumes","Taldain - graphic novel adaptation."),
                e("cos_dragonsteel","Dragonsteel Prime & Arcanum Unbounded",MediaType.BOOK,2016,21,"672 pages","Collected Cosmere novellas and essays.")
            )
        )
    )

    fun byId(id: String): Franchise? = franchises.firstOrNull { it.id == id }

    fun allEntries(): List<Pair<Franchise, Entry>> =
        franchises.flatMap { f -> f.entries.map { f to it } }
}
