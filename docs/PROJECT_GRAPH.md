# Graf proyek

<!-- File ini dibuat otomatis oleh scripts/project_graph.py. Jangan diedit manual. -->

## Modul Gradle

| Modul | Plugin | Bergantung pada |
|---|---|---|
| `:shared` | `android.kmp.library`, `kotlin.multiplatform`, `kover`, `ksp`, `room3` | - |
| `:composeApp` | `android.kmp.library`, `compose.multiplatform`, `kotlin.compose`, `kotlin.multiplatform`, `kotlin.serialization` | `:shared` (implementation) |
| `:androidApp` | `android.application`, `compose.multiplatform`, `kotlin.compose` | `:composeApp` (implementation), `:shared` (implementation) |

## Diagram

```mermaid
graph TD
    shared[":shared"]
    composeApp[":composeApp"]
    androidApp[":androidApp"]
    androidApp --> composeApp
    androidApp --> shared
    composeApp --> shared
```

## Tabel database

Belum ada. Bagian ini diisi otomatis dari skema Room (`*/schemas/`) mulai milestone M2.
