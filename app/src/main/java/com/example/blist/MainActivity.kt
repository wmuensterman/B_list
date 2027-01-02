package com.example.blist

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.animateBounds
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.House
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import java.time.LocalDate
import java.time.ZoneId
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.blist.data.TaskItem
import com.example.blist.data.TaskList
import com.example.blist.data.Subtask
import com.example.blist.data.SubtaskCount
import com.example.blist.data.TaskViewModel
import com.example.blist.data.DueDateTime
import com.example.blist.reminders.ReminderScheduler
import com.example.blist.ui.BListTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.UUID
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot

class MainActivity : ComponentActivity() {
    private var sharedText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedText = sharedTextFromIntent(intent)
        setContent {
            BListTheme {
                BListApp(
                    sharedText = sharedText,
                    onSharedTextConsumed = { sharedText = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        sharedText = sharedTextFromIntent(intent)
    }
}

private const val SMART_LIST = "list"
private const val NAVIGATION_PREFERENCES = "navigation"
private const val LAST_PAGE_KEY = "lastPage"
private const val TASK_VIEW_PREFERENCES = "task_view"
private const val TASK_GROUPING_KEY = "grouping"
private const val TASK_SORTING_KEY = "sorting"
private const val SMART_LIST_PREFERENCES = "smart_lists"

private data class SmartListCard(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val count: Int,
    val onClick: () -> Unit,
)

private fun sharedTextFromIntent(intent: Intent?): String? {
    if (intent?.action != Intent.ACTION_SEND) return null
    return intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        ?.trim()
        ?.takeIf(String::isNotEmpty)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BListApp(
    sharedText: String?,
    onSharedTextConsumed: () -> Unit,
    model: TaskViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences(NAVIGATION_PREFERENCES, Context.MODE_PRIVATE)
    }
    val lastPage = remember(preferences) {
        preferences.getString(LAST_PAGE_KEY, "lists")
            ?.replace("smartView=today", "smartView=scheduled")
            ?.takeIf { it == "lists" || it.startsWith("detail/") }
            ?: "lists"
    }
    val lists by model.lists.collectAsState()
    LaunchedEffect(sharedText, lists) {
        val text = sharedText?.trim()?.takeIf(String::isNotEmpty)
        val inbox = lists.firstOrNull { it.isInbox }
        if (text != null && inbox != null) {
            model.dao.insertAtTop(
                TaskItem(
                    listId = inbox.id,
                    title = capitalizeSentences(text.replace(Regex("\\s+"), " ")),
                ),
            )
            onSharedTextConsumed()
        }
    }
    DisposableEffect(navController, preferences) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, arguments ->
            val page = when (destination.route) {
                "lists" -> "lists"
                "detail/{listId}?smartView={smartView}" -> {
                    val id = arguments?.getLong("listId")
                    id?.let { "detail/$it?smartView=${arguments.getString("smartView") ?: SMART_LIST}" } ?: "lists"
                }
                else -> null
            }
            if (page != null) preferences.edit().putString(LAST_PAGE_KEY, page).apply()
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    LaunchedEffect(navController, lastPage) {
        if (lastPage != "lists" && navController.currentDestination?.route == "lists") {
            navController.navigate(lastPage)
        }
    }
    NavHost(
        navController = navController,
        startDestination = "lists",
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300),
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300),
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300),
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300),
            )
        },
    ) {
        composable("lists") {
            AllListsScreen(model, lists) { id, smart ->
                navController.navigate("detail/$id?smartView=$smart")
            }
        }
        composable(
            route = "detail/{listId}?smartView={smartView}",
            arguments = listOf(
                navArgument("listId") { type = NavType.LongType },
                navArgument("smartView") { type = NavType.StringType; defaultValue = SMART_LIST },
            ),
        ) { entry ->
            val id = entry.arguments?.getLong("listId") ?: -1L
            val smart = entry.arguments?.getString("smartView") ?: SMART_LIST
            TaskListDetailScreen(
                model = model,
                listId = id.takeIf { it > 0 },
                smartView = smart,
                lists = lists,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
private fun AllListsScreen(
    model: TaskViewModel,
    lists: List<TaskList>,
    onOpenList: (Long, String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val snackbar = remember { SnackbarHostState() }
    val smartListPreferences = remember(context) {
        context.getSharedPreferences(SMART_LIST_PREFERENCES, Context.MODE_PRIVATE)
    }
    LaunchedEffect(model) {
        val failedReminders = ReminderScheduler.rescheduleAll(context, model.dao)
        if (failedReminders > 0) {
            snackbar.showSnackbar("Some due notifications could not be scheduled. Check exact-alarm access.")
        }
    }
    var creatingList by remember { mutableStateOf(false) }
    var homeMenuExpanded by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val createBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            try {
                val (dbLists, tasks, subtasks) = model.getBackupData()
                val json = JSONObject().put("version", 4)
                json.put("lists", JSONArray().apply {
                    dbLists.forEach { put(JSONObject().put("id", it.id).put("name", it.name).put("iconName", it.iconName).put("sortOrder", it.sortOrder).put("isInbox", it.isInbox)) }
                })
                json.put("tasks", JSONArray().apply {
                    tasks.forEach {
                        put(JSONObject().put("id", it.id).put("listId", it.listId).put("title", it.title).put("notes", it.notes)
                            .put("isCompleted", it.isCompleted).put("isStarred", it.isStarred).put("dueDate", it.dueDate)
                            .put("sortOrder", it.sortOrder).put("createdAt", it.createdAt)
                            .put("hasDueTime", it.hasDueTime).put("isUpNext", it.isUpNext))
                    }
                })
                json.put("subtasks", JSONArray().apply {
                    subtasks.forEach {
                        put(JSONObject().put("id", it.id).put("taskId", it.taskId).put("title", it.title)
                            .put("isCompleted", it.isCompleted).put("sortOrder", it.sortOrder))
                    }
                })
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json.toString(2)) }
                    ?: error("Could not write backup")
                snackbar.showSnackbar("Backup saved")
            } catch (error: Exception) {
                snackbar.showSnackbar("Could not create backup: ${error.message ?: "write failed"}")
            }
        }
    }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read backup")
                val root = JSONObject(json)
                val restoredLists = root.getJSONArray("lists").let { array ->
                    (0 until array.length()).map { i ->
                        val obj = array.getJSONObject(i)
                        TaskList(obj.getLong("id"), obj.getString("name"), obj.optString("iconName").takeUnless { it == "null" || it.isBlank() }, obj.getInt("sortOrder"), obj.getBoolean("isInbox"))
                    }
                }
                val restoredTasks = root.getJSONArray("tasks").let { array ->
                    (0 until array.length()).map { i ->
                        val obj = array.getJSONObject(i)
                        val dueDate = obj.optLong("dueDate").takeIf { !obj.isNull("dueDate") }
                        val legacyMinute = obj.optInt("reminderMinuteOfDay")
                            .takeUnless { obj.isNull("reminderMinuteOfDay") }
                            ?.takeIf { it in 0 until 24 * 60 }
                        val hasDueTime = if (obj.has("hasDueTime")) obj.optBoolean("hasDueTime") else legacyMinute != null
                        val restoredDueDate = if (legacyMinute != null && !obj.has("hasDueTime") && dueDate != null) {
                            DueDateTime.combine(dueDate, legacyMinute / 60, legacyMinute % 60)
                        } else {
                            dueDate
                        }
                        TaskItem(obj.getLong("id"), obj.getLong("listId"), capitalizeSentences(obj.getString("title")), obj.optString("notes").takeUnless { it == "null" }?.let(::capitalizeSentences),
                            obj.getBoolean("isCompleted"), obj.optBoolean("isStarred"), restoredDueDate,
                            obj.getInt("sortOrder"), obj.getLong("createdAt"), obj.optLong("deletedAt").takeIf { !obj.isNull("deletedAt") },
                            hasDueTime, obj.optBoolean("isUpNext"))
                    }
                }
                val restoredSubtasks = if (root.has("subtasks")) {
                    root.getJSONArray("subtasks").let { array ->
                        (0 until array.length()).map { i ->
                            val obj = array.getJSONObject(i)
                            Subtask(
                                id = obj.getString("id"),
                                taskId = obj.getLong("taskId"),
                                title = obj.getString("title"),
                                isCompleted = obj.getBoolean("isCompleted"),
                                sortOrder = obj.getInt("sortOrder"),
                            )
                        }
                    }
                } else {
                    emptyList()
                }
                require(restoredLists.any { it.isInbox }) { "Backup must contain Inbox" }
                model.dao.getAllTasksIncludingCompleted().forEach {
                    ReminderScheduler.cancel(context, it.id)
                }
                model.replaceBackup(restoredLists, restoredTasks, restoredSubtasks)
                val failedReminders = ReminderScheduler.rescheduleAll(context, model.dao)
                snackbar.showSnackbar(
                    if (failedReminders == 0) "Backup restored"
                    else "Backup restored, but some due notifications could not be scheduled.",
                )
            } catch (error: Exception) {
                snackbar.showSnackbar("Could not restore backup: ${error.message ?: "invalid file"}")
            }
        }
    }

    val inbox = lists.firstOrNull { it.isInbox }
    val inboxCount by (inbox?.let { model.dao.observeActiveCount(it.id) } ?: model.dao.observeAllActiveCount()).collectAsState(initial = 0)
    val starredCount by model.dao.observeStarredCount().collectAsState(initial = 0)
    val upNextCount by model.dao.observeUpNextCount().collectAsState(initial = 0)
    val scheduledCount by model.dao.observeScheduledCount().collectAsState(initial = 0)
    val completedCount by model.dao.observeCompletedCount().collectAsState(initial = 0)
    val allCount by model.dao.observeAllActiveCount().collectAsState(initial = 0)
    val smartListCards = listOf(
        SmartListCard("up_next", "Up Next", Icons.Rounded.PlayArrow, upNextCount) {
            onOpenList(-1, "up_next")
        },
        SmartListCard("inbox", "Inbox", Icons.Rounded.Inbox, inboxCount) {
            inbox?.let { onOpenList(it.id, SMART_LIST) }
        },
        SmartListCard("star", "Star", Icons.Rounded.Star, starredCount) {
            onOpenList(-1, "starred")
        },
        SmartListCard("scheduled", "Scheduled", Icons.Rounded.CalendarMonth, scheduledCount) {
            onOpenList(-1, "scheduled")
        },
        SmartListCard("all", "All", Icons.AutoMirrored.Rounded.List, allCount) {
            onOpenList(-1, "all")
        },
        SmartListCard("completed", "Completed", Icons.Rounded.CheckCircle, completedCount) {
            onOpenList(-1, "completed")
        },
    )
    var visibleSmartLists by remember(smartListPreferences) {
        mutableStateOf(
            smartListCards
                .filter {
                    val legacyToday = if (it.key == "scheduled") {
                        smartListPreferences.getBoolean("show_today", true)
                    } else {
                        true
                    }
                    smartListPreferences.getBoolean("show_${it.key}", legacyToday)
                }
                .map { it.key }
                .toSet(),
        )
    }
    var showIfNotEmptySmartLists by remember(smartListPreferences) {
        mutableStateOf(
            smartListCards
                .filter { smartListPreferences.getBoolean("show_if_not_empty_${it.key}", false) }
                .map { it.key }
                .toSet(),
        )
    }
    var smartListSettingsOpen by remember { mutableStateOf(false) }
    var orderedLists by remember(lists) { mutableStateOf(lists.filterNot { it.isInbox }) }
    val visibleLists = orderedLists.filter { it.name.contains(query, ignoreCase = true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        snackbarHost = { 
            Box(modifier = Modifier.padding(16.dp)) {
                SnackbarHost(snackbar)
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    if (searchOpen) {
                        OutlinedTextField(query, { query = it }, singleLine = true, placeholder = { Text("Search lists") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                actions = {
                    TopBarIconButton(
                        onClick = { searchOpen = !searchOpen; query = "" },
                        tooltip = "Search lists",
                    ) { Icon(Icons.Rounded.Search, "Search lists") }
                    TopBarIconButton(
                        onClick = { smartListSettingsOpen = true },
                        tooltip = "Smart list settings",
                    ) { Icon(Icons.Rounded.Tune, "Smart list settings") }
                    Box {
                        TopBarIconButton(
                            onClick = { homeMenuExpanded = true },
                            tooltip = "More options",
                        ) { Icon(Icons.Rounded.MoreVert, "More options") }
                        DropdownMenu(
                            expanded = homeMenuExpanded,
                            onDismissRequest = { homeMenuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.Cloud, null) },
                                text = { Text("Back up lists") },
                                onClick = {
                                    homeMenuExpanded = false
                                    createBackup.launch("b-list-backup.json")
                                },
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.Folder, null) },
                                text = { Text("Restore backup") },
                                onClick = {
                                    homeMenuExpanded = false
                                    openBackup.launch(arrayOf("application/json", "text/*"))
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creatingList = true },
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("New List") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val displayedSmartLists = smartListCards.filter {
                it.key in visibleSmartLists && (it.key !in showIfNotEmptySmartLists || it.count > 0)
            }
            if (displayedSmartLists.isNotEmpty()) {
                item(key = "smart-views") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        displayedSmartLists.forEach { card ->
                            SmartListRow(card.label, card.icon, card.count, Modifier.fillMaxWidth(), card.onClick)
                        }
                    }
                }
            }
            item(key = "my-lists-divider") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }
            items(visibleLists, key = { list -> "list-${list.id}" }) { list ->
                val count by model.dao.observeActiveCount(list.id).collectAsState(initial = 0)
                var dragging by remember(list.id) { mutableStateOf(false) }
                val containerColor by animateColorAsState(
                    targetValue = if (dragging) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "list drag surface",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(containerColor)
                        .combinedClickable(onClick = { onOpenList(list.id, SMART_LIST) })
                        .pointerInput(list.id) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (down.isConsumed) return@awaitEachGesture
                                val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                                longPress.consume()

                                var verticalMovement = 0f
                                val dragThreshold = 48.dp.toPx()
                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            change.consume()
                                            break
                                        }
                                        val delta = change.positionChange()
                                        verticalMovement += delta.y
                                        if (abs(verticalMovement) > viewConfiguration.touchSlop) dragging = true
                                        while (verticalMovement >= dragThreshold) {
                                            val index = orderedLists.indexOfFirst { it.id == list.id }
                                            if (index >= 0 && index < orderedLists.lastIndex) {
                                                orderedLists = orderedLists.toMutableList().apply { add(index + 1, removeAt(index)) }.also { movedLists ->
                                                    scope.launch { model.dao.reorderLists(movedLists.map { it.id }) }
                                                }
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                            }
                                            verticalMovement -= dragThreshold
                                        }
                                        while (verticalMovement <= -dragThreshold) {
                                            val index = orderedLists.indexOfFirst { it.id == list.id }
                                            if (index > 0) {
                                                orderedLists = orderedLists.toMutableList().apply { add(index - 1, removeAt(index)) }.also { movedLists ->
                                                    scope.launch { model.dao.reorderLists(movedLists.map { it.id }) }
                                                }
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                            }
                                            verticalMovement += dragThreshold
                                        }
                                        change.consume()
                                    }
                                } finally {
                                    dragging = false
                                }
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(listIcon(list.iconName), null, tint = listTint(list.iconName))
                    Spacer(Modifier.width(12.dp))
                    Text(list.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (count > 0) {
                        Spacer(Modifier.width(12.dp))
                        CountBadge(count)
                    }
                }
            }
        }
    }
    if (creatingList) {
        CreateListDialog(
            onDismiss = { creatingList = false },
            onCreate = { name, icon -> model.dao.insertList(TaskList(name = name, iconName = icon, sortOrder = lists.size)) },
        )
    }
    if (smartListSettingsOpen) {
        ModalBottomSheet(
            onDismissRequest = { smartListSettingsOpen = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Smart list visibility", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { smartListSettingsOpen = false }) { Text("Done") }
                }
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    smartListCards.forEach { card ->
                        val visibility = when {
                            card.key !in visibleSmartLists -> "never"
                            card.key in showIfNotEmptySmartLists -> "if_not_empty"
                            else -> "always"
                        }
                        fun setVisibility(next: String) {
                            val visible = next != "never"
                            val showIfNotEmpty = next == "if_not_empty"
                            visibleSmartLists = if (visible) {
                                visibleSmartLists + card.key
                            } else {
                                visibleSmartLists - card.key
                            }
                            showIfNotEmptySmartLists = if (showIfNotEmpty) {
                                showIfNotEmptySmartLists + card.key
                            } else {
                                showIfNotEmptySmartLists - card.key
                            }
                            smartListPreferences.edit()
                                .putBoolean("show_${card.key}", visible)
                                .putBoolean("show_if_not_empty_${card.key}", showIfNotEmpty)
                                .apply()
                        }
                        Column {
                            Text(card.label, style = MaterialTheme.typography.titleSmall)
                            ConnectedToggleButtonGroup(
                                selected = visibility,
                                options = listOf(
                                    Triple("never", "Never", null),
                                    Triple("if_not_empty", "Not empty", null),
                                    Triple("always", "Always", null),
                                ),
                                onSelect = ::setVisibility,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ConnectedToggleButtonGroup(
    selected: String,
    options: List<Triple<String, String, ImageVector?>>,
    onSelect: (String) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, (value, label, icon) ->
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = selected == value,
                onCheckedChange = { checked -> if (checked) onSelect(value) },
                modifier = Modifier.weight(1f),
                shapes = shapes,
            ) {
                if (icon != null) {
                    Icon(icon, null)
                    Spacer(Modifier.width(6.dp))
                }
                Text(label)
            }
        }
    }
}

@Composable
private fun SmartListRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        if (count > 0) {
            Spacer(Modifier.width(12.dp))
            CountBadge(count)
        }
    }
}

