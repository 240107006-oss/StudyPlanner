# StudyPlanner

Android app for managing study tasks and deadlines. Built with Kotlin, Jetpack Compose, MVVM, Navigation Compose, Room, DataStore, Retrofit and file import/export.

## Author
- Danil Yevtushenko 240107006

## Main features
- Scrollable list of study tasks stored locally in a Room database (create, read, update, delete)
- Task details screen (the task ID is passed as a navigation argument)
- Add a new task using a form
- Mark a task as done or in progress, delete a task
- Tasks persist after the app is closed and reopened
- Dark theme switch saved with DataStore, it also persists after restart
- "Quotes" screen that loads motivational quotes from a public REST API with Retrofit
- Loading, success, empty and error states for the API request, with a Retry button
- Export tasks to a JSON file and import them back (advanced feature: file storage)
- Back navigation with a top bar arrow and the system back gesture


## Screenshots

### Task list
![Task list](list.jpg)

### Creating a task
![Creating a task](creating%20a%20task.jpg)

### Dark theme
![Dark theme](dark%20theme.jpg)

### Quotes from the API
![Quotes](quotes.jpg)

### Export and import
![Export and import](export%20and%20import.jpg)


## Architecture (MVVM)
- **Model / data layer** (`data`): `Task` entity, `TaskDao`, `TaskDatabase`, `Quote` data classes, repositories (`TasksRepository`, `QuotesRepository`, `UserPreferencesRepository`)
- **Network** (`network`): Retrofit service `QuoteApiService`
- **ViewModel** (`viewmodel`): `TaskViewModel`, `QuotesViewModel`, `SettingsViewModel` expose UI state as `StateFlow`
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
- **Quotes:** UI -> `QuotesViewModel` -> `QuotesRepository` -> Retrofit. The request runs in a coroutine and updates a `StateFlow` of `QuotesUiState` (Loading, Success, Empty, Error).
- **Theme:** UI -> `SettingsViewModel` -> `UserPreferencesRepository` -> DataStore.
- **Export / import:** system file picker -> `TaskViewModel` -> JSON (`kotlinx.serialization`) -> file, and back into Room.

## Technologies used
Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Coroutines, Navigation Compose, Room, DataStore, Retrofit, kotlinx.serialization, Android file pickers (Storage Access Framework)

## API
[DummyJSON Quotes](https://dummyjson.com/quotes)

## Team and contributions
Solo project. Danil Yevtushenko implemented the whole application: architecture, UI, navigation, Room, DataStore, Retrofit integration, file import/export, and documentation. All commits in the repository are mine.