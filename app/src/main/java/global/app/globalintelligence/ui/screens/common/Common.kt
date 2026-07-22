package global.app.globalintelligence.ui.screens.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import global.app.globalintelligence.R
import global.app.globalintelligence.model.PreviousTranslation
import global.app.globalintelligence.service.translation.AvailableLanguage
import global.app.globalintelligence.ui.screens.posts.formateTimeStamp
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient


@Composable
fun GlobalTranslate(
    languages: List<AvailableLanguage>,
    isOpen: () -> Unit,
    loadLanguage: Boolean,
    translating: Boolean,
    onTranslate: (source: AvailableLanguage?, target: AvailableLanguage) -> Unit,
    isPreviousTranslationAllowed: Boolean,
    history: List<PreviousTranslation>,
    currentTranslation: PreviousTranslation?,
    onClearAll: () -> Unit,
    onChipClick: (PreviousTranslation) -> Unit,
    onTranslateAnother: () -> Unit,
    clearing: Boolean
) {
    var translate by remember { mutableStateOf(false) }


    var rotationAngle by remember { mutableStateOf(0f) }

    var sourceLanguage by remember { mutableStateOf<AvailableLanguage?>(null) }
    var targetLanguage by remember { mutableStateOf<AvailableLanguage?>(null) }

    GlobalAnimateContent(translate) { isTranslate ->
        if (isTranslate) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1A73E8))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.global),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(1.dp))
                        Text(
                            text = stringResource(R.string.translate),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { translate = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.cancelr),
                                contentDescription = "Close",
                                tint = Color.White.copy(0.8f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        LanguageSelector(
                            selected = sourceLanguage?.name ?: "Detect",
                            options = languages.map { it.name },
                            onSelected = {  name ->
                                sourceLanguage = languages.find { it.name == name }
                                onTranslateAnother()
                            },
                            isLoading = loadLanguage,
                            modifier = Modifier.weight(1f)
                        )

                        val rotation by animateFloatAsState(
                            targetValue = rotationAngle,
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                            label = "SwapRotation"
                        )

                        IconButton(
                            onClick = {
                                rotationAngle += 180f
                                val temp = sourceLanguage
                                sourceLanguage = targetLanguage
                                targetLanguage = temp
                            },
                            modifier = Modifier
                                .graphicsLayer {
                                    rotationZ = rotation
                                }
                                .size(36.dp)
                                .border(1.dp, Color.LightGray.copy(0.5f), CircleShape)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrows),
                                contentDescription = "Swap",
                                tint = Color(0xFF1A73E8),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        LanguageSelector(
                            selected = targetLanguage?.name ?: "Select",
                            options = languages.map { it.name },
                            onSelected = { name -> targetLanguage = languages.find { it.name == name }; onTranslateAnother() },
                            isLoading = loadLanguage,
                            modifier = Modifier.weight(1f)
                        )
                    }


                    if (isPreviousTranslationAllowed) {
                        PreviousTranslate(
                            history = history,
                            currentTranslation = currentTranslation,
                            onClearAll = onClearAll,
                            onChipClick = onChipClick,
                            onTranslateAnother = onTranslateAnother,
                            clearing = clearing
                        )
                    } else {

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = { targetLanguage?.let { onTranslate(sourceLanguage, it) } },
                            enabled = targetLanguage != null && !loadLanguage && !translating,
                            modifier = Modifier
                                .fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(26.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8), disabledContainerColor = Color.LightGray.copy(0.3f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlobalCrossfade(translating) { loading ->
                                    if (loading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.global),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))

                                AnimatedContent(
                                    targetState = targetLanguage?.name,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "ButtonText"
                                ) { target ->
                                    Text(
                                        text = "Translate to ${target ?: "..."}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                            }
                        }
                    }

                }

            }
        } else {
            TranslateBadge(onClick = { translate = true; isOpen() })
        }
    }
}

@Composable
private fun PreviousTranslate(
    history: List<PreviousTranslation>,
    currentTranslation: PreviousTranslation?,
    onClearAll: () -> Unit,
    clearing: Boolean,
    onChipClick: (PreviousTranslation) -> Unit,
    onTranslateAnother: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(AppDimens.paddingSmall)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.clock),
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.previousT).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onClearAll, enabled = !clearing,contentPadding = PaddingValues(0.dp)) {

                GlobalCrossfade(clearing) {isClearing ->
                    if (isClearing) {
                        CircularProgressIndicator(
                            color = Color.Red,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.clearAll),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red.copy(alpha = 0.7f)
                        )
                    }
                }


            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(history) { item ->
                TranslationHistoryChip(item = item, onClick = { onChipClick(item) }, selected = currentTranslation?.targetLangCode == item.targetLangCode)
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = onTranslateAnother,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(width = 1.dp, color = Color(0xFF1A73E8)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1A73E8))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.refresh),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.translateA),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        currentTranslation?.let {
            PreviousResultCard(it)
        }
    }
}

@Composable
private fun TranslationHistoryChip(
    item: PreviousTranslation,
    onClick: () -> Unit,
    selected: Boolean
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (selected) Color(0xFF1A73E8) else Color.LightGray.copy(0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(item.sourceLangCode, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Icon(painter = painterResource(R.drawable.forward), null, modifier = Modifier.size(14.dp), tint = Color.Gray)
            Text(item.targetLangCode, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Text("${item.sourceLangName}->${item.targetLangName}", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PreviousResultCard(
    previousTranslation: PreviousTranslation
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = previousTranslation.targetLangCode,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = previousTranslation.targetLangName.uppercase(),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1A73E8)
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = formateTimeStamp(previousTranslation.timestamp),
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Spacer(Modifier.height(12.dp))
            if (previousTranslation.translatedTitle.isNotEmpty()) {
                Text(
                    text = previousTranslation.translatedTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = previousTranslation.translatedText,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 24.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
private fun LanguageSelector(
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(1.dp, Color.LightGray.copy(0.5f), RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .clickable { expanded = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selected,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                maxLines = 1
            )
            GlobalCrossfade(isLoading) {
                if (it) {
                    CircularProgressIndicator(
                        color = Color.Blue,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.downarrow),
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }


        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
                .heightIn(max = 300.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun TranslateBadge(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color(0xFF1A73E8).copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF1A73E8).copy(alpha = 0.2f)),
        modifier = Modifier.padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.global),
                contentDescription = null,
                tint = Color(0xFF1A73E8),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.translate),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A73E8)
            )
        }
    }
}

@Composable
fun GlobalAnimate(
    visible: Boolean,
    content: @Composable (() -> Unit)
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.9f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f)
    ) {
        content()
    }
}

@Composable
fun GlobalAnimateContent(
    target: Boolean,
    content: @Composable (AnimatedContentScope.(Boolean) -> Unit)
) {
    AnimatedContent(
        targetState = target,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it } + fadeOut())
            } else {
                (slideInHorizontally { -it } + fadeIn()) togetherWith
                        (slideOutHorizontally { it } + fadeOut())
            }
        },
        content = content,
        label = "ViewMode"
    )
}

@Composable
fun GlobalCrossfade(
    target: Boolean,
    content: @Composable ((Boolean) -> Unit)
) {
    Crossfade(
        targetState = target,
        label = "LoadingState",
        content = content
    )
}