@Composable
private fun CountBadge(count: Int) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
        Text(count.toString(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
private fun TaskListDetailScreen(
    model: TaskViewModel,
    listId: Long?,
    smartView: String,
    lists: List<TaskList>,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val hapticFeedback = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val suggestionsListState = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
    val detailUpdateMutex = remember { Mutex() }
    var pendingUndo by remember { mutableStateOf<PendingUndo?>(null) }
    val currentPendingUndo = rememberUpdatedState(pendingUndo)
    val inbox = lists.firstOrNull { it.isInbox }
    val realListId = listId ?: inbox?.id
    val taskViewPreferences = remember(context) {
        context.getSharedPreferences(TASK_VIEW_PREFERENCES, Context.MODE_PRIVATE)
    }
    val viewPreferenceKey = if (smartView == SMART_LIST) {
        realListId?.let { "list-$it" } ?: "smart-list"
    } else {
        "smart-$smartView"
    }
    val groupingPreferenceKey = "$viewPreferenceKey-$TASK_GROUPING_KEY"
    val sortingPreferenceKey = "$viewPreferenceKey-$TASK_SORTING_KEY"
    var taskGrouping by remember(taskViewPreferences, groupingPreferenceKey) {
        val defaultGrouping = if (smartView == "scheduled") "due_date" else "none"
        val savedGrouping = taskViewPreferences.getString(groupingPreferenceKey, defaultGrouping) ?: defaultGrouping
        val normalizedGrouping = when (smartView) {
            "up_next" -> if (savedGrouping == "up_next") "list" else savedGrouping
            "starred" -> if (savedGrouping == "starred") "list" else savedGrouping
            else -> savedGrouping
        }
        if (normalizedGrouping != savedGrouping) {
            taskViewPreferences.edit().putString(groupingPreferenceKey, normalizedGrouping).apply()
        }
        mutableStateOf(normalizedGrouping)
    }
    var taskSorting by remember(taskViewPreferences, sortingPreferenceKey) {
        mutableStateOf(taskViewPreferences.getString(sortingPreferenceKey, "manual") ?: "manual")
    }
    val currentList = lists.firstOrNull { it.id == realListId }
    val canManageList = smartView == SMART_LIST && currentList != null && !currentList.isInbox
    val taskFlow = remember(realListId, smartView) { model.tasks(realListId, smartView) }
    val tasks by taskFlow.collectAsState(initial = emptyList())
    val allTasks by remember(model.dao) { model.dao.observeAllTasks() }.collectAsState(initial = emptyList())
    val subtaskCounts by remember(model.dao) { model.dao.observeSubtaskCounts() }.collectAsState(initial = emptyList())
    val countsByTask = remember(subtaskCounts) { subtaskCounts.associateBy { it.taskId } }
    val title = when (smartView) {
        "starred" -> "Star"
        "up_next" -> "Up Next"
        "scheduled" -> "Scheduled"
        "completed" -> "Completed"
        "all" -> "All"
        else -> lists.firstOrNull { it.id == realListId }?.name ?: "Inbox"
    }
    var input by rememberSaveable { mutableStateOf("") }
    var entryVisible by rememberSaveable { mutableStateOf(false) }
    var preStar by rememberSaveable { mutableStateOf(smartView == "starred") }
    var preUpNext by rememberSaveable { mutableStateOf(smartView == "up_next") }
    var preDate by rememberSaveable { mutableStateOf(smartView == "scheduled") }
    var entryDueDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var dateDialog by remember { mutableStateOf(false) }
    var entryTimeDialog by remember { mutableStateOf(false) }
    var pendingEntryDate by remember { mutableStateOf<Long?>(null) }
    var bulkDateDialog by remember { mutableStateOf(false) }
    var bulkTimeDialog by remember { mutableStateOf(false) }
    var pendingBulkDate by remember { mutableStateOf<Long?>(null) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var editing by remember { mutableStateOf<TaskItem?>(null) }
    var moveTaskIds by remember { mutableStateOf<List<Long>?>(null) }
    var showCompleted by rememberSaveable { mutableStateOf(false) }
    var listMenuExpanded by remember { mutableStateOf(false) }
    var viewOptionsDialog by remember { mutableStateOf(false) }
    var editingListDetails by remember { mutableStateOf(false) }
    var confirmingListDelete by remember { mutableStateOf(false) }
    var suggestionsOpen by remember { mutableStateOf(false) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var editedListName by remember { mutableStateOf("") }
    var editedListIcon by remember { mutableStateOf("folder") }
    val isSelection = selectedIds.isNotEmpty()
    BackHandler(enabled = isSelection) { selectedIds = emptySet() }
    val visibleTasks = remember(tasks, searchQuery) {
        tasks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.notes?.contains(searchQuery, ignoreCase = true) == true
        }
    }
    val completed = if (smartView == "completed") emptyList() else visibleTasks.filter { it.isCompleted }
    val active = if (smartView == "completed") visibleTasks else visibleTasks.filterNot { it.isCompleted }
    val todayStart = model.todayStart()
    val tomorrowDateOnlyStart = model.tomorrowDateOnlyStart()
    val activeSections = remember(active, taskGrouping, taskSorting, todayStart, tomorrowDateOnlyStart, lists) {
        groupTasks(active, taskGrouping, taskSorting, todayStart, tomorrowDateOnlyStart, lists)
    }
    val sortedCompleted = remember(completed, taskSorting) {
        sortTaskItems(completed, taskSorting)
    }
    val suggestionTasks = remember(allTasks, todayStart) {
        val recentTaskCutoff = LocalDate.now().minusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        allTasks
            .filterNot { it.isUpNext || it.isCompleted }
            .sortedWith(
                compareBy<TaskItem> {
                    when {
                        it.dueDate != null && DueDateTime.dateOnlyMillis(it.dueDate, it.hasDueTime) == todayStart -> 0
                        it.isStarred -> 1
                        it.createdAt >= recentTaskCutoff -> 2
                        it.dueDate != null -> 3
                        else -> 4
                    }
                }.thenBy { it.dueDate ?: Long.MAX_VALUE }
                    .thenByDescending { it.createdAt },
            )
    }

    fun restorePendingUndo() {
        val undo = currentPendingUndo.value ?: return
        pendingUndo = null
        scope.launch {
            val restored = model.dao.setDeletedAt(undo.ids, null)
            undo.ids.forEach { ReminderScheduler.rescheduleTask(context, model.dao, it) }
            if (restored != undo.ids.size) {
                snackbar.showSnackbar("Some tasks could not be restored.")
            }
        }
    }

    fun scheduleHardDelete(ids: List<Long>) {
        scope.launch {
            delay(5000)
            model.dao.hardDeleteTasks(ids)
        }
    }

    fun insertLines(raw: String) {
        val lines = raw.split('\n').map(String::trim).filter(String::isNotEmpty)
        if (lines.isEmpty()) return
        scope.launch {
            val target = if (smartView == "list") realListId else inbox?.id
            if (target == null) {
                snackbar.showSnackbar("Inbox is not ready yet")
                return@launch
            }
            val due = if (preDate || smartView == "scheduled") {
                entryDueDate ?: DueDateTime.combine(model.todayStart(), 9, 0)
            } else {
                null
            }
            var unscheduledDueDate = false
            lines.asReversed().forEach {
                val task = TaskItem(
                    listId = target,
                    title = capitalizeSentences(it),
                    isStarred = preStar || smartView == "starred",
                    dueDate = due,
                    hasDueTime = due != null,
                    isUpNext = preUpNext || smartView == "up_next",
                )
                val id = model.dao.insertAtTop(task)
                if (due != null && !ReminderScheduler.schedule(context, task.copy(id = id))) {
                    unscheduledDueDate = true
                }
            }
            if (unscheduledDueDate || (due != null && !NotificationManagerCompat.from(context).areNotificationsEnabled())) {
                snackbar.showSnackbar("Due notification could not be scheduled. Check notification and exact-alarm access.")
            }
            listState.animateScrollToItem(0)
            input = ""
            preStar = smartView == "starred"
            preUpNext = smartView == "up_next"
            preDate = smartView == "scheduled"
            entryDueDate = null
            keyboard?.show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        snackbarHost = {
            Box(modifier = Modifier.padding(16.dp)) {
                SnackbarHost(snackbar) { data ->
                    Snackbar(
                        action = data.visuals.actionLabel?.let { label ->
                            {
                                TextButton(onClick = {
                                    restorePendingUndo()
                                    data.performAction()
                                }) { Text(label) }
                            }
                        },
                        content = { Text(data.visuals.message) },
                    )
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    if (isSelection) Text("${selectedIds.size} selected")
                    else if (searchOpen) OutlinedTextField(
                        searchQuery,
                        { searchQuery = it; if (it.isNotBlank()) showCompleted = true },
                        singleLine = true,
                        placeholder = { Text("Search tasks") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    else Text(
                        title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    TopBarIconButton(
                        onClick = { if (isSelection) selectedIds = emptySet() else onBack() },
                        tooltip = if (isSelection) "Clear selection" else "Back",
                    ) {
                        Icon(
                            if (isSelection) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                            if (isSelection) "Clear selection" else "Back",
                        )
                    }
                },
                actions = {
                    if (isSelection) {
                        TopBarIconButton(
                            onClick = {
                                scope.launch {
                                    val upNext = selectedIds.any { id -> tasks.firstOrNull { it.id == id }?.isUpNext == false }
                                    selectedIds.forEach { id ->
                                        model.dao.setUpNext(id, upNext)
                                    }
                                }
                            },
                            tooltip = "Set selected tasks Up Next",
                        ) { Icon(Icons.Rounded.PlayArrow, "Set selected tasks Up Next") }
                        TopBarIconButton(
                            onClick = {
                                scope.launch {
                                    val starred = selectedIds.any { id -> tasks.firstOrNull { it.id == id }?.isStarred == false }
                                    model.dao.setStarred(selectedIds.toList(), starred)
                                }
                            },
                            tooltip = "Star selected tasks",
                        ) { Icon(Icons.Rounded.Star, "Star selected tasks") }
                        Box {
                            TopBarIconButton(
                                onClick = { listMenuExpanded = true },
                                tooltip = "Selected task actions",
                            ) { Icon(Icons.Rounded.MoreVert, "Selected task actions") }
                            DropdownMenu(
                                expanded = listMenuExpanded,
                                onDismissRequest = { listMenuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(painterResource(R.drawable.select_all), null) },
                                    text = { Text(if (selectedIds.size == visibleTasks.size) "Clear selection" else "Select all") },
                                    onClick = {
                                        listMenuExpanded = false
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedIds = if (selectedIds.size == visibleTasks.size) emptySet() else visibleTasks.map { it.id }.toSet()
                                    },
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                    text = { Text("Set due date") },
                                    onClick = {
                                        listMenuExpanded = false
                                        bulkDateDialog = true
                                    },
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(painterResource(R.drawable.move_item), null) },
                                    text = { Text("Move") },
                                    onClick = {
                                        listMenuExpanded = false
                                        moveTaskIds = selectedIds.toList()
                                    },
                                )
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            null,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        listMenuExpanded = false
                                        val ids = selectedIds.toList()
                                        scope.launch {
                                            model.dao.setDeletedAt(ids, System.currentTimeMillis())
                                            ids.forEach { ReminderScheduler.cancel(context, it) }
                                            selectedIds = emptySet()
                                            pendingUndo = PendingUndo(ids)
                                            val result = snackbar.showSnackbar(
                                                "Tasks deleted",
                                                "Undo",
                                                duration = SnackbarDuration.Long,
                                            )
                                            if (result != SnackbarResult.ActionPerformed) {
                                                pendingUndo = null
                                                scheduleHardDelete(ids)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    } else {
                        TopBarIconButton(
                            onClick = { searchOpen = !searchOpen; searchQuery = ""; if (!searchOpen) keyboard?.hide() },
                            tooltip = "Search tasks",
                        ) { Icon(Icons.Rounded.Search, "Search tasks") }
                        Box {
                            TopBarIconButton(
                                onClick = { listMenuExpanded = true },
                                tooltip = if (canManageList) "List options" else "View options",
                            ) { Icon(Icons.Rounded.MoreVert, if (canManageList) "List options" else "View options") }
                            DropdownMenu(
                                expanded = listMenuExpanded,
                                onDismissRequest = { listMenuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Group and sort") },
                                    onClick = {
                                        listMenuExpanded = false
                                        viewOptionsDialog = true
                                    },
                                )
                                if (canManageList) {
                                    DropdownMenuItem(
                                        text = { Text("Change list name or icon") },
                                        onClick = {
                                            editedListName = currentList.name
                                            editedListIcon = currentList.iconName ?: "folder"
                                            listMenuExpanded = false
                                            editingListDetails = true
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete list") },
                                        onClick = {
                                            listMenuExpanded = false
                                            confirmingListDelete = true
                                        },
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            )
        },
        floatingActionButton = {
            if (!entryVisible && !isSelection && realListId != null && smartView != "completed") {
                FloatingActionButton(onClick = { entryVisible = true }) {
                    Icon(Icons.Rounded.Add, "Add task")
                }
            }
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).pointerInput(entryVisible) {
                detectTapGestures(
                    onTap = { offset ->
                        if (entryVisible && !dateDialog && !entryTimeDialog && offset.y < this.size.height - 200.dp.toPx()) {
                            entryVisible = false
                            keyboard?.hide()
                        }
                    }
                )
            }
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 10.dp,
                    bottom = 180.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (active.isEmpty() && completed.isEmpty()) {
                    item(key = "empty-state") {
                        Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (searchQuery.isNotBlank()) "No matching tasks." else "Nothing here yet. Add a to-do below.", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                } else {
                    activeSections.forEach { section ->
                        section.title?.let { sectionTitle ->
                            item(key = "task-group-${section.key}") {
                                Text(
                                    sectionTitle,
                                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 10.dp, bottom = 2.dp),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        items(section.tasks, key = { it.id }) { task ->
                            TaskRow(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                    placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                    fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                ),
                                task = task,
                                subtaskCount = countsByTask[task.id],
                                source = if (smartView != "list") lists.firstOrNull { it.id == task.listId }?.name else null,
                                selected = task.id in selectedIds,
                                selectionMode = isSelection,
                                onClick = {
                                    if (isSelection) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedIds = selectedIds.toMutableSet().apply { if (task.id in this) remove(task.id) else add(task.id) }
                                    } else editing = task
                                },
                                onLongClick = {
                                    if (task.id !in selectedIds) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedIds = selectedIds + task.id
                                    }
                                },
                                onStar = { scope.launch { model.dao.setStarred(task.id, !task.isStarred) } },
                                onUpNext = {
                                    scope.launch {
                                        model.dao.setUpNext(task.id, !task.isUpNext)
                                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                                    }
                                },
                                onComplete = {
                                    scope.launch {
                                        model.dao.setCompleted(task.id, !task.isCompleted)
                                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                                    }
                                },
                                onDelete = {
                                    scope.launch {
                                        model.dao.setDeletedAt(task.id, System.currentTimeMillis())
                                        ReminderScheduler.cancel(context, task.id)
                                        pendingUndo = PendingUndo(listOf(task.id))
                                        val result = snackbar.showSnackbar(
                                            "Task deleted",
                                            "Undo",
                                            duration = SnackbarDuration.Long,
                                        )
                                        if (result != SnackbarResult.ActionPerformed) {
                                            pendingUndo = null
                                            scheduleHardDelete(listOf(task.id))
                                        }
                                    }
                                },
                                onReorder = { direction ->
                                    if (taskSorting == "manual") {
                                        scope.launch {
                                            reorderTasksWithinSection(
                                                model,
                                                activeSections.flatMap { it.tasks },
                                                section.tasks,
                                                task,
                                                direction,
                                            )
                                        }
                                    }
                                },
                                reorderable = searchQuery.isBlank() && (smartView == "list" || smartView == "up_next" || smartView == "starred") && taskSorting == "manual",
                            )
                        }
                    }
                    if (completed.isNotEmpty()) {
                        item(key = "completed-header") {
                            Surface(
                                modifier = Modifier.fillMaxWidth().combinedClickable(onClick = { showCompleted = !showCompleted }),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                            ) {
                                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${if (showCompleted) "Hide" else "Show"} Completed (${completed.size})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                                    Icon(if (showCompleted) Icons.Rounded.Close else Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        if (showCompleted) items(sortedCompleted, key = { it.id }) { task ->
                            TaskRow(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                    placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                    fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                ),
                                task = task,
                                subtaskCount = countsByTask[task.id],
                                source = if (smartView != "list") lists.firstOrNull { it.id == task.listId }?.name else null,
                                selected = task.id in selectedIds,
                                selectionMode = isSelection,
                                onClick = {
                                    if (isSelection) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedIds = selectedIds.toMutableSet().apply { if (task.id in this) remove(task.id) else add(task.id) }
                                    } else editing = task
                                },
                                onLongClick = {
                                    if (task.id !in selectedIds) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedIds = selectedIds + task.id
                                    }
                                },
                                onStar = { scope.launch { model.dao.setStarred(task.id, !task.isStarred) } },
                                onUpNext = {
                                    scope.launch {
                                        model.dao.setUpNext(task.id, !task.isUpNext)
                                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                                    }
                                },
                                onComplete = {
                                    scope.launch {
                                        model.dao.setCompleted(task.id, !task.isCompleted)
                                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                                    }
                                },
                                onDelete = {
                                    scope.launch {
                                        model.dao.setDeletedAt(task.id, System.currentTimeMillis())
                                        ReminderScheduler.cancel(context, task.id)
                                        pendingUndo = PendingUndo(listOf(task.id))
                                        val result = snackbar.showSnackbar(
                                            "Task deleted",
                                            "Undo",
                                            duration = SnackbarDuration.Long,
                                        )
                                        if (result != SnackbarResult.ActionPerformed) {
                                            pendingUndo = null
                                            scheduleHardDelete(listOf(task.id))
                                        }
                                    }
                                },
                                onReorder = {},
                                reorderable = false,
                            )
                        }
                    }
                }
            }
            if (smartView == "up_next" && !entryVisible && !isSelection) {
                ExtendedFloatingActionButton(
                    onClick = { suggestionsOpen = true },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                    icon = { Icon(Icons.Rounded.Lightbulb, null) },
                    text = { Text("Suggestions") },
                )
            }
            if (entryVisible && !isSelection && smartView != "completed") {
                AnimatedVisibility(
                    visible = entryVisible,
                    enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                        expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
                    exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                        shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    EntryBar(
                        value = input,
                        onValueChange = { value ->
                            if ('\n' in value) {
                                val lines = value.split('\n')
                                input = lines.last()
                                insertLines(lines.dropLast(1).joinToString("\n"))
                            } else input = value
                        },
                        dated = preDate || entryDueDate != null,
                        onDateToggle = {
                            if (preDate || entryDueDate != null) {
                                preDate = false
                                entryDueDate = null
                            } else dateDialog = true
                        },
                        onSubmit = { insertLines(input) },
                        onClose = {
                            if (!dateDialog && !entryTimeDialog) {
                                entryVisible = false
                                keyboard?.hide()
                            }
                        },
                        enabled = !isSelection && realListId != null,
                    )
                }
            }
        }
    }

    if (editingListDetails && currentList != null) {
        AlertDialog(
            onDismissRequest = { editingListDetails = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            title = { Text("Change list name or icon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editedListName,
                        onValueChange = { editedListName = it },
                        label = { Text("List name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().imePadding(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    )
                    ListIconPicker(selected = editedListIcon, onSelect = { editedListIcon = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = capitalizeSentences(editedListName.trim())
                    if (name.isNotEmpty()) scope.launch {
                        model.dao.updateListDetails(currentList.id, name, editedListIcon)
                        editingListDetails = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingListDetails = false }) { Text("Cancel") } },
        )
    }
    if (confirmingListDelete && currentList != null) {
        AlertDialog(
            onDismissRequest = { confirmingListDelete = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            title = { Text("Delete list?") },
            text = { Text("\"${currentList.name}\" and its tasks will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        model.dao.getAllTasksIncludingCompleted()
                            .filter { it.listId == currentList.id }
                            .forEach { ReminderScheduler.cancel(context, it.id) }
                        model.dao.deleteList(currentList.id)
                        confirmingListDelete = false
                        onBack()
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmingListDelete = false }) { Text("Cancel") } },
        )
    }

    if (dateDialog) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = model.todayStart())
        DatePickerDialog(
            onDismissRequest = { dateDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    pendingEntryDate = dateState.selectedDateMillis
                    dateDialog = false
                    if (pendingEntryDate != null) entryTimeDialog = true
                }) { Text("Set date") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        entryDueDate = null
                        pendingEntryDate = null
                        preDate = false
                        dateDialog = false
                    }) { Text("Clear") }
                    TextButton(onClick = { dateDialog = false }) { Text("Cancel") }
                }
            },
        ) { DatePicker(state = dateState) }
    }
    if (bulkDateDialog) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = model.todayStart())
        DatePickerDialog(
            onDismissRequest = { bulkDateDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    pendingBulkDate = dateState.selectedDateMillis
                    bulkDateDialog = false
                    if (pendingBulkDate != null) bulkTimeDialog = true
                }) { Text("Set date") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val ids = selectedIds.toList()
                        scope.launch {
                            model.dao.setDueDate(ids, null, hasDueTime = false)
                            ids.forEach { ReminderScheduler.rescheduleTask(context, model.dao, it) }
                            selectedIds = emptySet()
                        }
                        pendingBulkDate = null
                        bulkDateDialog = false
                    }) { Text("Clear") }
                    TextButton(onClick = { bulkDateDialog = false }) { Text("Cancel") }
                }
            },
        ) { DatePicker(state = dateState) }
    }
    if (entryTimeDialog) {
        val timePicker = rememberTimePickerState(initialHour = 9, initialMinute = 0, is24Hour = false)
        AlertDialog(
            onDismissRequest = { entryTimeDialog = false },
            title = { Text("Due time") },
            text = { TimePicker(state = timePicker) },
            confirmButton = {
                TextButton(onClick = {
                    entryDueDate = pendingEntryDate?.let {
                        DueDateTime.combine(it, timePicker.hour, timePicker.minute)
                    }
                    preDate = entryDueDate != null
                    entryTimeDialog = false
                }) { Text("Set time") }
            },
            dismissButton = { TextButton(onClick = { entryTimeDialog = false }) { Text("Cancel") } },
        )
    }
    if (bulkTimeDialog) {
        val timePicker = rememberTimePickerState(initialHour = 9, initialMinute = 0, is24Hour = false)
        AlertDialog(
            onDismissRequest = { bulkTimeDialog = false },
            title = { Text("Due time") },
            text = { TimePicker(state = timePicker) },
            confirmButton = {
                TextButton(onClick = {
                    val dueDate = pendingBulkDate?.let {
                        DueDateTime.combine(it, timePicker.hour, timePicker.minute)
                    }
                    if (dueDate != null) scope.launch {
                        val ids = selectedIds.toList()
                        model.dao.setDueDate(ids, dueDate, hasDueTime = true)
                        var remindersScheduled = true
                        ids.forEach {
                            if (!ReminderScheduler.rescheduleTask(context, model.dao, it)) remindersScheduled = false
                        }
                        if (!remindersScheduled) {
                            snackbar.showSnackbar("Some due notifications could not be scheduled. Check exact-alarm access.")
                        } else if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                            snackbar.showSnackbar("Due times were saved, but notifications are disabled.")
                        }
                        selectedIds = emptySet()
                    }
                    bulkTimeDialog = false
                }) { Text("Set time") }
            },
            dismissButton = { TextButton(onClick = { bulkTimeDialog = false }) { Text("Cancel") } },
        )
    }
    if (viewOptionsDialog) {
        ModalBottomSheet(
            onDismissRequest = { viewOptionsDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Group and sort tasks", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { viewOptionsDialog = false }) { Text("Done") }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Group By", style = MaterialTheme.typography.titleSmall)
                    ConnectedToggleButtonGroup(
                        selected = taskGrouping,
                        options = if (smartView == "all") {
                            listOf(
                                Triple("list", "List", null),
                                Triple("up_next", "Up Next", null),
                                Triple("starred", "Star", null),
                                Triple("due_date", "Due", null),
                            )
                        } else if (smartView == "up_next") {
                            listOf(
                                Triple("none", "None", null),
                                Triple("list", "List", null),
                                Triple("starred", "Star", null),
                                Triple("due_date", "Due", null),
                            )
                        } else if (smartView == "starred") {
                            listOf(
                                Triple("none", "None", null),
                                Triple("list", "List", null),
                                Triple("up_next", "Up Next", null),
                                Triple("due_date", "Due", null),
                            )
                        } else {
                            listOf(
                                Triple("none", "None", null),
                                Triple("up_next", "Up Next", null),
                                Triple("starred", "Star", null),
                                Triple("due_date", "Due", null),
                            )
                        },
                        onSelect = {
                            taskGrouping = it
                            taskViewPreferences.edit().putString(groupingPreferenceKey, it).apply()
                        },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sort By", style = MaterialTheme.typography.titleSmall)
                    ConnectedToggleButtonGroup(
                        selected = taskSorting,
                        options = listOf(
                            Triple("manual", "Manual", null),
                            Triple("due_date", "Due", null),
                            Triple("title", "A-Z", null),
                        ),
                        onSelect = {
                            taskSorting = it
                            taskViewPreferences.edit().putString(sortingPreferenceKey, it).apply()
                        },
                    )
                }
            }
        }
    }
    val detailContent: @Composable (TaskItem) -> Unit = { task ->
        TaskDetailContent(
            task = task,
            lists = lists,
            model = model,
            onTitleChange = { title ->
                scope.launch {
                    detailUpdateMutex.withLock { model.dao.setTitle(task.id, title) }
                }
            },
            onNotesChange = { notes ->
                scope.launch {
                    detailUpdateMutex.withLock { model.dao.setNotes(task.id, notes) }
                }
            },
            onStarChange = { starred ->
                scope.launch {
                    detailUpdateMutex.withLock { model.dao.setStarred(task.id, starred) }
                }
            },
            onUpNextChange = { upNext ->
                scope.launch {
                    detailUpdateMutex.withLock { model.dao.setUpNext(task.id, upNext) }
                }
            },
            onCompleteChange = { completed ->
                scope.launch {
                    detailUpdateMutex.withLock {
                        model.dao.setCompleted(task.id, completed)
                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                    }
                }
            },
            onDueChange = { dueDate, hasDueTime ->
                scope.launch {
                    val scheduled = detailUpdateMutex.withLock {
                        model.dao.setDueDate(listOf(task.id), dueDate, hasDueTime)
                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                    }
                    if (hasDueTime && !scheduled) {
                        snackbar.showSnackbar("Due notification was not scheduled. Check its time and exact-alarm access.")
                    }
                }
            },
            onMove = { id ->
                scope.launch {
                    detailUpdateMutex.withLock { model.dao.moveTask(task.id, id, 0) }
                }
            },
            onCreateListAndMove = { name, icon ->
                detailUpdateMutex.withLock {
                    model.dao.createListAndMoveTasks(TaskList(name = name, iconName = icon, sortOrder = lists.size), listOf(task.id))
                }
            },
            onDelete = {
                scope.launch {
                    detailUpdateMutex.withLock {
                        model.dao.setDeletedAt(task.id, System.currentTimeMillis())
                        ReminderScheduler.cancel(context, task.id)
                    }
                    editing = null
                    pendingUndo = PendingUndo(listOf(task.id))
                    val result = snackbar.showSnackbar(
                        "Task deleted",
                        "Undo",
                        duration = SnackbarDuration.Long,
                    )
                    if (result != SnackbarResult.ActionPerformed) {
                        pendingUndo = null
                        scheduleHardDelete(listOf(task.id))
                    }
                }
            },
        )
    }
    if (suggestionsOpen || editing != null) {
        ModalBottomSheet(
            onDismissRequest = { editing = null; suggestionsOpen = false },
            modifier = Modifier.imePadding(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            if (suggestionsOpen) {
                val backProgress = remember { Animatable(0f) }
                var backDirection by remember { mutableStateOf(1f) }
                val backSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
                PredictiveBackHandler(enabled = editing != null) { progress ->
                    try {
                        progress.collect {
                            backDirection = if (it.swipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                            backProgress.snapTo(it.progress)
                        }
                        editing = null
                        backProgress.snapTo(0f)
                    } catch (cancelled: CancellationException) {
                        withContext(NonCancellable) { backProgress.animateTo(0f, backSpec) }
                        throw cancelled
                    }
                }
                BoxWithConstraints {
                    val width = constraints.maxWidth
                    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                    AnimatedContent(
                        targetState = editing,
                        transitionSpec = {
                            val direction = if (targetState == null) {
                                AnimatedContentTransitionScope.SlideDirection.End
                            } else {
                                AnimatedContentTransitionScope.SlideDirection.Start
                            }
                            (slideIntoContainer(direction, spatialSpec) + fadeIn(effectsSpec)) togetherWith
                                (slideOutOfContainer(direction, spatialSpec) + fadeOut(effectsSpec))
                        },
                        label = "Suggestions and task details",
                    ) { selectedTask ->
                        if (selectedTask == null) {
                            SuggestionsContent(
                                tasks = suggestionTasks,
                                lists = lists,
                                subtaskCounts = countsByTask,
                                listState = suggestionsListState,
                                onEdit = { editing = it },
                                onAddUpNext = { task ->
                                    scope.launch {
                                        model.dao.setUpNext(task.id, true)
                                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                                    }
                                },
                                onComplete = { task ->
                                    scope.launch {
                                        model.dao.setCompleted(task.id, !task.isCompleted)
                                        ReminderScheduler.rescheduleTask(context, model.dao, task.id)
                                    }
                                },
                                onDelete = { task ->
                                    scope.launch {
                                        model.dao.setDeletedAt(task.id, System.currentTimeMillis())
                                        ReminderScheduler.cancel(context, task.id)
                                        pendingUndo = PendingUndo(listOf(task.id))
                                        val result = snackbar.showSnackbar(
                                            "Task deleted",
                                            "Undo",
                                            duration = SnackbarDuration.Long,
                                        )
                                        if (result != SnackbarResult.ActionPerformed) {
                                            pendingUndo = null
                                            scheduleHardDelete(listOf(task.id))
                                        }
                                    }
                                },
                            )
                        } else {
                            Box(Modifier.offset { IntOffset((width * backProgress.value * backDirection * 0.1f).toInt(), 0) }) {
                                detailContent(selectedTask)
                            }
                        }
                    }
                }
            } else {
                editing?.let { detailContent(it) }
            }
        }
    }
    moveTaskIds?.let { ids ->
        MoveTasksSheet(
            lists = lists,
            onDismiss = { moveTaskIds = null },
            onCreateListAndMove = { name, icon ->
                model.dao.createListAndMoveTasks(TaskList(name = name, iconName = icon, sortOrder = lists.size), ids)
                selectedIds = emptySet()
            },
            onMove = { target ->
                scope.launch {
                    model.dao.moveTasks(ids, target)
                    selectedIds = emptySet()
                    moveTaskIds = null
                }
            },
        )
    }
}

private data class TaskSection(
    val key: String,
    val title: String?,
    val tasks: List<TaskItem>,
)

private fun groupTasks(
    tasks: List<TaskItem>,
    grouping: String,
    sorting: String,
    todayStart: Long,
    tomorrowDateOnlyStart: Long,
    lists: List<TaskList>,
): List<TaskSection> {
    val groups = when (grouping) {
        "due_date" -> listOf(
            Triple("overdue", "Overdue", tasks.filter { it.dueDate != null && DueDateTime.dateOnlyMillis(it.dueDate, it.hasDueTime) < todayStart }),
            Triple("today", "Today", tasks.filter {
                it.dueDate != null &&
                    DueDateTime.dateOnlyMillis(it.dueDate, it.hasDueTime) >= todayStart &&
                    DueDateTime.dateOnlyMillis(it.dueDate, it.hasDueTime) < tomorrowDateOnlyStart
            }),
            Triple("upcoming", "Upcoming", tasks.filter {
                it.dueDate != null && DueDateTime.dateOnlyMillis(it.dueDate, it.hasDueTime) >= tomorrowDateOnlyStart
            }),
            Triple("no-date", "No due date", tasks.filter { it.dueDate == null }),
        )
        "starred" -> listOf(
            Triple("starred", "Star", tasks.filter { it.isStarred }),
            Triple("not-starred", "Not Star", tasks.filterNot { it.isStarred }),
        )
        "up_next" -> listOf(
            Triple("up-next", "Up Next", tasks.filter { it.isUpNext }),
            Triple("not-up-next", "Not Up Next", tasks.filterNot { it.isUpNext }),
        )
        "list" -> lists.map { list ->
            Triple("list-${list.id}", list.name, tasks.filter { it.listId == list.id })
        }
        else -> return listOf(TaskSection("tasks", null, sortTaskItems(tasks, sorting)))
    }

    return groups
        .filter { it.third.isNotEmpty() }
        .map { (key, title, groupedTasks) ->
            TaskSection(key, title, sortTaskItems(groupedTasks, sorting))
        }
}

private fun sortTaskItems(tasks: List<TaskItem>, sorting: String): List<TaskItem> = when (sorting) {
    "due_date" -> tasks.sortedWith(
        compareBy<TaskItem> { it.dueDate ?: Long.MAX_VALUE }
            .thenBy { it.sortOrder }
            .thenByDescending { it.createdAt },
    )
    "title" -> tasks.sortedWith(
        compareBy<TaskItem> { it.title.lowercase(Locale.ROOT) }
            .thenBy { it.sortOrder }
            .thenByDescending { it.createdAt },
    )
    else -> tasks
}

private suspend fun reorderTasksWithinSection(
    model: TaskViewModel,
    orderedTasks: List<TaskItem>,
    sectionTasks: List<TaskItem>,
    task: TaskItem,
    direction: Int,
) {
    val index = sectionTasks.indexOfFirst { it.id == task.id }
    val target = (index + direction).coerceIn(0, sectionTasks.lastIndex)
    if (index == target) return
    val reorderedSection = sectionTasks.toMutableList().apply { add(target, removeAt(index)) }
    val sectionIds = sectionTasks.mapTo(HashSet()) { it.id }
    var sectionIndex = 0
    val reordered = orderedTasks.map { orderedTask ->
        if (orderedTask.id in sectionIds) reorderedSection[sectionIndex++] else orderedTask
    }
    model.dao.reorderTasks(reordered.map { it.id })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBarIconButton(
    onClick: () -> Unit,
    tooltip: String,
    icon: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(tooltip) } },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onClick) { icon() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryBar(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    dated: Boolean,
    onDateToggle: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    enabled: Boolean,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var hadFocus by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboard?.show()
    }
    Row(
        modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 12.dp)
            .padding(top = 2.dp)
            .onFocusChanged { focusState ->
                if (focusState.hasFocus) {
                    hadFocus = true
                } else if (hadFocus) {
                    onClose()
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        singleLine = false,
                        maxLines = 5,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            onSubmit()
                            focusRequester.requestFocus()
                            keyboard?.show()
                        }),
                        modifier = Modifier.focusRequester(focusRequester).padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth(),
                        decorationBox = { inner ->
                            if (value.isEmpty()) Text("Add a to-do...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            inner()
                        },
                    )
                }
                IconButton(onClick = onDateToggle, enabled = enabled) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        "Set due today",
                        tint = if (dated) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundCheckbox(checked: Boolean, onCheckedChange: () -> Unit, description: String? = null) {
    IconButton(
        onClick = onCheckedChange,
        modifier = Modifier.size(48.dp).semantics { if (description != null) contentDescription = description },
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent,
            border = if (checked) null else BorderStroke(2.dp, MaterialTheme.colorScheme.onSurfaceVariant),
        ) {
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                if (checked) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
private fun TaskRow(
    modifier: Modifier = Modifier,
    task: TaskItem,
    subtaskCount: SubtaskCount?,
    source: String?,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onStar: () -> Unit,
    onUpNext: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onAddUpNext: (() -> Unit)? = null,
    onReorder: (Int) -> Unit,
    reorderable: Boolean = true,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val currentOnReorder by rememberUpdatedState(onReorder)
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    var dragging by remember(task.id) { mutableStateOf(false) }
    var exitAction by remember(task.id) { mutableStateOf<(() -> Unit)?>(null) }
    val visibilityState = remember(task.id) { MutableTransitionState(true) }
    LaunchedEffect(visibilityState.currentState, visibilityState.isIdle) {
        if (!visibilityState.currentState && visibilityState.isIdle) {
            val action = exitAction
            exitAction = null
            action?.invoke()
        }
    }
    LaunchedEffect(task.isCompleted) {
        if (task.isCompleted) visibilityState.targetState = true
    }
    fun animateExit(action: () -> Unit) {
        if (visibilityState.targetState) {
            exitAction = action
            visibilityState.targetState = false
        }
    }
    fun completeTask() {
        if (task.isCompleted) onComplete() else animateExit(onComplete)
    }
    val containerColor by animateColorAsState(
        targetValue = if (dragging) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surface,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "task drag surface",
    )
    val context = LocalContext.current
    val titleColor = when {
        selected -> MaterialTheme.colorScheme.onSecondaryContainer
        task.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .62f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val linkColor = MaterialTheme.colorScheme.primary
    val titleText = remember(task.title, linkColor) {
        linkAnnotatedString(capitalizeSentences(task.title), linkColor)
    }
    var titleLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val currentOnUpNext = rememberUpdatedState(onUpNext)
    var dragOffset by remember(task.id) { mutableStateOf(0f) }
    val animatedDragOffset by animateFloatAsState(dragOffset, label = "task swipe")
    AnimatedVisibility(
        modifier = modifier.fillMaxWidth(),
        visibleState = visibilityState,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .pointerInput(task.id) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var horizontalMovement = 0f
                        var verticalMovement = 0f
                        var horizontalGesture = false
                        var released = false
                        val width = size.width.toFloat()
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    released = true
                                    break
                                }
                                val delta = change.positionChange()
                                horizontalMovement += delta.x
                                verticalMovement += delta.y
                                if (
                                    horizontalGesture ||
                                    (abs(horizontalMovement) > viewConfiguration.touchSlop &&
                                        abs(horizontalMovement) > abs(verticalMovement))
                                ) {
                                    horizontalGesture = true
                                    dragOffset = horizontalMovement.coerceIn(-width, width)
                                    change.consume()
                                }
                            }
                            if (released && horizontalGesture && width > 0f && abs(horizontalMovement) >= width * 0.75f) {
                                if (horizontalMovement > 0f) currentOnUpNext.value() else animateExit(onDelete)
                            }
                        } finally {
                            dragOffset = 0f
                        }
                    }
                },
        ) {
            Surface(
                modifier = Modifier.matchParentSize().clip(RoundedCornerShape(12.dp)),
                color = if (dragOffset < 0f) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
            ) {
                Box(
                    Modifier.matchParentSize().padding(horizontal = 18.dp),
                    contentAlignment = if (dragOffset < 0f) Alignment.CenterEnd else Alignment.CenterStart,
                ) {
                    Icon(
                        if (dragOffset < 0f) Icons.Rounded.Delete else Icons.Rounded.PlayArrow,
                        null,
                        tint = if (dragOffset < 0f) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
                Surface(
                    modifier = Modifier.fillMaxWidth()
                        .graphicsLayer { translationX = animatedDragOffset }
                        .combinedClickable(onClick = onClick)
                        .pointerInput(task.id, reorderable) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (down.isConsumed) return@awaitEachGesture
                            val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                            longPress.consume()

                            var moved = false
                            var verticalMovement = 0f
                            val dragThreshold = 48.dp.toPx()
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        break
                                    }
                                    val delta = change.positionChange()
                                    verticalMovement += delta.y
                                    if (abs(verticalMovement) > viewConfiguration.touchSlop) {
                                        moved = true
                                        if (reorderable) dragging = true
                                    }
                                    while (reorderable && verticalMovement >= dragThreshold) {
                                        currentOnReorder(1)
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                        verticalMovement -= dragThreshold
                                    }
                                    while (reorderable && verticalMovement <= -dragThreshold) {
                                        currentOnReorder(-1)
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                        verticalMovement += dragThreshold
                                    }
                                    change.consume()
                                }
                            } finally {
                                dragging = false
                                if (!moved) currentOnLongClick()
                            }
                        }
                        },
                    shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else containerColor,
                    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                ) {
                    Row(Modifier.padding(start = 4.dp, end = 8.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoundCheckbox(checked = task.isCompleted, onCheckedChange = { completeTask() })
                        Column(Modifier.weight(1f).padding(vertical = 3.dp)) {
                            Text(
                                text = titleText,
                                modifier = Modifier.pointerInput(titleText) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        var up = down
                                        while (up.pressed) {
                                            up = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                                ?: return@awaitEachGesture
                                        }
                                        val offset = titleLayout?.getOffsetForPosition(up.position)
                                        val annotation = offset?.let {
                                            titleText.getStringAnnotations("URL", it, it).firstOrNull()
                                        }
                                        if (annotation != null) {
                                            up.consume()
                                            openWebLink(context, annotation.item)
                                        }
                                    }
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = titleColor,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                onTextLayout = { titleLayout = it },
                            )
                            if (source != null || task.dueDate != null || task.isUpNext || !task.notes.isNullOrBlank() || subtaskCount != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 3.dp)) {
                                    if (task.isUpNext) {
                                        Text(
                                            "Up Next",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    source?.let {
                                        Text(
                                            it,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    task.dueDate?.let {
                                        Text(
                                            dueDateLabel(it, task.hasDueTime),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.tertiary,
                                        )
                                    }
                                    subtaskCount?.let {
                                        Text(
                                            "${it.completed} of ${it.total}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (!task.notes.isNullOrBlank()) {
                                        Icon(
                                            painterResource(R.drawable.note_stack),
                                            "Has notes",
                                            modifier = Modifier.size(16.dp),
                                            tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                        if (!selectionMode) {
                            if (onAddUpNext != null) {
                                IconButton(onClick = onAddUpNext) {
                                    Icon(Icons.Rounded.Add, "Add to Up Next")
                                }
                            } else {
                                IconButton(onClick = onStar) {
                                    Icon(
                                        if (task.isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        "Star task",
                                        tint = when {
                                            selected -> if (task.isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer
                                            task.isStarred -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }
                        } else if (selected) {
                            Icon(Icons.Rounded.CheckCircle, "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
private fun SuggestionsContent(
    tasks: List<TaskItem>,
    lists: List<TaskList>,
    subtaskCounts: Map<Long, SubtaskCount>,
    listState: LazyListState,
    onEdit: (TaskItem) -> Unit,
    onAddUpNext: (TaskItem) -> Unit,
    onComplete: (TaskItem) -> Unit,
    onDelete: (TaskItem) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 24.dp)) {
        Text(
            "Suggestions",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
        )
        if (tasks.isEmpty()) {
            Text(
                "No suggestions available.",
                modifier = Modifier.padding(8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskRow(
                        modifier = Modifier.animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        ),
                        task = task,
                        subtaskCount = subtaskCounts[task.id],
                        source = lists.firstOrNull { it.id == task.listId }?.name,
                        selected = false,
                        selectionMode = false,
                        onClick = { onEdit(task) },
                        onLongClick = {},
                        onStar = {},
                        onUpNext = { onAddUpNext(task) },
                        onComplete = { onComplete(task) },
                        onDelete = { onDelete(task) },
                        onAddUpNext = { onAddUpNext(task) },
                        onReorder = {},
                        reorderable = false,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskDetailContent(
    task: TaskItem,
    lists: List<TaskList>,
    model: TaskViewModel,
    onTitleChange: (String) -> Unit,
    onNotesChange: (String?) -> Unit,
    onStarChange: (Boolean) -> Unit,
    onUpNextChange: (Boolean) -> Unit,
    onCompleteChange: (Boolean) -> Unit,
    onDueChange: (Long?, Boolean) -> Unit,
    onMove: (Long) -> Unit,
    onCreateListAndMove: suspend (String, String) -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val imeVisible = WindowInsets.isImeVisible
    var wasImeVisible by remember(task.id) { mutableStateOf(false) }
    LaunchedEffect(imeVisible, task.id) {
        if (wasImeVisible && !imeVisible) focusManager.clearFocus()
        wasImeVisible = imeVisible
    }
    var title by remember(task.id) { mutableStateOf(capitalizeSentences(task.title)) }
    var notes by remember(task.id) { mutableStateOf(capitalizeSentences(task.notes.orEmpty())) }
    var starred by remember(task.id) { mutableStateOf(task.isStarred) }
    var upNext by remember(task.id) { mutableStateOf(task.isUpNext) }
    var completed by remember(task.id) { mutableStateOf(task.isCompleted) }
    var due by remember(task.id) { mutableStateOf(task.dueDate) }
    var dueHasTime by remember(task.id) { mutableStateOf(task.hasDueTime) }
    var dateDialog by remember { mutableStateOf(false) }
    var timeDialog by remember { mutableStateOf(false) }
    var listDialog by remember { mutableStateOf(false) }
    var exactAlarmExplanation by remember { mutableStateOf(false) }
    var exactAlarmDeniedMessage by remember { mutableStateOf(false) }
    var notificationSettingsMessage by remember { mutableStateOf(false) }
    var reminderInPastMessage by remember { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<Long?>(null) }
    var pendingDue by remember { mutableStateOf<Long?>(null) }

    val persistDue = {
        pendingDue?.let {
            due = it
            dueHasTime = true
            onDueChange(it, true)
            pendingDue = null
        }
    }
    val exactAlarmSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        if (ReminderScheduler.canScheduleExactAlarms(context)) {
            persistDue()
        } else {
            exactAlarmDeniedMessage = true
        }
    }
    val checkExactAlarmPermission: () -> Unit = {
        if (ReminderScheduler.canScheduleExactAlarms(context)) {
            persistDue()
        } else {
            exactAlarmExplanation = true
        }
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            checkExactAlarmPermission()
        } else {
            notificationSettingsMessage = true
        }
    }
    val requestDueChange: (Long) -> Unit = { selectedDue ->
        pendingDue = selectedDue
        if (!completed && selectedDue <= System.currentTimeMillis()) {
            pendingDue = null
            reminderInPastMessage = true
        } else if (completed) {
            persistDue()
        } else if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            notificationSettingsMessage = true
        } else {
            checkExactAlarmPermission()
        }
    }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(title, {
            title = it
            if (it.isNotBlank()) onTitleChange(capitalizeSentences(it))
        }, label = { Text("Title") }, isError = title.isBlank(),
            supportingText = if (title.isBlank()) ({ Text("Title cannot be empty; the previous title is kept.") }) else null,
            colors = OutlinedTextFieldDefaults.colors(cursorColor = MaterialTheme.colorScheme.onSurface, errorCursorColor = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.fillMaxWidth(), maxLines = 4, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        OutlinedTextField(notes, {
            notes = it
            onNotesChange(it.takeIf(String::isNotBlank)?.let(::capitalizeSentences))
        }, label = { Text("Notes") }, colors = OutlinedTextFieldDefaults.colors(cursorColor = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.fillMaxWidth(), minLines = 1, maxLines = 8, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        SubtasksContent(taskId = task.id, model = model, onReorderStart = {
            keyboard?.hide()
            focusManager.clearFocus()
        })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { dateDialog = true }) {
                Icon(Icons.Rounded.CalendarMonth, null)
                Spacer(Modifier.width(6.dp))
                Text(due?.let { dueDateLabel(it, dueHasTime) } ?: "Add due date")
            }
            TextButton(onClick = { listDialog = true }) { Icon(painterResource(R.drawable.move_item), null); Spacer(Modifier.width(6.dp)); Text("Move") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleButton(
                checked = starred,
                onCheckedChange = { starred = it; onStarChange(it) },
            ) {
                Icon(
                    if (starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    null,
                )
                Spacer(Modifier.width(6.dp))
                Text("Star")
            }
            ToggleButton(
                checked = upNext,
                onCheckedChange = { upNext = it; onUpNextChange(it) },
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    null,
                )
                Spacer(Modifier.width(6.dp))
                Text("Up Next")
            }
        }
        Row {
            ToggleButton(
                checked = completed,
                onCheckedChange = { completed = it; onCompleteChange(it) },
            ) {
                Icon(Icons.Rounded.Check, null)
                Spacer(Modifier.width(6.dp))
                Text("Complete")
            }
        }
        if (dueHasTime && due != null) {
            TextButton(onClick = {
                due = DueDateTime.dateOnlyMillis(due!!, hasTime = true)
                dueHasTime = false
                onDueChange(due, false)
            }) { Text("Remove time") }
        }
        TextButton(
            onClick = onDelete,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(Icons.Rounded.Delete, null)
            Spacer(Modifier.width(6.dp))
            Text("Delete")
        }
        Spacer(Modifier.height(8.dp))
    }
    if (dateDialog) {
        val picker = rememberDatePickerState(
            initialSelectedDateMillis = due?.let { DueDateTime.datePickerMillis(it, dueHasTime) } ?: model.todayStart(),
        )
        DatePickerDialog(
            onDismissRequest = { dateDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val selectedDate = picker.selectedDateMillis
                    if (selectedDate != null) {
                        pendingDate = selectedDate
                        timeDialog = true
                    } else {
                        due = null
                        dueHasTime = false
                        onDueChange(null, false)
                    }
                    dateDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { due = null; dueHasTime = false; onDueChange(null, false); dateDialog = false }) { Text("Clear") }
                    TextButton(onClick = { dateDialog = false }) { Text("Cancel") }
                }
            },
        ) { DatePicker(state = picker) }
    }
    if (timeDialog) {
        val initialTime = due?.takeIf { dueHasTime }?.let {
            Calendar.getInstance().apply { timeInMillis = it }
        }
        val timePicker = rememberTimePickerState(
            initialHour = initialTime?.get(Calendar.HOUR_OF_DAY) ?: 9,
            initialMinute = initialTime?.get(Calendar.MINUTE) ?: 0,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { timeDialog = false },
            title = { Text("Due time") },
            text = { TimePicker(state = timePicker) },
            confirmButton = {
                TextButton(onClick = {
                    val date = pendingDate ?: model.todayStart()
                    requestDueChange(DueDateTime.combine(date, timePicker.hour, timePicker.minute))
                    timeDialog = false
                }) { Text("Set time") }
            },
            dismissButton = { TextButton(onClick = { timeDialog = false }) { Text("Cancel") } },
        )
    }
    if (exactAlarmExplanation) {
        AlertDialog(
            onDismissRequest = {
                exactAlarmExplanation = false
                pendingDue = null
            },
            title = { Text("Allow exact alarms") },
            text = { Text("Air List needs exact-alarm access to notify you when this task is due.") },
            confirmButton = {
                TextButton(onClick = {
                    exactAlarmExplanation = false
                    exactAlarmSettingsLauncher.launch(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            .setData(Uri.parse("package:${context.packageName}")),
                    )
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = {
                    exactAlarmExplanation = false
                    pendingDue = null
                }) { Text("Cancel") }
            },
        )
    }
    if (exactAlarmDeniedMessage) {
        AlertDialog(
            onDismissRequest = {
                exactAlarmDeniedMessage = false
                pendingDue = null
            },
            title = { Text("Exact alarms not allowed") },
            text = { Text("The due time was not saved because exact-alarm access is required.") },
            confirmButton = {
                TextButton(onClick = {
                    exactAlarmDeniedMessage = false
                    exactAlarmSettingsLauncher.launch(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            .setData(Uri.parse("package:${context.packageName}")),
                    )
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = {
                    exactAlarmDeniedMessage = false
                    pendingDue = null
                }) { Text("Cancel") }
            },
        )
    }
    if (reminderInPastMessage) {
        AlertDialog(
            onDismissRequest = { reminderInPastMessage = false },
            title = { Text("Choose a future due time") },
            text = { Text("The selected due time has already passed. Choose a future date or time.") },
            confirmButton = { TextButton(onClick = { reminderInPastMessage = false }) { Text("OK") } },
        )
    }
    if (notificationSettingsMessage) {
        AlertDialog(
            onDismissRequest = { notificationSettingsMessage = false },
            title = { Text("Enable notifications") },
            text = { Text("Allow notifications for Air List before saving a due time.") },
            confirmButton = {
                TextButton(onClick = {
                    notificationSettingsMessage = false
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }) { Text("Open settings") }
            },
            dismissButton = { TextButton(onClick = { notificationSettingsMessage = false }) { Text("Cancel") } },
        )
    }
    if (listDialog) {
        MoveTasksSheet(
            lists = lists,
            onDismiss = { listDialog = false },
            onCreateListAndMove = onCreateListAndMove,
            onMove = { target ->
                onMove(target)
                listDialog = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SubtasksContent(taskId: Long, model: TaskViewModel, onReorderStart: () -> Unit) {
    val rows = remember(taskId) { mutableStateListOf<Subtask>() }
    val removing = remember(taskId) { mutableStateListOf<String>() }
    val draftFocus = remember(taskId) { FocusRequester() }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    var draftId by remember(taskId) { mutableStateOf("") }
    var loaded by remember(taskId) { mutableStateOf(false) }

    LaunchedEffect(taskId, model) {
        val saved = model.loadSubtasks(taskId)
        val draft = Subtask(
            id = UUID.randomUUID().toString(),
            taskId = taskId,
            title = "",
            sortOrder = (saved.maxOfOrNull { it.sortOrder } ?: -1) + 1,
        )
        rows.clear()
        rows.addAll(saved)
        rows.add(draft)
        draftId = draft.id
        loaded = true
    }

    fun removeSubtask(id: String) {
        val index = rows.indexOfFirst { it.id == id }
        if (index >= 0 && id != draftId && id !in removing) {
            removing.add(id)
            var order = 0
            rows.indices.forEach { position ->
                if (rows[position].id !in removing) {
                    rows[position] = rows[position].copy(sortOrder = order++)
                }
            }
            model.deleteSubtask(id)
            model.reorderSubtasks(rows.filter { it.id != draftId && it.id !in removing }.map { it.id })
        }
    }

    if (loaded) {
        LookaheadScope {
            Column {
                Text("Subtasks", style = MaterialTheme.typography.titleSmall)
                // An overshooting spring can produce negative bounds as a row collapses.
                val boundsSpec = tween<Rect>(durationMillis = 250)
                rows.forEach { subtask ->
                    key(subtask.id) {
                        val visibility = remember { MutableTransitionState(false).apply { targetState = true } }
                        visibility.targetState = subtask.id !in removing
                        LaunchedEffect(visibility.currentState, visibility.isIdle, subtask.id in removing) {
                            if (subtask.id in removing && visibility.isIdle && !visibility.currentState) {
                                rows.removeAll { it.id == subtask.id }
                                removing.remove(subtask.id)
                            }
                        }
                        AnimatedVisibility(
                            visibleState = visibility,
                            modifier = Modifier.animateBounds(
                                this@LookaheadScope,
                                boundsTransform = BoundsTransform { _, _ -> boundsSpec },
                            ),
                            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        ) {
                            Column {
                                SubtaskRow(
                                    subtask = subtask,
                                    isDraft = subtask.id == draftId,
                                    focusRequester = if (subtask.id == draftId) draftFocus else null,
                                    onTitleChange = { value ->
                                        val index = rows.indexOfFirst { it.id == subtask.id }
                                        if (index >= 0 && subtask.id !in removing) {
                                            val updated = rows[index].copy(title = value)
                                            rows[index] = updated
                                            if (updated.id == draftId) {
                                                if (value.isNotBlank()) {
                                                    model.saveSubtask(updated.copy(title = capitalizeSentences(value)))
                                                    val draft = Subtask(
                                                        id = UUID.randomUUID().toString(),
                                                        taskId = taskId,
                                                        title = "",
                                                        sortOrder = updated.sortOrder + 1,
                                                    )
                                                    draftId = draft.id
                                                    rows.add(draft)
                                                }
                                            } else {
                                                model.saveSubtask(updated.copy(title = capitalizeSentences(value)))
                                            }
                                        }
                                    },
                                    onComplete = {
                                        val index = rows.indexOfFirst { it.id == subtask.id }
                                        if (index >= 0 && subtask.id != draftId && subtask.id !in removing) {
                                            val updated = rows[index].copy(isCompleted = !rows[index].isCompleted)
                                            rows[index] = updated
                                            model.saveSubtask(updated.copy(title = capitalizeSentences(updated.title)))
                                        }
                                    },
                                    onDelete = { removeSubtask(subtask.id) },
                                    onReorderStart = onReorderStart,
                                    onSubmit = {
                                        scope.launch {
                                            withFrameNanos { }
                                            draftFocus.requestFocus()
                                            keyboard?.show()
                                        }
                                    },
                                    onBlur = {
                                        val current = rows.firstOrNull { it.id == subtask.id }
                                        if (current != null && current.id != draftId && current.title.isBlank()) {
                                            removeSubtask(current.id)
                                        }
                                    },
                                    onReorder = { direction ->
                                        val from = rows.indexOfFirst { it.id == subtask.id }
                                        val to = from + direction
                                        if (removing.isEmpty() && from >= 0 && to >= 0 && to < rows.lastIndex) {
                                            rows.add(to, rows.removeAt(from))
                                            rows.indices.forEach { position -> rows[position] = rows[position].copy(sortOrder = position) }
                                            model.reorderSubtasks(rows.filter { it.id != draftId }.map { it.id })
                                        }
                                    },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubtaskRow(
    subtask: Subtask,
    isDraft: Boolean,
    focusRequester: FocusRequester?,
    onTitleChange: (String) -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onReorderStart: () -> Unit,
    onSubmit: () -> Unit,
    onBlur: () -> Unit,
    onReorder: (Int) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val currentReorder by rememberUpdatedState(onReorder)
    val currentReorderStart by rememberUpdatedState(onReorderStart)
    val currentDelete by rememberUpdatedState(onDelete)
    var focused by remember(subtask.id) { mutableStateOf(false) }
    var dragging by remember(subtask.id) { mutableStateOf(false) }
    var dragOffset by remember(subtask.id) { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(dragOffset, label = "subtask swipe")
    Box(Modifier.fillMaxWidth().testTag("subtask-${subtask.id}")) {
        if (!isDraft) {
            Surface(
                modifier = Modifier.matchParentSize(),
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
            ) {
                Box(Modifier.padding(end = 16.dp), contentAlignment = Alignment.CenterEnd) {
                    Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth()
                .pointerInput(subtask.id, isDraft) {
                    if (!isDraft) awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var horizontal = 0f
                        var vertical = 0f
                        var swiping = false
                        var released = false
                        try {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    released = true
                                    break
                                }
                                val delta = change.positionChange()
                                horizontal += delta.x
                                vertical += delta.y
                                if (!dragging && (swiping || (horizontal < -viewConfiguration.touchSlop && abs(horizontal) > abs(vertical)))) {
                                    swiping = true
                                    dragOffset = horizontal.coerceIn(-size.width.toFloat(), 0f)
                                    change.consume()
                                }
                            }
                            if (released && swiping && size.width > 0 && dragOffset <= -size.width * 0.75f) {
                                currentDelete()
                            }
                        } finally {
                            dragOffset = 0f
                        }
                    }
                }
                .graphicsLayer { translationX = animatedOffset }
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .pointerInput(subtask.id, isDraft) {
                    if (!isDraft) awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val cancelled = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                            while (true) {
                                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                                    ?: return@withTimeoutOrNull true
                                if (!change.pressed || (change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                    return@withTimeoutOrNull true
                                }
                            }
                        }
                        if (cancelled != null) return@awaitEachGesture
                        dragging = true
                        currentReorderStart()
                        try {
                            var vertical = 0f
                            val threshold = 48.dp.toPx()
                            while (true) {
                                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                vertical += change.positionChange().y
                                while (vertical >= threshold) {
                                    currentReorder(1)
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    vertical -= threshold
                                }
                                while (vertical <= -threshold) {
                                    currentReorder(-1)
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    vertical += threshold
                                }
                                change.consume()
                            }
                        } finally {
                            dragging = false
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isDraft) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                RoundCheckbox(
                    checked = subtask.isCompleted,
                    onCheckedChange = onComplete,
                    description = if (subtask.isCompleted) "Mark ${subtask.title} incomplete" else "Complete ${subtask.title}",
                )
            }
            BasicTextField(
                value = subtask.title,
                onValueChange = { onTitleChange(it.replace('\n', ' ').replace('\r', ' ')) },
                modifier = Modifier.weight(1f).then(
                    if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
                ).padding(vertical = 12.dp).onPreviewKeyEvent { event ->
                    if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                        if (event.type == KeyEventType.KeyUp) onSubmit()
                        true
                    } else {
                        false
                    }
                }.onFocusChanged {
                    if (focused && !it.isFocused) onBlur()
                    focused = it.isFocused
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = if (subtask.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                ),
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                decorationBox = { inner ->
                    Box {
                        if (isDraft && subtask.title.isEmpty()) {
                            Text("Add a subtask", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        inner()
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateListDialog(
    onDismiss: () -> Unit,
    onCreate: suspend (String, String) -> Unit,
    onCreated: () -> Unit = onDismiss,
) {
    val scope = rememberCoroutineScope()
    var listName by remember { mutableStateOf("") }
    var listIcon by remember { mutableStateOf("folder") }
    var creating by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!creating) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = { Text("Create a list") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    listName,
                    { listName = it },
                    label = { Text("List name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().imePadding(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                ListIconPicker(selected = listIcon, onSelect = { listIcon = it })
            }
        },
        confirmButton = {
            TextButton(
                enabled = !creating,
                onClick = {
                    val name = capitalizeSentences(listName.trim())
                    if (name.isNotEmpty()) {
                        creating = true
                        scope.launch {
                            try {
                                onCreate(name, listIcon)
                                onCreated()
                            } finally {
                                creating = false
                            }
                        }
                    }
                },
            ) { Text("Create") }
        },
        dismissButton = { TextButton(enabled = !creating, onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoveTasksSheet(
    lists: List<TaskList>,
    onDismiss: () -> Unit,
    onCreateListAndMove: suspend (String, String) -> Unit,
    onMove: (Long) -> Unit,
) {
    var creatingList by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text("Move to list", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp))
            lists.forEach { list ->
                Surface(
                    modifier = Modifier.fillMaxWidth().combinedClickable(onClick = { onMove(list.id) }),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(listIcon(list.iconName), null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(list.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Surface(
                modifier = Modifier.fillMaxWidth().combinedClickable(onClick = { creatingList = true }),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("New List", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
    if (creatingList) {
        CreateListDialog(
            onDismiss = { creatingList = false },
            onCreate = onCreateListAndMove,
            onCreated = onDismiss,
        )
    }
}

private val listIconChoices = listOf(
    "book_2" to "Book 2",
    "bookmark" to "Bookmark",
    "call" to "Call",
    "directions_car" to "Car",
    "chess_knight" to "Chess knight",
    "cloud" to "Cloud",
    "coffee" to "Coffee",
    "computer" to "Computer",
    "domino_mask" to "Domino mask",
    "electric_bolt" to "Electric bolt",
    "favorite" to "Favorite",
    "fitness_center" to "Fitness center",
    "flight" to "Flight",
    "folder" to "Folder",
    "grocery" to "Grocery",
    "house" to "House",
    "ink_pen" to "Ink pen",
    "lunch_dining" to "Lunch",
    "mail" to "Mail",
    "music_note" to "Music note",
    "palette" to "Palette",
    "park" to "Park",
    "priority_high" to "Priority high",
    "question_mark" to "Question mark",
    "sailing" to "Sailing",
    "school" to "School",
    "sentiment_satisfied" to "Sentiment satisfied",
    "shopping_bag" to "Shopping bag",
    "snowflake" to "Snowflake",
    "sports_esports" to "Sports esports",
    "star" to "Star",
    "sunny" to "Sunny",
    "today" to "Today",
    "trophy" to "Trophy",
    "work" to "Work",
)

@Composable
private fun ListIconPicker(selected: String, onSelect: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listIconChoices.chunked(5).forEach { rowIcons ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                rowIcons.forEach { (name, label) ->
                    val selectedIcon = selected == name
                    IconButton(
                        onClick = { onSelect(name) },
                        modifier = Modifier.weight(1f),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (selectedIcon) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            contentColor = if (selectedIcon) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    ) {
                        Icon(
                            listIcon(name),
                            label,
                        )
                    }
                }
                repeat(5 - rowIcons.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun listIcon(name: String?): ImageVector = when (name) {
    "inbox" -> Icons.Rounded.Inbox
    "today" -> Icons.Rounded.Today
    "star" -> Icons.Rounded.Star
    "work" -> Icons.Rounded.Work
    "book_2" -> ImageVector.vectorResource(R.drawable.book_2)
    "bookmark" -> Icons.Rounded.Bookmark
    "call" -> Icons.Rounded.Call
    "directions_car" -> ImageVector.vectorResource(R.drawable.directions_car)
    "chess_knight" -> ImageVector.vectorResource(R.drawable.chess_knight)
    "cloud" -> Icons.Rounded.Cloud
    "coffee" -> Icons.Rounded.Coffee
    "computer" -> Icons.Rounded.Computer
    "domino_mask" -> ImageVector.vectorResource(R.drawable.domino_mask)
    "electric_bolt" -> Icons.Rounded.ElectricBolt
    "favorite" -> Icons.Rounded.Favorite
    "fitness_center" -> Icons.Rounded.FitnessCenter
    "flight" -> ImageVector.vectorResource(R.drawable.flight)
    "grocery" -> ImageVector.vectorResource(R.drawable.grocery)
    "house" -> Icons.Rounded.House
    "ink_pen" -> ImageVector.vectorResource(R.drawable.ink_pen)
    "lunch_dining" -> ImageVector.vectorResource(R.drawable.lunch_dining)
    "mail" -> ImageVector.vectorResource(R.drawable.mail)
    "music_note" -> Icons.Rounded.MusicNote
    "palette" -> Icons.Rounded.Palette
    "park" -> Icons.Rounded.Park
    "priority_high" -> Icons.Rounded.PriorityHigh
    "question_mark" -> Icons.Rounded.QuestionMark
    "sailing" -> Icons.Rounded.Sailing
    "school" -> Icons.Rounded.School
    "sentiment_satisfied" -> Icons.Rounded.SentimentSatisfied
    "shopping_bag" -> Icons.Rounded.ShoppingBag
    "snowflake" -> Icons.Rounded.AcUnit
    "sports_esports" -> Icons.Rounded.SportsEsports
    "sunny" -> Icons.Rounded.WbSunny
    "trophy" -> Icons.Rounded.EmojiEvents
    else -> Icons.Rounded.Folder
}

@Composable
private fun listTint(name: String?): Color = when (name) {
    "star", "favorite" -> MaterialTheme.colorScheme.tertiary
    "today" -> MaterialTheme.colorScheme.secondary
    "work" -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.primary
}

private fun capitalizeSentences(text: String): String {
    var capitalizeNextLetter = true
    return buildString {
        text.forEach { character ->
            if (capitalizeNextLetter && character.isLetter()) {
                append(character.toString().uppercase(Locale.getDefault()))
                capitalizeNextLetter = false
            } else {
                append(character)
                if (character == '.' || character == '!' || character == '?') capitalizeNextLetter = true
            }
        }
    }
}

private fun dateLabel(millis: Long): String = SimpleDateFormat("MMM d", Locale.getDefault()).apply {
    timeZone = java.util.TimeZone.getTimeZone("UTC")
}.format(Date(millis))

private fun dueDateLabel(millis: Long, hasTime: Boolean): String =
    if (hasTime) SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(millis)) else dateLabel(millis)

private fun openWebLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    } catch (_: IllegalArgumentException) {
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    }
}

private data class PendingUndo(val ids: List<Long>)

private fun linkAnnotatedString(text: String, linkColor: Color) = buildAnnotatedString {
    append(text)
    val matcher = Patterns.WEB_URL.matcher(text)
    while (matcher.find()) {
        val start = matcher.start()
        val end = matcher.end()
        val url = matcher.group().let {
            if (it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)) {
                it
            } else {
                "https://$it"
            }
        }

        addStringAnnotation("URL", url, start, end)
        addStyle(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline), start, end)
    }
}
