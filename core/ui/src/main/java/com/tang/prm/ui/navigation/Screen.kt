package com.tang.prm.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

// Bottom nav routes
@Serializable object HomeRoute
@Serializable object EventsRoute
@Serializable object AnniversariesRoute
@Serializable object ChatRoute
@Serializable object ContactsRoute

// Contact routes
@Serializable data class ContactDetailRoute(val contactId: Long)
@Serializable object AddContactRoute
@Serializable data class EditContactRoute(val contactId: Long)

// Event routes
@Serializable data class EventDetailRoute(val eventId: Long)
@Serializable data class EditEventRoute(val eventId: Long)
@Serializable data class AddEventRoute(val contactId: Long = 0L)

// Anniversary routes
@Serializable data class AnniversaryDetailRoute(val anniversaryId: Long)
@Serializable data class EditAnniversaryRoute(val anniversaryId: Long)
@Serializable data class AddAnniversaryRoute(val contactId: Long = 0L)

// Chat routes
@Serializable data class AddChatRoute(val contactId: Long = 0L)
@Serializable data class ChatDetailRoute(val eventId: Long)
@Serializable data class EditChatRoute(val eventId: Long)

// Gift routes
@Serializable object GiftsRoute
@Serializable object AddGiftRoute
@Serializable data class EditGiftRoute(val giftId: Long)
@Serializable data class GiftDetailRoute(val giftId: Long)

// Home sub-routes
@Serializable data class PhotoAlbumRoute(val photoId: Long? = null) {
    companion object {
        fun default() = PhotoAlbumRoute()
        fun targeting(photoId: Long) = PhotoAlbumRoute(photoId = photoId)
    }
}
@Serializable object FootprintsRoute
@Serializable object ThoughtsRoute
@Serializable object ContactListRoute
@Serializable object FavoritesRoute

// Divination routes
@Serializable object DivinationRoute
@Serializable object LiuyaoCastRoute
@Serializable object LiuyaoResultRoute
@Serializable object MeihuaMethodRoute
@Serializable object MeihuaResultRoute
@Serializable object ExternalOmenRoute
@Serializable object DivinationHistoryRoute

// Settings routes
@Serializable object SettingsRoute
@Serializable object ThemeSettingsRoute
@Serializable object AiConfigRoute
@Serializable object BackupRestoreRoute
@Serializable object WebDavSyncRoute
@Serializable object AboutRoute

// Subscription routes
@Serializable object SubscriptionsRoute
@Serializable data class SubscriptionDetailRoute(val subscriptionId: Long)
@Serializable object AddSubscriptionRoute
@Serializable data class EditSubscriptionRoute(val subscriptionId: Long)
@Serializable object SubscriptionStatsRoute

// Recipe routes
@Serializable object RecipesRoute
@Serializable object AddRecipeRoute
@Serializable data class EditRecipeRoute(val recipeId: Long)
@Serializable data class RecipeDetailRoute(val recipeId: Long)

// Graph routes
@Serializable object GraphRoute

data class BottomNavItem(
    val route: String,
    val routeObject: Any,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = checkNotNull(HomeRoute::class.qualifiedName) { "HomeRoute 缺少 qualifiedName" },
        routeObject = HomeRoute,
        title = "首页",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = checkNotNull(EventsRoute::class.qualifiedName) { "EventsRoute 缺少 qualifiedName" },
        routeObject = EventsRoute,
        title = "事件",
        selectedIcon = Icons.Filled.Event,
        unselectedIcon = Icons.Outlined.Event
    ),
    BottomNavItem(
        route = checkNotNull(AnniversariesRoute::class.qualifiedName) { "AnniversariesRoute 缺少 qualifiedName" },
        routeObject = AnniversariesRoute,
        title = "纪念",
        selectedIcon = Icons.Filled.Cake,
        unselectedIcon = Icons.Outlined.Cake
    ),
    BottomNavItem(
        route = checkNotNull(ChatRoute::class.qualifiedName) { "ChatRoute 缺少 qualifiedName" },
        routeObject = ChatRoute,
        title = "对话",
        selectedIcon = Icons.AutoMirrored.Filled.Chat,
        unselectedIcon = Icons.Outlined.Chat
    ),
    BottomNavItem(
        route = checkNotNull(ContactsRoute::class.qualifiedName) { "ContactsRoute 缺少 qualifiedName" },
        routeObject = ContactsRoute,
        title = "人物",
        selectedIcon = Icons.Filled.People,
        unselectedIcon = Icons.Outlined.People
    )
)
