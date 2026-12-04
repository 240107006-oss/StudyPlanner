package com.example.studyplanner.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studyplanner.R
import com.example.studyplanner.ui.screens.AddTaskScreen
import com.example.studyplanner.ui.screens.TaskDetailScreen
import com.example.studyplanner.ui.screens.TaskListScreen
import com.example.studyplanner.viewmodel.AppViewModelProvider
import com.example.studyplanner.viewmodel.TaskViewModel
import com.example.studyplanner.ui.screens.QuotesScreen
import com.example.studyplanner.viewmodel.QuotesViewModel
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppNavHost(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: TaskViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.TASK_LIST,
        modifier = modifier
    ) {
        composable(Routes.TASK_LIST) {

            val context = LocalContext.current

            val exportLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) {
                    val output = context.contentResolver.openOutputStream(uri)
                    if (output != null) {
                        viewModel.exportTasks(output) {
                            Toast.makeText(context, R.string.export_done, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }


            val importLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    val input = context.contentResolver.openInputStream(uri)
                    if (input != null) {
                        viewModel.importTasks(input) { success ->
                            Toast.makeText(
                                context,
                                if (success) R.string.import_done else R.string.import_failed,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            TaskListScreen(
                tasks = uiState.tasks,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onQuotesClick = { navController.navigate(Routes.QUOTES) },
                onExportClick = { exportLauncher.launch("tasks.json") },
                onImportClick = { importLauncher.launch(arrayOf("*/*")) },
                onTaskClick = { taskId ->
                    navController.navigate(Routes.taskDetail(taskId))
                },
                onAddClick = { navController.navigate(Routes.ADD_TASK) }
            )
        }

        composable(
            route = Routes.TASK_DETAIL,
            arguments = listOf(navArgument(Routes.TASK_ID_ARG) { type = NavType.IntType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt(Routes.TASK_ID_ARG) ?: 0
            val task = uiState.tasks.find { it.id == taskId }

            if (task != null) {
                TaskDetailScreen(
                    task = task,
                    onBackClick = { navController.navigateUp() },
                    onToggleDone = { viewModel.toggleDone(task.id) },
                    onDeleteClick = {
                        viewModel.deleteTask(task.id)
                        navController.navigateUp()
                    }
                )
            } else {
                Text(stringResource(R.string.task_not_found))
            }
        }

        composable(Routes.ADD_TASK) {
            AddTaskScreen(
                onSaveClick = { title, subject, description, dueDate ->
                    viewModel.addTask(title, subject, description, dueDate)
                    navController.navigateUp()
                },
                onBackClick = { navController.navigateUp() }
            )
        }
        composable(Routes.QUOTES) {
            val quotesViewModel: QuotesViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val quotesState by quotesViewModel.uiState.collectAsState()

            QuotesScreen(
                uiState = quotesState,
                onRetry = { quotesViewModel.loadQuotes() },
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}