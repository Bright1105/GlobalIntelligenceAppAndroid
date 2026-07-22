package global.app.globalintelligence.ui.screens.ads

import android.app.Activity
import android.widget.Toast
import global.app.globalintelligence.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.service.adsmanager.AdManager
import global.app.globalintelligence.service.adsmanager.AdsState
import global.app.globalintelligence.ui.screens.common.GlobalAnimate
import global.app.globalintelligence.ui.screens.common.GlobalAnimateContent
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardScreen(
    popUp: () -> Unit,
    viewModel: RewardViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val adsState = viewModel.adsState.collectAsStateWithLifecycle()
    val creditsState = viewModel.creditsState.collectAsStateWithLifecycle()


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = popUp
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.back),
                            contentDescription = stringResource(R.string.back),
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.earnC),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FB)).padding(innerPadding).padding(AppDimens.paddingLarge),
            verticalArrangement = Arrangement.spacedBy(AppDimens.paddingLarge)
        ) {
            CreditHeader(totalCredits = creditsState.value.totalCredits.toString(), earnedToday = creditsState.value.earnedToday.toString())
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium)
            ) {
                StatCard(Modifier.weight(1f), R.drawable.calendar, "2", "Ads Today", Color.Blue)
                StatCard(Modifier.weight(1f), R.drawable.loyalty, creditsState.value.earnedToday.toString(), "Today", Color(0xFF4CAF50))
                StatCard(Modifier.weight(1f), R.drawable.trend, "225", "this Week", Color(0xFF9C27B0))
            }
            AdItemCard(
                adsState = adsState.value,
                onShowAd = { activity ->
                    viewModel.showAd(
                        activity = activity,
                        onAdNotReady = {
                            Toast.makeText(context, "Ad is still loading...", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            )
        }
    }
}


@Composable
private fun CreditHeader(totalCredits: String, earnedToday: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.background(gradient).padding(AppDimens.paddingLarge)) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            "Total Credits",
                            color = Color.White.copy(0.8f),
                            fontSize = 16.sp
                        )
                        Text(
                            totalCredits,
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = CircleShape,
                        color = Color.White.copy(0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("$", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.trend),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("+$earnedToday", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, icon: Int, value: String, label: String, iconTint: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconTint.copy(0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(icon), null, tint = iconTint, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text(label, color = Color.Gray, fontSize = 12.sp)
        }
    }
}


@Composable
private fun AdItemCard(
    adsState: AdsState,
    onShowAd: (Activity) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val isLoaded = adsState.rewardedAd != null
    val isLoading = adsState.isAdLoading

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(AppDimens.paddingMedium)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(12.dp))
                        .background(gradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.see), null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.premiumS),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "Watch and earn 100 credits!",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
                Button(
                    onClick = {
                        activity?.let {
                           onShowAd(it)
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isLoading) Color.Gray else Color.Transparent),
                    modifier = Modifier.background(gradient, RoundedCornerShape(12.dp))
                ) {
                    GlobalAnimateContent(isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (it) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Loading....")
                            } else {
                                Text(
                                    text = "Watch ->" ,
                                    color = Color.White
                                )


                            }
                        }

                    }
                }
            }
        }
    }
}