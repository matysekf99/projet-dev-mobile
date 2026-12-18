# SeriesTrack

Application Android (Kotlin, Jetpack Compose, Material 3) de suivi de séries TV, réalisée pour le projet noté de développement mobile (ESILV A5).
Les données viennent de l'API publique [EpisoDate](https://www.episodate.com/api) et ne sont pas enregistrées sur l'appareil.


## Membres
 - Mathias Francois (matysekf99)    
 - Alexis Gardy

## Fonctionnalités
**Écran 1 – Liste des séries**
- Barre de recherche avec icône pour effacer (effacer ramène aux séries populaires).
- Séries populaires (`most-popular`) ou résultats de recherche (`search`) dans une `LazyVerticalGrid` adaptative : vignette, nom, chaîne, pays, statut.
- Pagination infinie (page suivante chargée en bas de liste, sans dépasser `pages`, sans appel en double ni doublon).
- États gérés : chargement initial, chargement de la page suivante, erreur avec bouton « Réessayer », aucun résultat.

**Écran 2 – Fiche détaillée** (`show-details`)
- Image, nom, chaîne, pays, statut, dates, durée d'un épisode, note.
- Genres en puces (`LazyRow`), description sans HTML, encart « Prochain épisode » (si `countdown` non nul), galerie (`LazyRow`).
- Épisodes groupés par saison avec un `stickyHeader` par saison, dans une seule `LazyColumn`.
- Bouton retour, états chargement et erreur.


## Captures d'écran
| Liste des séries | Pagination (page suivante chargée) |
|---|---|
| ![Liste](screenshots/01-liste.png) | ![Pagination](screenshots/02-pagination.png) |

| Recherche « arrow » | Aucun résultat |
|---|---|
| ![Recherche](screenshots/03-recherche.png) | ![Aucun résultat](screenshots/04-aucun-resultat.png) |

| Fiche : infos, genres, description | Fiche : galerie et épisodes par saison |
|---|---|
| ![Fiche](screenshots/05-fiche-infos.png) | ![Épisodes](screenshots/06-fiche-episodes.png) |

| Fiche : prochain épisode | État d'erreur avec « Réessayer » |
|---|---|
| ![Prochain épisode](screenshots/07-prochain-episode.png) | ![Erreur](screenshots/08-erreur.png) |

## Démonstration
- Vidéo de démonstration (2 min 15) : [video/demo-seriestrack.mp4](video/demo-seriestrack.mp4)
- APK de debug : voir la section « Releases » du dépôt.

## Étape 0 – Structure JSON relevée
URL de base : `https://www.episodate.com/api/` (3 endpoints GET, sans authentification).

**`most-popular?page=1` et `search?q=arrow&page=1`**
```
{ "total": int, "page": int, "pages": int, "tv_shows": [ {
    "id": int, "name": string, "permalink": string,
    "start_date": string|null, "end_date": string|null,
    "country": string, "network": string, "status": string,
    "image_thumbnail_path": string } ] }
```
- 20 séries par page ; ~30 400 séries et ~1 520 pages pour `most-popular`.
- Recherche sans résultat : `{"total":0,"page":1,"pages":0,"tv_shows":[]}`.
- Une page hors limite renvoie la dernière page : la limite `pages` est donc vérifiée côté application.
- Les dates ont des formats variés (`2014-10-07`, `Sep/12/1966`, `""`, `null`) et `status` est un texte libre (`Ended`, `Running`, `Canceled/Ended`, `New Series`…) : ils sont affichés tels quels.

**`show-details?q=arrow`**
```
{ "tvShow": { "id": int, "name": string, "permalink": string, "url": string,
    "description": string (contient du HTML), "description_source": string,
    "start_date": string, "end_date": string|null, "country": string, "status": string,
    "runtime": int, "network": string, "youtube_link": string|null,
    "image_path": string, "image_thumbnail_path": string,
    "rating": string ("9.1052"), "rating_count": int,
    "countdown": null | { "season": int, "episode": int, "name": string, "air_date": string },
    "genres": [string], "pictures": [string (URL)],
    "episodes": [ { "season": int, "episode": int, "name": string, "air_date": "2012-10-11 00:00:00" } ] } }
```
- `rating` arrive sous forme de **chaîne** ; `end_date`, `youtube_link` et `countdown` sont souvent `null`.
- Série inexistante : l'API renvoie `{"tvShow":[]}` (un tableau au lieu d'un objet). Gson lève alors une exception, capturée par le `ShowRepository` et affichée comme une erreur avec « Réessayer ».

## Architecture (MVVM)
```
com.example.seriestrack
├── MainActivity.kt            setContent { SeriesTrackTheme { AppNavHost() } }
├── navigation                 Routes.kt (@Serializable ShowList, ShowDetail(permalink)), AppNavHost.kt
├── data
│   ├── model                  ShowListResponse, TvShow, ShowDetailsResponse, ShowDetails (+ Episode, Countdown)
│   ├── remote                 EpisodateApi (Retrofit), RetrofitInstance
│   └── repository             ShowRepository (renvoie Result<T>)
└── ui
    ├── list                   ShowListViewModel, ShowListUiState, ShowListScreen, ShowCard
    ├── detail                 ShowDetailViewModel, ShowDetailUiState, ShowDetailScreen
    ├── components             LoadingView, ErrorView
    └── theme
```
- Une seule activité, Navigation Compose avec routes typées ; les écrans exposent des lambdas (`onShowClick`, `onBack`) et ne reçoivent jamais le `NavController`.
- Chaque écran parle uniquement à son ViewModel ; seul le `ShowRepository` appelle l'API (Retrofit + Gson).
- L'état d'écran est une `sealed interface` (Loading / Success / Error) exposée en `StateFlow` et collectée avec `collectAsStateWithLifecycle()`.
- La pagination est gérée dans `ShowListViewModel` (page courante, nombre total de pages, liste cumulée, un seul chargement à la fois). Une nouvelle recherche repart de la page 1 et annule le chargement en cours.
- `ShowDetailViewModel` lit le permalink avec `savedStateHandle.toRoute<ShowDetail>()`.
- Aucune persistance (ni base de données, ni DataStore, ni SharedPreferences).

## Bonus réalisés
Aucun.

## Répartition du travail
Tous les commits de ce dépôt ont été faits depuis le compte GitHub de Mathias François (matysekf99) : Alexis a eu un problème technique avec son ordinateur et n'a pas pu pousser de code depuis sa machine.


## Lancer le projet
Ouvrir le dossier dans Android Studio, laisser la synchronisation Gradle se terminer, puis lancer l'application `app` sur un émulateur ou un téléphone (minSdk 24, connexion Internet requise).
