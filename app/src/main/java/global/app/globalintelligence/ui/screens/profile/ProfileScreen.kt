package global.app.globalintelligence.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import global.app.globalintelligence.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient
import okhttp3.internal.userAgent
import java.util.Locale


enum class ProfileTabs(val title: String) {
    MY_POSTS("My Posts"),
    LIKES("Liked")
}

@Composable
fun ProfileScreen(
    isSettings: Boolean,
    onSettingClicked: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }


    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        ProfileImageAndSetting(
            image = "",
            text = "",
            onImageClicked = {},
            onLogoutClicked = {},
            onSettingClicked = onSettingClicked,
            isSettings = isSettings
        )
        if (isSettings) {
            Spacer(Modifier.height(40.dp))
            ProfileBasicInfo(
                fullName = "Alex Thompson",
                onFullNameChanged = {},
                userName = "@alexThompson",
                onUsernameChanged = {},
                bio = "Tech enthusiast | News junkie | Sharing stories that matter",
                onBioChanged = {}
            )
            Spacer(Modifier.height(20.dp))
            ProfileContactInfo(
                email = "alexthompson@gmail.com",
                onEmailChanged = {},
                location = "San Francisco, CA",
                onLocationChanged = {},
                website = "alexthompson.com",
                onWebsiteChanged = {}
            )
            Spacer(Modifier.height(20.dp))
            ProfileSecurity(
                currentPassword = "",
                onCurrentPassword = {},
                newPassword = "",
                onNewPassword = {},
                confirmPassword = "",
                onConfirmPassword = {},
                onUpdatePassword = {}
            )
            Spacer(Modifier.height(20.dp))
            ProfilePrivacy()
            Spacer(Modifier.height(20.dp))
            ProfileDangerZone()
            Spacer(Modifier.height(20.dp))
        } else {
            ProfileNameAndInfo(
                userName = "Alex Thompson",
                userGmail = "@alexthompson",
                userBio = "Tech enthusiast | News junkie | Sharing stories that matter",
                dateJoined = "Joined January 2024",
                userLocation = "San Franciso, CA",
                numberPost = 87,
                numberOfFollowers = 1245,
                numberOfFollowing = 432
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            HorizontalDivider(
                color = Color.Black.copy(0.1f),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(AppDimens.paddingSmall))
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTabIndex = selectedTab),
                        color = Color.Blue
                    )
                }
            ) {
                ProfileTabs.entries.forEachIndexed { index, tabs ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = tabs.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selectedTab == index) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (selectedTab == index) Color.Blue else Color.Gray
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileNameAndInfo(
    userName: String,
    userGmail: String,
    userBio: String,
    dateJoined: String,
    userLocation: String,
    numberPost: Int,
    numberOfFollowers: Int,
    numberOfFollowing: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(AppDimens.paddingMedium)
    ) {
        Text(
            text = userName,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Black,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = userGmail,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Blue,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = AppDimens.paddingSmall)
        )
        Text(
            text = userBio,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.DarkGray,
            lineHeight = 20.sp,
            modifier = Modifier.padding(vertical = AppDimens.paddingSmall)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium)
        ) {
            ProfileMetaItem(R.drawable.calendar, dateJoined)
            ProfileMetaItem(R.drawable.location, userLocation)
        }
        Spacer(Modifier.height(AppDimens.paddingLarge))
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingLarge),
            modifier = Modifier.fillMaxWidth()
        ) {
            ProfileStatColumn(numberPost.toString(), stringResource(R.string.posts))
            ProfileStatColumn(formatNumber(numberOfFollowers), stringResource(R.string.followers))
            ProfileStatColumn(formatNumber(numberOfFollowing), stringResource(R.string.followering))
        }
    }
}

/**
 * Helper for keep the Metadata (Icon + Text) clean
 */
@Composable
private fun ProfileMetaItem(icon: Int, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = Color.Gray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )
    }
}


/**
 * Helper for the vertical stat items
 */
@Composable
private  fun ProfileStatColumn(count: String, label: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleMedium,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )
    }
}

/**
 * Simple formatter
 */
