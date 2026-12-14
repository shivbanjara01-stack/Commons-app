package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.repository.MemberSummary
import com.example.data.repository.UserProfile
import com.example.ui.CommonsViewModel
import com.example.ui.SessionUiState
import com.example.ui.components.MemberDetailSheet
import com.example.ui.components.ProfileAvatar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.PeopleScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CommonsTheme
import com.example.ui.theme.RoyalBrandTextStyle

private const val ROUTE_FEED = "feed"
private const val ROUTE_PEOPLE = "people"
private const val ROUTE_PROFILE = "profile"

private data class NavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CommonsTheme {
        CommonsApp()
      }
    }
  }
}

@Composable
fun CommonsApp(
  viewModel: CommonsViewModel = viewModel(factory = CommonsViewModel.Factory),
) {
  val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val authError by viewModel.authError.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  when (val state = sessionState) {
    SessionUiState.Loading -> {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }

    is SessionUiState.SignedOut -> {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
      ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
          AuthScreen(
            existingMembers = state.existingMembers,
            isBusy = isBusy,
            authError = authError,
            onClearError = viewModel::clearAuthError,
            onLogIn = viewModel::logIn,
            onSignUp = viewModel::signUp,
          )
        }
      }
    }

    is SessionUiState.SignedIn -> {
      SignedInShell(
        currentUser = state.user,
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
        isBusy = isBusy,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignedInShell(
  currentUser: UserProfile,
  viewModel: CommonsViewModel,
  snackbarHostState: SnackbarHostState,
  isBusy: Boolean,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_FEED

  val feedPosts by viewModel.feedPosts.collectAsStateWithLifecycle()
  val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
  val allMembers by viewModel.members.collectAsStateWithLifecycle()
  val filteredMembers by viewModel.filteredMembers.collectAsStateWithLifecycle()
  val peopleQuery by viewModel.peopleQuery.collectAsStateWithLifecycle()
  val myPosts by remember(currentUser.id) {
    viewModel.observePostsForMember(currentUser.id)
  }.collectAsStateWithLifecycle()

  var showPostComposer by remember { mutableStateOf(false) }
  var inspectedMember by remember { mutableStateOf<MemberSummary?>(null) }

  inspectedMember?.let { member ->
    val memberPosts by remember(member.id) {
      viewModel.observePostsForMember(member.id)
    }.collectAsStateWithLifecycle()

    MemberDetailSheet(
      member = member,
      posts = memberPosts,
      currentUserId = currentUser.id,
      onLikePost = { postId -> viewModel.toggleLike(postId, currentUser.id) },
      onDeletePost = { postId -> viewModel.deletePost(postId, currentUser.id) },
      onDismiss = { inspectedMember = null },
    )
  }

  val destinations = remember {
    listOf(
      NavDestination(ROUTE_FEED, R.string.nav_feed, Icons.Filled.DynamicFeed, Icons.Outlined.DynamicFeed, "nav_feed"),
      NavDestination(ROUTE_PEOPLE, R.string.nav_everyone, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_people"),
      NavDestination(ROUTE_PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
    )
  }

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.startDestinationId) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      snackbarHost = { SnackbarHost(snackbarHostState) },
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = when (currentRoute) {
                ROUTE_PEOPLE -> stringResource(R.string.nav_everyone)
                ROUTE_PROFILE -> stringResource(R.string.nav_profile)
                else -> stringResource(R.string.app_name)
              },
              style = if (currentRoute == ROUTE_FEED) RoyalBrandTextStyle else MaterialTheme.typography.titleLarge,
            )
          },
          actions = {
            if (currentRoute != ROUTE_PROFILE) {
              Box(modifier = Modifier.padding(end = 12.dp)) {
                ProfileAvatar(
                  avatarPath = currentUser.avatarPath,
                  presetIndex = currentUser.avatarPresetIndex,
                  accentIndex = currentUser.avatarAccentIndex,
                  displayName = currentUser.displayName,
                  size = 36.dp,
                  onClick = { navigateToTab(ROUTE_PROFILE) },
                  modifier = Modifier.testTag("topbar_profile_avatar"),
                )
              }
            }
          },
          colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
        )
      },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar {
            destinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
      floatingActionButton = {
        if (currentRoute == ROUTE_FEED) {
          ExtendedFloatingActionButton(
            onClick = { showPostComposer = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.feed_new_moment)) },
            modifier = Modifier.testTag("feed_fab"),
          )
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavigationRail) {
          NavigationRail {
            destinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = ROUTE_FEED,
          modifier = Modifier.weight(1f),
        ) {
          composable(ROUTE_FEED) {
            FeedScreen(
              currentUser = currentUser,
              posts = feedPosts,
              selectedTopic = selectedTopic,
              members = allMembers,
              onSelectTopic = viewModel::selectTopic,
              onCreatePost = { content, topic, onDone ->
                viewModel.createPost(currentUser.id, content, topic, onDone)
              },
              onToggleLike = { postId -> viewModel.toggleLike(postId, currentUser.id) },
              onDeletePost = { postId -> viewModel.deletePost(postId, currentUser.id) },
              onInspectMember = { member -> inspectedMember = member },
              showComposer = showPostComposer,
              onOpenComposer = { showPostComposer = true },
              onDismissComposer = { showPostComposer = false },
              isBusy = isBusy,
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
              onUpdateProfile = { name, bio, tagline, interests, onDone ->
                viewModel.updateProfile(currentUser.id, name, bio, tagline, interests, onDone)
              },
              onUpdatePicture = { uri, preset, accent, useCustom, onDone ->
                viewModel.updateProfilePicture(currentUser.id, uri, preset, accent, useCustom, onDone)
              },
              onToggleLike = { postId -> viewModel.toggleLike(postId, currentUser.id) },
              onDeletePost = { postId -> viewModel.deletePost(postId, currentUser.id) },
              onLogOut = viewModel::logOut,
            )
          }
        }
      }
    }
  }
}
