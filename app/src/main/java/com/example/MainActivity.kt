package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOutFromGoogle
import com.example.data.local.SessionPreferences
import com.example.data.media.AudioPlaybackState
import com.example.data.media.RoyalSong
import com.example.data.repository.AppUpdateInfo
import com.example.data.repository.FeedPost
import com.example.data.repository.MemberSummary
import com.example.data.repository.StatusAuthorGroup
import com.example.data.repository.StatusItem
import com.example.data.repository.UserProfile
import com.example.ui.CommonsViewModel
import com.example.ui.UiState
import com.example.ui.components.AppUpdateSheet
import com.example.ui.components.CreateStatusSheet
import com.example.ui.components.MemberDetailSheet
import com.example.ui.components.NowPlayingSheet
import com.example.ui.components.StatusViewerDialog
import com.example.ui.components.TelegramChannelAvatar
import com.example.ui.components.TelegramDrawerContent
import com.example.ui.components.TelegramMiniPlayerBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.PeopleScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.StatusScreen
import com.example.ui.theme.CommonsTheme
import com.example.ui.theme.RoyalBrandTextStyle
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramNightHeader
import com.example.ui.theme.TelegramSkyAccent
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private const val ROUTE_CHATS = "chats"
private const val ROUTE_CHANNEL = "channel"
private const val ROUTE_STATUS = "status"
private const val ROUTE_SONGS = "songs"
private const val ROUTE_PEOPLE = "people"
private const val ROUTE_PROFILE = "profile"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      RoyalApp()
    }
  }
}

@Composable
fun RoyalApp() {
  val context = LocalContext.current
  val sessionPreferences = remember(context) { SessionPreferences(context.applicationContext) }
  val darkThemeOverride by sessionPreferences.darkThemeFlow.collectAsStateWithLifecycle(initialValue = null)
  val effectiveDark = darkThemeOverride ?: isSystemInDarkTheme()

  val auth = remember { Firebase.auth }
  val authFlow = remember(auth) { auth.authStateFlow() }
  val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser

  CommonsTheme(darkTheme = effectiveDark) {
    if (user == null) {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          AuthScreen(
            onAuthSuccess = {},
          )
        }
      }
    } else {
      val uid = user.uid
      key(uid) {
        val viewModel: CommonsViewModel = viewModel(
          key = uid,
          factory = CommonsViewModel.provideFactory(uid),
        )
        SignedInShell(
          viewModel = viewModel,
          isDarkTheme = effectiveDark,
        )
      }
    }
  }
}