private fun formatNumber(number: Int): String {
    return if (number >= 1000) "${String.format(Locale.getDefault(),"%.1f", number / 1000.0)}k" else number.toString()
}

@Composable
private fun ProfileImageAndSetting(
    image: String?,
    text: String,
    onSettingClicked: () -> Unit,
    onImageClicked: () -> Unit,
    onLogoutClicked: () -> Unit,
    isSettings: Boolean
) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .height(220.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .height(160.dp)
                .background(brush = gradient)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = AppDimens.paddingLarge, bottom = 0.dp)
                .size(140.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                border = BorderStroke(4.dp, Color.White),
                shadowElevation = 8.dp,
                onClick = if (isSettings) onImageClicked else ({})
            ) {
//            AsyncImage(
//                model = image,
//                contentDescription = text,
//                placeholder = painterResource(R.drawable.loading_img),
//                contentScale = ContentScale.Crop,
//                error = painterResource(R.drawable.ic_connection_error),
//                modifier = Modifier.fillMaxSize()
//            )
                Image(
                    painter = painterResource(R.drawable.manz),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (isSettings) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).size(40.dp).offset(x = (-4).dp, y = (-4).dp),
                    shape = CircleShape,
                    color = Color.Blue,
                    onClick = onImageClicked
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.camera),
                            contentDescription = stringResource(R.string.changePic),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }



        if (!isSettings) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, top = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onSettingClicked,
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.LightGray.copy(0.4f), shape = RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.setting),
                        contentDescription = stringResource(R.string.settings),
                        tint = Color.Black,
                        modifier = Modifier.size(AppDimens.iconSmall)
                    )
                }
                IconButton(
                    onClick = onLogoutClicked,
                    modifier = Modifier.size(44.dp).background(Color(0xFFFFE5E5), shape = RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.logout),
                        contentDescription = stringResource(R.string.logout),
                        tint = Color.Red,
                        modifier = Modifier.size(AppDimens.iconSmall)
                    )
                }
            }
        }

    }
}

// settings

@Composable
private fun ProfileSecurity(
    currentPassword: String,
    onCurrentPassword: (String) -> Unit,
    newPassword: String,
    onNewPassword: (String) -> Unit,
    confirmPassword: String,
    onConfirmPassword: (String) -> Unit,
    onUpdatePassword: () -> Unit
) {
    var isSecurity by remember { mutableStateOf(false) }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.security),
                    contentDescription = stringResource(R.string.security),
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.security),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))
            Button(
                onClick = { isSecurity = !isSecurity },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color.Black),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium)
                ) {
                    Text(
                        text = stringResource(R.string.changePass),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        painter = painterResource(R.drawable.downarrow),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            AnimatedVisibility(isSecurity) {
                Column(
                    modifier = Modifier.padding(top = AppDimens.paddingLarge)
                ) {
                    GlobalTextField(
                        value = currentPassword,
                        onValueChange = onCurrentPassword,
                        label = stringResource(R.string.currentPass)
                    )
                    Spacer(Modifier.height(AppDimens.dp_10))
                    GlobalTextField(
                        value = newPassword,
                        onValueChange = onNewPassword,
                        label = stringResource(R.string.newPass)
                    )
                    Spacer(Modifier.height(AppDimens.dp_10))
                    GlobalTextField(
                        value = confirmPassword,
                        onValueChange = onConfirmPassword,
                        label = stringResource(R.string.confirmPassword)
                    )
                    Spacer(Modifier.height(AppDimens.dp_10))
                    Button(
                        onClick = onUpdatePassword,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.updatePass),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePrivacy() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.preferences),
                    contentDescription = stringResource(R.string.privacyAndP),
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.privacyAndP),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))

            ProfilePrivacyAndSwitch(
                text = stringResource(R.string.privateAccount),
                text1 = stringResource(R.string.onlyFollowers),
                checked = false,
                onCheckedChange = {}
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            ProfilePrivacyAndSwitch(
                text = stringResource(R.string.showAct),
                text1 = stringResource(R.string.letOthers),
                checked = true,
                onCheckedChange = {}
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            ProfilePrivacyAndSwitch(
                text = stringResource(R.string.pushNot),
                text1 = stringResource(R.string.receiveNot),
                checked = true,
                onCheckedChange = {}
            )
        }

    }
}

