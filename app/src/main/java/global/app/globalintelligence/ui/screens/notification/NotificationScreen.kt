package global.app.globalintelligence.ui.screens.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import global.app.globalintelligence.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import global.app.globalintelligence.notification.AppNotification
import global.app.globalintelligence.notification.NotificationType
import global.app.globalintelligence.ui.screens.common.GlobalAnimateContent
import global.app.globalintelligence.ui.screens.posts.EmptyPostsState
import global.app.globalintelligence.ui.screens.profile.formatTimestamp


@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    navigateTo: (String, String, String) -> Unit
) {
    val state = viewModel.notificationState.value

    GlobalAnimateContent(state.items.isEmpty()) { ifEmpty ->
        if (ifEmpty) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                EmptyPostsState(message = "Notification is Empty", category = "")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.items, key = { it.id }) { notification ->
                    NotificationItem(
                        notification = notification,
                        onClick = { navigateTo(notification.contentId, notification.fromUserId, notification.type.name) }
                    )
                    HorizontalDivider(color = Color.LightGray.copy(0.3f), modifier = Modifier.padding(horizontal = 16.dp))
                }

                item {
                    LaunchedEffect(Unit) {
                        if (!state.endReached && !state.isLoading) {
                            viewModel.loadNextNotifications()
                        }
                    }

                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }

}


@Composable
private fun NotificationItem(
    notification: AppNotification,
    onClick: () -> Unit
) {

    val (iconRes, iconTint) = when(notification.type) {
        NotificationType.LIKE_POST,  NotificationType.LIKE_REEL -> R.drawable.heartr to Color.Red
        NotificationType.COMMENT_POST,  NotificationType.COMMENT_REEL -> R.drawable.chat to Color.Blue
        NotificationType.NEW_POST -> R.drawable.post to Color(0xFF673AB7)
        NotificationType.FOLLOW -> R.drawable.follow to Color(0xFF4CAF50)
    }


    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = notification.fromUserProfilePic,
            contentDescription = notification.fromUserName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.LightGray.copy(0.3f))
        )
        Spacer(Modifier.width(12.dp))
        NotificationContent(
            icon = iconRes,
            username = notification.fromUserName,
            text = notification.text,
            time = formatTimestamp(notification.timestamp),
            iconTint = iconTint,
            modifier = Modifier.weight(1f)
        )

        if (!notification.isRead) {
            Box(
                modifier = Modifier.padding(start = 8.dp).size(10.dp).clip(CircleShape).background(Color(0xFF2196F3))
            )
        }

    }
}

@Composable
private fun NotificationContent(
    icon: Int,
    username: String,
    text: String,
    time: String,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = buildAnnotatedString {
                appendInlineContent("typeIcon", "[icon]")
                append(" ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color.Black)) {
                    append(username)
                }
                append(" ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Normal, color = Color.Black)) {
                    append(text)
                }
            },
            inlineContent = mapOf(
                "typeIcon" to InlineTextContent(
                    placeholder = Placeholder(16.sp, 16.sp, PlaceholderVerticalAlign.Center)
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = iconTint
                    )
                }
            ) ,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}