@Composable
private fun SignedInShell(
  viewModel: CommonsViewModel,
  isDarkTheme: Boolean,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val currentUserState by viewModel.currentUserState.collectAsStateWithLifecycle()
  val allPostsState by viewModel.allPostsState.collectAsStateWithLifecycle()
  val feedState by viewModel.feedState.collectAsStateWithLifecycle()
  val membersState by viewModel.membersState.collectAsStateWithLifecycle()
  val filteredMembers by viewModel.filteredMembers.collectAsStateWithLifecycle()
  val statusesState by viewModel.statusesState.collectAsStateWithLifecycle()
  val statusGroups by viewModel.statusGroups.collectAsStateWithLifecycle()
  val allSongs by viewModel.allSongs.collectAsStateWithLifecycle()
  val filteredSongs by viewModel.filteredSongs.collectAsStateWithLifecycle()
  val songCategory by viewModel.songCategory.collectAsStateWithLifecycle()
  val songSearchQuery by viewModel.songSearchQuery.collectAsStateWithLifecycle()
  val favoriteSongIds by viewModel.favoriteSongIds.collectAsStateWithLifecycle()
  val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
  val appUpdateInfo by viewModel.appUpdateInfo.collectAsStateWithLifecycle()
  val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
  val peopleQuery by viewModel.peopleQuery.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  when (val profileUi = currentUserState) {
    UiState.Loading -> {
      Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      }
    }

    is UiState.Error -> {
      Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.errorContainer,
          ) {
            Text(
              text = profileUi.message,
              color = MaterialTheme.colorScheme.onErrorContainer,
              style = MaterialTheme.typography.bodyLarge,
              modifier = Modifier.padding(20.dp),
            )
          }
        }
      }
    }

    is UiState.Success -> {
      val currentUser = profileUi.data
      if (currentUser == null) {
        Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        }
      } else {
        TelegramShell(
          currentUser = currentUser,
          allPosts = (allPostsState as? UiState.Success)?.data.orEmpty(),
          feedState = feedState,
          allMembers = (membersState as? UiState.Success)?.data.orEmpty(),
          filteredMembers = filteredMembers,
          statusesState = statusesState,
          statusGroups = statusGroups,
          allSongs = allSongs,
          filteredSongs = filteredSongs,
          songCategory = songCategory,
          songSearchQuery = songSearchQuery,
          favoriteSongIds = favoriteSongIds,
          playbackState = playbackState,
          appUpdateInfo = appUpdateInfo,
          selectedTopic = selectedTopic,
          peopleQuery = peopleQuery,
          isBusy = isBusy,
          isDarkTheme = isDarkTheme,
          snackbarHostState = snackbarHostState,
          viewModel = viewModel,
          onToggleTheme = { viewModel.toggleDarkTheme(isDarkTheme) },
          onSignOut = {
            viewModel.stopPlayback()
            signOutFromGoogle(
              credentialManager = credentialManager,
              scope = scope,
            )
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TelegramShell(
  currentUser: UserProfile,
  allPosts: List<FeedPost>,
  feedState: UiState<List<FeedPost>>,
  allMembers: List<MemberSummary>,
  filteredMembers: List<MemberSummary>,
  statusesState: UiState<List<StatusItem>>,
  statusGroups: List<StatusAuthorGroup>,
  allSongs: List<RoyalSong>,
  filteredSongs: List<RoyalSong>,
  songCategory: String,
  songSearchQuery: String,
  favoriteSongIds: Set<String>,
  playbackState: AudioPlaybackState,
  appUpdateInfo: AppUpdateInfo?,
  selectedTopic: String,
  peopleQuery: String,
  isBusy: Boolean,
  isDarkTheme: Boolean,
  snackbarHostState: SnackbarHostState,
  viewModel: CommonsViewModel,
  onToggleTheme: () -> Unit,
  onSignOut: () -> Unit,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CHATS

  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  var isSearchingChats by remember { mutableStateOf(false) }
  var showTopicFilterBar by remember { mutableStateOf(false) }
  var inspectedMember by remember { mutableStateOf<MemberSummary?>(null) }
  var viewerStartAuthorId by remember { mutableStateOf<String?>(null) }
  var showCreateStatusSheet by remember { mutableStateOf(false) }
  var startStatusWithPhoto by remember { mutableStateOf(false) }
  var showNowPlayingSheet by remember { mutableStateOf(false) }
  var showAppUpdateSheet by remember { mutableStateOf(false) }
  val hasAppUpdate = appUpdateInfo != null && appUpdateInfo.versionCode > BuildConfig.VERSION_CODE

  val myPosts by remember(currentUser.id) {
    viewModel.observePostsForMember(currentUser.id)
  }.collectAsStateWithLifecycle(initialValue = emptyList())

  inspectedMember?.let { member ->
    val memberPosts by remember(member.id) {
      viewModel.observePostsForMember(member.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    MemberDetailSheet(
      member = member,
      posts = memberPosts,
      isCurrentUserAdmin = currentUser.isAdmin,
      onLikePost = { postId, liked -> viewModel.toggleLike(postId, liked) },
      onDeletePost = { postId -> viewModel.deleteBroadcast(postId) },
      onDismiss = { inspectedMember = null },
    )
  }

  viewerStartAuthorId?.let { authorId ->
    if (statusGroups.isNotEmpty()) {
      StatusViewerDialog(
        groups = statusGroups,
        initialAuthorId = authorId,
        currentUserId = currentUser.id,
        isCurrentUserAdmin = currentUser.isAdmin,
        onToggleLike = { statusId, liked -> viewModel.toggleStatusLike(statusId, liked) },
        onDeleteStatus = { statusId -> viewModel.deleteStatus(statusId) },
        onPlayTaggedSong = { songTitle ->
          val matched = allSongs.firstOrNull { it.title.equals(songTitle, ignoreCase = true) }
          if (matched != null) {
            viewModel.playSong(matched, allSongs)
            viewerStartAuthorId = null
          }
        },
        onDismiss = { viewerStartAuthorId = null },
      )
    } else {
      viewerStartAuthorId = null
    }
  }

  if (showCreateStatusSheet) {
    CreateStatusSheet(
      availableSongs = allSongs,
      initialStartWithPhoto = startStatusWithPhoto,
      isBusy = isBusy,
      onDismiss = {
        showCreateStatusSheet = false
        startStatusWithPhoto = false
      },
      onPublishStatus = { caption, uri, bgIdx, mood, songTitle ->
        viewModel.createStatus(currentUser, caption, uri, bgIdx, mood, songTitle) {
          showCreateStatusSheet = false
          startStatusWithPhoto = false
        }
      },
    )
  }

  if (showNowPlayingSheet && playbackState.currentSong != null) {
    NowPlayingSheet(
      playbackState = playbackState,
      favoriteSongIds = favoriteSongIds,
      onToggleFavorite = viewModel::toggleFavoriteSong,
      onTogglePlayPause = viewModel::togglePlayPause,
      onSeekTo = viewModel::seekTo,
      onPrevious = viewModel::playPreviousSong,
      onNext = viewModel::playNextSong,
      onToggleShuffle = viewModel::toggleShuffle,
      onToggleRepeatOne = viewModel::toggleRepeatOne,
      onSelectQueueSong = { song -> viewModel.playSong(song, playbackState.queue) },
      onDismiss = { showNowPlayingSheet = false },
    )
  }

  if (showAppUpdateSheet) {
    AppUpdateSheet(
      latestAppUpdate = appUpdateInfo,
      isAdmin = currentUser.isAdmin,
      isBusy = isBusy,
      onPublishUpdate = { code, name, notes, url ->
        viewModel.publishAppUpdate(code, name, notes, url) {
          showAppUpdateSheet = false
        }
      },
      onClearUpdate = {
        viewModel.clearAppUpdate {
          showAppUpdateSheet = false
        }
      },
      onDismiss = { showAppUpdateSheet = false },
    )
  }

  val navigateToRoute: (String) -> Unit = { route ->
    isSearchingChats = false
    if (route == ROUTE_CHATS) {
      navController.popBackStack(ROUTE_CHATS, inclusive = false)
    } else {
      navController.navigate(route) {
        popUpTo(ROUTE_CHATS) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  val telegramHeaderColor = if (isDarkTheme) TelegramNightHeader else TelegramBlue
  val topLevelRoutes = setOf(ROUTE_CHATS, ROUTE_STATUS, ROUTE_SONGS, ROUTE_PEOPLE)

  ModalNavigationDrawer(
    drawerState = drawerState,
    gesturesEnabled = currentRoute in topLevelRoutes,
    drawerContent = {
      TelegramDrawerContent(
        currentUser = currentUser,
        currentRoute = currentRoute,
        broadcastCount = allPosts.size,
        statusCount = statusGroups.size,
        songsCount = allSongs.size,
        memberCount = allMembers.size,
        hasAppUpdate = hasAppUpdate,
        currentVersionName = BuildConfig.VERSION_NAME,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onNavigate = { target ->
          scope.launch { drawerState.close() }
          navigateToRoute(target)
        },
        onOpenAppUpdate = {
          scope.launch { drawerState.close() }
          showAppUpdateSheet = true
        },
        onSignOut = {
          scope.launch { drawerState.close() }
          onSignOut()
        },
      )
    },
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isWideScreen = maxWidth >= 600.dp
      val showBottomNav = !isWideScreen && currentRoute in topLevelRoutes

      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = telegramHeaderColor,
              titleContentColor = Color.White,
              navigationIconContentColor = Color.White,
              actionIconContentColor = Color.White,
            ),
            navigationIcon = {
              if (!isWideScreen && currentRoute !in topLevelRoutes) {
                IconButton(
                  onClick = { navController.popBackStack() },
                  modifier = Modifier.testTag("telegram_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                  )
                }
              } else {
                IconButton(
                  onClick = { scope.launch { drawerState.open() } },
                  modifier = Modifier.testTag("telegram_drawer_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Open menu",
                  )
                }
              }
            },
            title = {
              when {
                isSearchingChats -> {
                  Box(modifier = Modifier.fillMaxWidth()) {
                    if (peopleQuery.isEmpty()) {
                      Text(
                        text = stringResource(R.string.people_search_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.72f),
                      )
                    }
                    BasicTextField(
                      value = peopleQuery,
                      onValueChange = viewModel::updatePeopleQuery,
                      textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                      cursorBrush = SolidColor(Color.White),
                      singleLine = true,
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("telegram_search_input"),
                    )
                  }
                }

                currentRoute == ROUTE_CHANNEL || (isWideScreen && currentRoute == ROUTE_CHATS) -> {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                      allMembers.firstOrNull { it.isAdmin }?.let { inspectedMember = it }
                    },
                  ) {
                    TelegramChannelAvatar(size = 38.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                          text = stringResource(R.string.app_name),
                          style = MaterialTheme.typography.titleLarge,
                          fontWeight = FontWeight.Bold,
                          color = Color.White,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                          imageVector = Icons.Filled.Verified,
                          contentDescription = "Verified Channel",
                          tint = Color(0xFFA9DBFF),
                          modifier = Modifier.size(16.dp),
                        )
                      }
                      Text(
                        text = "${allMembers.size} members · public channel",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f),
                      )
                    }
                  }
                }

                currentRoute == ROUTE_STATUS -> {
                  Text(
                    text = stringResource(R.string.nav_status),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                  )
                }

                currentRoute == ROUTE_SONGS -> {
                  Text(
                    text = stringResource(R.string.nav_songs),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                  )
                }

                currentRoute == ROUTE_PEOPLE -> {
                  Text(
                    text = stringResource(R.string.nav_everyone),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                  )
                }

                currentRoute == ROUTE_PROFILE -> {
                  Text(
                    text = stringResource(R.string.nav_profile),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                  )
                }

                else -> {
                  Text(
                    text = stringResource(R.string.app_name),
                    style = RoyalBrandTextStyle,
                    color = Color.White,
                  )
                }
              }
            },
            actions = {
              when {
                isSearchingChats -> {
                  IconButton(
                    onClick = {
                      viewModel.updatePeopleQuery("")
                      isSearchingChats = false
                    },
                  ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close search")
                  }
                }

                currentRoute == ROUTE_CHANNEL || (isWideScreen && currentRoute == ROUTE_CHATS) -> {
                  IconButton(
                    onClick = { showTopicFilterBar = !showTopicFilterBar },
                    modifier = Modifier.testTag("channel_filter_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.FilterList,
                      contentDescription = "Filter topics",
                    )
                  }
                }

                currentRoute == ROUTE_CHATS || currentRoute == ROUTE_PEOPLE -> {
                  IconButton(
                    onClick = { isSearchingChats = true },
                    modifier = Modifier.testTag("telegram_search_button"),
                  ) {
                    Icon(Icons.Filled.Search, contentDescription = "Search")
                  }
                }
              }
            },
          )
        },
        bottomBar = {
          Column(modifier = Modifier.fillMaxWidth()) {
            if (playbackState.currentSong != null) {
              TelegramMiniPlayerBar(
                playbackState = playbackState,
                onOpenPlayer = { showNowPlayingSheet = true },
                onTogglePlayPause = viewModel::togglePlayPause,
                onNext = viewModel::playNextSong,
                onClose = viewModel::stopPlayback,
              )
            }

            if (showBottomNav) {
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                windowInsets = WindowInsets.navigationBars,
              ) {
                NavigationBarItem(
                  selected = currentRoute == ROUTE_CHATS,
                  onClick = { navigateToRoute(ROUTE_CHATS) },
                  icon = {
                    Icon(Icons.Filled.Forum, contentDescription = null)
                  },
                  label = { Text("Chats") },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TelegramSkyAccent,
                    selectedTextColor = TelegramSkyAccent,
                    indicatorColor = TelegramSkyAccent.copy(alpha = 0.14f),
                  ),
                  modifier = Modifier.testTag("bottom_nav_chats"),
                )
                NavigationBarItem(
                  selected = currentRoute == ROUTE_STATUS,
                  onClick = { navigateToRoute(ROUTE_STATUS) },
                  icon = {
                    BadgedBox(
                      badge = {
                        if (statusGroups.isNotEmpty()) {
                          Badge { Text("${statusGroups.size}") }
                        }
                      },
                    ) {
                      Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    }
                  },
                  label = { Text("Status") },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TelegramSkyAccent,
                    selectedTextColor = TelegramSkyAccent,
                    indicatorColor = TelegramSkyAccent.copy(alpha = 0.14f),
                  ),
                  modifier = Modifier.testTag("bottom_nav_status"),
                )
                NavigationBarItem(
                  selected = currentRoute == ROUTE_SONGS,
                  onClick = { navigateToRoute(ROUTE_SONGS) },
                  icon = {
                    Icon(Icons.Filled.LibraryMusic, contentDescription = null)
                  },
                  label = { Text("All Songs") },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TelegramSkyAccent,
                    selectedTextColor = TelegramSkyAccent,
                    indicatorColor = TelegramSkyAccent.copy(alpha = 0.14f),
                  ),
                  modifier = Modifier.testTag("bottom_nav_songs"),
                )
                NavigationBarItem(
                  selected = currentRoute == ROUTE_PEOPLE,
                  onClick = { navigateToRoute(ROUTE_PEOPLE) },
                  icon = {
                    Icon(Icons.Filled.Groups, contentDescription = null)
                  },
                  label = { Text("Contacts") },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TelegramSkyAccent,
                    selectedTextColor = TelegramSkyAccent,
                    indicatorColor = TelegramSkyAccent.copy(alpha = 0.14f),
                  ),
                  modifier = Modifier.testTag("bottom_nav_people"),
                )
              }
            }
          }
        },
        floatingActionButton = {
          when {
            !isWideScreen && currentRoute == ROUTE_CHATS && currentUser.isAdmin -> {
              FloatingActionButton(
                onClick = { navigateToRoute(ROUTE_CHANNEL) },
                shape = CircleShape,
                containerColor = TelegramCyan,
                contentColor = Color.White,
                modifier = Modifier.testTag("telegram_compose_fab"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Edit,
                  contentDescription = "Write broadcast",
                )
              }
            }

            currentRoute == ROUTE_STATUS -> {
              FloatingActionButton(
                onClick = {
                  startStatusWithPhoto = false
                  showCreateStatusSheet = true
                },
                shape = CircleShape,
                containerColor = TelegramCyan,
                contentColor = Color.White,
                modifier = Modifier.testTag("telegram_add_status_fab"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = "Add status",
                )
              }
            }
          }
        },
      ) { innerPadding ->
        if (isWideScreen) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            ChatsListScreen(
              currentUser = currentUser,
              statusGroups = statusGroups,
              latestBroadcast = allPosts.firstOrNull(),
              totalBroadcastCount = allPosts.size,
              members = filteredMembers,
              currentUserId = currentUser.id,
              isChannelSelected = currentRoute == ROUTE_CHATS || currentRoute == ROUTE_CHANNEL,
              latestAppUpdate = appUpdateInfo,
              onOpenChannel = { navigateToRoute(ROUTE_CHANNEL) },
              onSelectMember = { member -> inspectedMember = member },
              onOpenStatusViewer = { authorId -> viewerStartAuthorId = authorId },
              onAddStatus = {
                startStatusWithPhoto = false
                showCreateStatusSheet = true
              },
              onOpenAppUpdate = { showAppUpdateSheet = true },
              modifier = Modifier
                .width(340.dp)
                .fillMaxHeight(),
            )
            VerticalDivider(color = MaterialTheme.colorScheme.outline)
            NavHost(
              navController = navController,
              startDestination = ROUTE_CHANNEL,
              modifier = Modifier.weight(1f),
            ) {
              composable(ROUTE_CHATS) {
                FeedScreen(
                  currentUser = currentUser,
                  feedState = feedState,
                  selectedTopic = selectedTopic,
                  showTopicFilterBar = showTopicFilterBar,
                  members = allMembers,
                  isDarkTheme = isDarkTheme,
                  onSelectTopic = viewModel::selectTopic,
                  onCreateBroadcast = { content, topic, onDone ->
                    viewModel.createBroadcast(currentUser, content, topic, onDone)
                  },
                  onToggleLike = { postId, liked -> viewModel.toggleLike(postId, liked) },
                  onDeleteBroadcast = { postId -> viewModel.deleteBroadcast(postId) },
                  onInspectMember = { member -> inspectedMember = member },
                  isBusy = isBusy,
                )
              }
              composable(ROUTE_CHANNEL) {
                FeedScreen(
                  currentUser = currentUser,
                  feedState = feedState,
                  selectedTopic = selectedTopic,
                  showTopicFilterBar = showTopicFilterBar,
                  members = allMembers,
                  isDarkTheme = isDarkTheme,
                  onSelectTopic = viewModel::selectTopic,
                  onCreateBroadcast = { content, topic, onDone ->
                    viewModel.createBroadcast(currentUser, content, topic, onDone)
                  },
                  onToggleLike = { postId, liked -> viewModel.toggleLike(postId, liked) },
                  onDeleteBroadcast = { postId -> viewModel.deleteBroadcast(postId) },
                  onInspectMember = { member -> inspectedMember = member },
                  isBusy = isBusy,
                )
              }
              composable(ROUTE_STATUS) {
                StatusScreen(
                  currentUser = currentUser,
                  statusesState = statusesState,
                  statusGroups = statusGroups,
                  onCreateTextStatus = {
                    startStatusWithPhoto = false
                    showCreateStatusSheet = true
                  },
                  onCreatePhotoStatus = {
                    startStatusWithPhoto = true
                    showCreateStatusSheet = true
                  },
                  onOpenStatusGroup = { authorId -> viewerStartAuthorId = authorId },
                  onToggleStatusLike = viewModel::toggleStatusLike,
                  onDeleteStatus = viewModel::deleteStatus,
                )
              }
              composable(ROUTE_SONGS) {
                SongsScreen(
                  currentUser = currentUser,
                  allSongs = allSongs,
                  filteredSongs = filteredSongs,
                  selectedCategory = songCategory,
                  searchQuery = songSearchQuery,
                  favoriteSongIds = favoriteSongIds,
                  playbackState = playbackState,
                  isBusy = isBusy,
                  onSelectCategory = viewModel::selectSongCategory,
                  onSearchQueryChange = viewModel::updateSongSearchQuery,
                  onPlaySong = { song -> viewModel.playSong(song, filteredSongs) },
                  onTogglePlayPause = viewModel::togglePlayPause,
                  onShufflePlayAll = viewModel::playAllSongsShuffled,
                  onToggleFavorite = viewModel::toggleFavoriteSong,
                  onImportSongs = viewModel::importSongUris,
                  onImportFolder = viewModel::importSongFolder,
                  onRemoveLocalSong = viewModel::removeLocalSong,
                  onAddSharedSong = { title, artist, cat, url, dur, grad, onDone ->
                    viewModel.addSharedSong(currentUser, title, artist, cat, url, dur, grad, onDone)
                  },
                  onDeleteSharedSong = viewModel::deleteSharedSong,
                )
              }
              composable(ROUTE_PEOPLE) {
                PeopleScreen(
                  members = filteredMembers,
                  currentUserId = currentUser.id,
                  searchQuery = peopleQuery,
                  onSearchQueryChange = viewModel::updatePeopleQuery,
                  onSelectMember = { member -> inspectedMember = member },
                )
              }
              composable(ROUTE_PROFILE) {
                ProfileScreen(
                  user = currentUser,
                  myPosts = myPosts,
                  totalCommunityMembers = allMembers.size,
                  isBusy = isBusy,
                  onUpdateProfile = { name, username, bio, tagline, interests, onDone ->
                    viewModel.updateProfile(name, username, bio, tagline, interests, onDone)
                  },
                  onUpdatePicture = { uri, preset, accent, useCustom, onDone ->
                    viewModel.updateProfilePicture(uri, preset, accent, useCustom, onDone)
                  },
                  onToggleLike = { postId, liked -> viewModel.toggleLike(postId, liked) },
                  onDeletePost = { postId -> viewModel.deleteBroadcast(postId) },
                  onLogOut = onSignOut,
                )
              }
            }
          }
        } else {
          NavHost(
            navController = navController,
            startDestination = ROUTE_CHATS,
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            composable(ROUTE_CHATS) {
              ChatsListScreen(
                currentUser = currentUser,
                statusGroups = statusGroups,
                latestBroadcast = allPosts.firstOrNull(),
                totalBroadcastCount = allPosts.size,
                members = filteredMembers,
                currentUserId = currentUser.id,
                isChannelSelected = false,
                latestAppUpdate = appUpdateInfo,
                onOpenChannel = { navigateToRoute(ROUTE_CHANNEL) },
                onSelectMember = { member -> inspectedMember = member },
                onOpenStatusViewer = { authorId -> viewerStartAuthorId = authorId },
                onAddStatus = {
                  startStatusWithPhoto = false
                  showCreateStatusSheet = true
                },
                onOpenAppUpdate = { showAppUpdateSheet = true },
              )
            }

            composable(ROUTE_CHANNEL) {
              FeedScreen(
                currentUser = currentUser,
                feedState = feedState,
                selectedTopic = selectedTopic,
                showTopicFilterBar = showTopicFilterBar,
                members = allMembers,
                isDarkTheme = isDarkTheme,
                onSelectTopic = viewModel::selectTopic,
                onCreateBroadcast = { content, topic, onDone ->
                  viewModel.createBroadcast(currentUser, content, topic, onDone)
                },
                onToggleLike = { postId, liked -> viewModel.toggleLike(postId, liked) },
                onDeleteBroadcast = { postId -> viewModel.deleteBroadcast(postId) },
                onInspectMember = { member -> inspectedMember = member },
                isBusy = isBusy,
              )
            }

            composable(ROUTE_STATUS) {
              StatusScreen(
                currentUser = currentUser,
                statusesState = statusesState,
                statusGroups = statusGroups,
                onCreateTextStatus = {
                  startStatusWithPhoto = false
                  showCreateStatusSheet = true
                },
                onCreatePhotoStatus = {
                  startStatusWithPhoto = true
                  showCreateStatusSheet = true
                },
                onOpenStatusGroup = { authorId -> viewerStartAuthorId = authorId },
                onToggleStatusLike = viewModel::toggleStatusLike,
                onDeleteStatus = viewModel::deleteStatus,
              )
            }

            composable(ROUTE_SONGS) {
              SongsScreen(
                currentUser = currentUser,
                allSongs = allSongs,
                filteredSongs = filteredSongs,
                selectedCategory = songCategory,
                searchQuery = songSearchQuery,
                favoriteSongIds = favoriteSongIds,
                playbackState = playbackState,
                isBusy = isBusy,
                onSelectCategory = viewModel::selectSongCategory,
                onSearchQueryChange = viewModel::updateSongSearchQuery,
                onPlaySong = { song -> viewModel.playSong(song, filteredSongs) },
                onTogglePlayPause = viewModel::togglePlayPause,
                onShufflePlayAll = viewModel::playAllSongsShuffled,
                onToggleFavorite = viewModel::toggleFavoriteSong,
                onImportSongs = viewModel::importSongUris,
                onImportFolder = viewModel::importSongFolder,
                onRemoveLocalSong = viewModel::removeLocalSong,
                onAddSharedSong = { title, artist, cat, url, dur, grad, onDone ->
                  viewModel.addSharedSong(currentUser, title, artist, cat, url, dur, grad, onDone)
                },
                onDeleteSharedSong = viewModel::deleteSharedSong,
              )
            }

            composable(ROUTE_PEOPLE) {
              PeopleScreen(
                members = filteredMembers,
                currentUserId = currentUser.id,
                searchQuery = peopleQuery,
                onSearchQueryChange = viewModel::updatePeopleQuery,
                onSelectMember = { member -> inspectedMember = member },
              )
            }

            composable(ROUTE_PROFILE) {
              ProfileScreen(
                user = currentUser,
                myPosts = myPosts,
                totalCommunityMembers = allMembers.size,
                isBusy = isBusy,
                onUpdateProfile = { name, username, bio, tagline, interests, onDone ->
                  viewModel.updateProfile(name, username, bio, tagline, interests, onDone)
                },
                onUpdatePicture = { uri, preset, accent, useCustom, onDone ->
                  viewModel.updateProfilePicture(uri, preset, accent, useCustom, onDone)
                },
                onToggleLike = { postId, liked -> viewModel.toggleLike(postId, liked) },
                onDeletePost = { postId -> viewModel.deleteBroadcast(postId) },
                onLogOut = onSignOut,
              )
            }
          }
        }
      }
    }
  }
}