@Composable
private fun ProfileDangerZone() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            )
        ) {
            Text(
                text = stringResource(R.string.dangerZone),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Red,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(AppDimens.paddingLarge))
            OutlinedButton(
                onClick = {},
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                ),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(2.dp, color = Color.Red),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.deactivateAccount),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Red,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = stringResource(R.string.deleteAccount),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ProfilePrivacyAndSwitch(
    text: String,
    text1: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f).padding(end = AppDimens.paddingSmall)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = text1,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Justify,
                maxLines = 2
            )
        }
        GlobalSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun GlobalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.semantics { contentDescription = "Switch" }
    )
}

@Composable
private fun ProfileBasicInfo(
    fullName: String,
    onFullNameChanged: (String) -> Unit,
    userName: String,
    onUsernameChanged: (String) -> Unit,
    bio: String,
    onBioChanged: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
       Column(
           modifier = Modifier.padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingLarge)
       ) {
           Row(
               verticalAlignment = Alignment.CenterVertically,
               modifier = Modifier.fillMaxWidth()
           ) {
               Icon(
                   painter = painterResource(R.drawable.user),
                   contentDescription = stringResource(R.string.basicInfo),
                   tint = Color.Blue,
                   modifier = Modifier.size(20.dp)
               )
               Spacer(Modifier.width(AppDimens.paddingSmall))
               Text(
                   text = stringResource(R.string.basicInfo),
                   style = MaterialTheme.typography.titleMedium,
                   fontWeight = FontWeight.ExtraBold,
                   color = Color.Black
               )
           }
           Spacer(Modifier.height(AppDimens.paddingLarge))

           ProfileTextLabel(text = stringResource(R.string.fullName))
           GlobalTextField(
               value = fullName,
               onValueChange = onFullNameChanged,
               label = fullName
           )
           Spacer(Modifier.height(AppDimens.paddingMedium))
           ProfileTextLabel(stringResource(R.string.userName))
           GlobalTextField(
               value = userName,
               onValueChange = onUsernameChanged,
               label = userName
           )
           Spacer(Modifier.height(AppDimens.paddingMedium))
           ProfileTextLabel(stringResource(R.string.bio))
           GlobalTextField(
               modifier = Modifier.height(120.dp),
               value = bio,
               onValueChange = { if (it.length <= 160) onBioChanged(it) },
               label = bio,
               singleLine = false,
               maxLines = 5
           )
           Text(
               text = "${bio.count()}/160",
               style = MaterialTheme.typography.labelSmall,
               color = if (bio.length >= 150) Color.Red else Color.Gray,
               textAlign = TextAlign.End,
               modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
           )
       }
    }
}

@Composable
private fun ProfileContactInfo(
    email: String,
    onEmailChanged: (String) -> Unit,
    location: String,
    onLocationChanged: (String) -> Unit,
    website: String,
    onWebsiteChanged: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingLarge)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.email),
                    contentDescription = stringResource(R.string.email),
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.contactInfo),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))

            ProfileTextLabel(text = stringResource(R.string.email))
            GlobalTextField(
                value = email,
                onValueChange = onEmailChanged,
                label = email
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.location),
                    contentDescription = stringResource(R.string.location),
                    tint = Color.Black,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                ProfileTextLabel(stringResource(R.string.location))
            }
            GlobalTextField(
                value = location,
                onValueChange = onLocationChanged,
                label = location
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.link),
                    contentDescription = stringResource(R.string.link),
                    tint = Color.Black,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                ProfileTextLabel(stringResource(R.string.website))
            }
            GlobalTextField(
                value = website,
                onValueChange = onWebsiteChanged,
                label = website,
            )
        }
    }
}

@Composable
private fun ProfileTextLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = Color.Black,
        textAlign = TextAlign.Start,
        modifier = modifier
            .fillMaxWidth()
    )
}
