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

<br>

<table align="center" width="100%">
  <tr>
    <td align="center" valign="top" width="50%">
      <strong>Discover</strong><br><br>
      <img src="media/screenshot/discover_screen.png" width="240" alt="Discover">
    </td>
    <td align="center" valign="top" width="50%">
      <strong>Feed grid</strong><br><br>
      <img src="media/screenshot/feed_grid_screen.png" width="240" alt="Feed grid">
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <strong>Feed view</strong><br><br>
      <img src="media/screenshot/feed_view_screen.png" width="240" alt="Feed view">
    </td>
    <td align="center" valign="top" width="50%">
      <strong>Player</strong><br><br>
      <img src="media/screenshot/player_control_screen.png" width="240" alt="Player">
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <strong>Library feeds</strong><br><br>
      <img src="media/screenshot/library_screen_feeds.png" width="240" alt="Library feeds">
    </td>
    <td align="center" valign="top" width="50%">
      <strong>Library episodes</strong><br><br>
      <img src="media/screenshot/library_screen_episodes.png" width="240" alt="Library episodes">
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <strong>Try again</strong><br><br>
      <img src="media/screenshot/try_again.png" width="240" alt="Try again">
    </td>
    <td align="center" valign="top" width="50%">
      <strong>Unavailable Resource</strong><br><br>
      <img src="media/screenshot/unavailable_resource.png" width="240" alt="Unavailable Resource">
    </td>
  </tr>
</table>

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