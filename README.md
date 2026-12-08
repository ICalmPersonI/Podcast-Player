# Podcast Player

A lightweight Android portfolio project built with **Kotlin** and **Jetpack Compose**, powered by the [Podcast Index API](https://podcastindex.org/).

## Features

- Discover and search podcasts and episodes.
- Explore podcast categories and trending feeds.
- View podcast and episode details.
- Play audio with AndroidX Media3.
- Browse a modern Compose UI with animations and responsive loading, empty, and error states.

## Screenshots

<details>
<summary>Expand to view screenshots</summary>
| Discover | Podcast details | Player |
|---|---|---|
| ![Discover](media/screenshot/discover_screen.png) | ![Feed grid](media/screenshot/feed_grid.png) | ![Feed view](media/screenshot/feed_view.png) |
| ![Player](media/screenshot/player_control_screen.png) | ![Library feeds](media/screenshot/library_screen_feeds.png) | ![Library episodes](media/screenshot/library_screen_episodes.png) |
| ![Try again](media/screenshot/try_again.png) | ![Unavailable Resource](media/screenshot/unavailable_resource.png) | |

</details>

## Demo

<details>
<summary>Expand to view demo video</summary>
[Watch the demo](https://drive.google.com/file/d/1iQhxFF3KUfrKE0ygQ_JJbnmMAQrmOVqV/view?usp=sharing)
</details>

## Tech stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Architecture & async:** ViewModel, Lifecycle, Coroutines, Flow
- **Dependency injection:** Hilt
- **Networking:** Retrofit, OkHttp, Kotlinx Serialization
- **Local storage:** Room, DataStore, Paging 3
- **Media & images:** AndroidX Media3, Coil
- **Testing:** JUnit, MockK, MockWebServer, Coroutines Test, Compose UI Test, Espresso
- **Build tooling:** Android Gradle Plugin, KSP, Gradle Version Catalog