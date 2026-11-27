# StudyPlanner

Android app for managing study tasks and deadlines. Built with Kotlin, Jetpack Compose, MVVM, Navigation Compose, Room, DataStore and Retrofit.

## Author
- Danil Yevtushenko 240107006

## Main features
- View a scrollable list of study tasks stored locally in a Room database
- Open task details (the task ID is passed as a navigation argument)
- Add a new task using a form
- Mark a task as done or in progress
- Delete a task
- Tasks persist after the app is closed and reopened
- Dark theme switch saved with DataStore, it also persists after restarting the app
- "Quotes" screen that loads motivational quotes from a public REST API using Retrofit
- Loading, success, empty and error states for the API request, with a Retry button
- Back navigation with a top bar arrow and the system back gesture

## Architecture (MVVM)
- **Model / data layer** (`data`): `Task` entity, `TaskDao`, `TaskDatabase`, `Quote` data classes, and repositories (`TasksRepository`, `QuotesRepository`, `UserPreferencesRepository`)
- **Network** (`network`): Retrofit service `QuoteApiService`
- **ViewModel** (`viewmodel`): `TaskViewModel`, `QuotesViewModel` and `SettingsViewModel` expose UI state as `StateFlow`
- **View** (`ui`): Composable screens and reusable components, Material 3 theme
- **Navigation** (`navigation`): `AppNavHost` with routes `task_list`, `detail/{taskId}`, `add_task`, `quotes`

## Project structure

```
com.example.studyplanner
├── MainActivity.kt
├── StudyPlannerApplication.kt
├── data/
│   ├── Task.kt, TaskDao.kt, TaskDatabase.kt
│   ├── TasksRepository.kt
│   ├── Quote.kt, QuotesRepository.kt
│   └── UserPreferencesRepository.kt
├── network/
│   └── QuoteApiService.kt
├── viewmodel/
│   ├── TaskViewModel.kt, TaskUiState.kt
│   ├── QuotesViewModel.kt, QuotesUiState.kt
│   ├── SettingsViewModel.kt
│   └── AppViewModelProvider.kt
├── navigation/
│   └── Routes.kt, AppNavHost.kt
└── ui/
    ├── components/   TaskCard.kt, QuoteCard.kt
    ├── screens/      TaskListScreen.kt, TaskDetailScreen.kt, AddTaskScreen.kt, QuotesScreen.kt
    └── theme/
```

## Data flow
- **Tasks:** UI -> `TaskViewModel` -> `TasksRepository` -> Room (`TaskDao`). Room returns a `Flow`, which the ViewModel turns into a `StateFlow` observed in Compose with `collectAsState()`.
- **Quotes:** UI -> `QuotesViewModel` -> `QuotesRepository` -> Retrofit. The ViewModel runs the request in a coroutine and updates a `StateFlow` of `QuotesUiState` (Loading, Success, Empty, Error).
- **Theme:** UI -> `SettingsViewModel` -> `UserPreferencesRepository` -> DataStore.

## Tech stack
Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Coroutines, Navigation Compose, Room, DataStore, Retrofit, kotlinx.serialization

## API
[DummyJSON Quotes](https://dummyjson.com/quotes)