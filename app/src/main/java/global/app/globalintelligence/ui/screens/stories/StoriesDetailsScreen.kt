package global.app.globalintelligence.ui.screens.stories

import android.graphics.drawable.Icon
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.R
import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.ui.screens.common.GlobalTranslate
import global.app.globalintelligence.ui.theme.AppDimens


@Composable
fun StoriesDetailsScreen(
    modifier: Modifier = Modifier,
    onBackClicked: () -> Unit,
    viewModel: StoriesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val article = uiState.selectedArticle
    if (article != null) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(AppDimens.paddingMedium))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimens.paddingSmall)
            ) {
                IconButton(
                    onClick = {
                        onBackClicked()
                        viewModel.clearSelection()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.back),
                        contentDescription = stringResource(R.string.back),
                        tint = Color.Black,
                        modifier = Modifier.size(AppDimens.iconMedium)
                    )
                }
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.article),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black,
                )
            }
            Box(
                modifier = Modifier.fillMaxWidth()
                    .fillMaxWidth()
                    .height(AppDimens.dp_300)
            ) {
                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.loading_img),
                    error = painterResource(R.drawable.ic_connection_error),
                    modifier = modifier.fillMaxSize()
                )
                Text(
                    text = article.category.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(AppDimens.paddingMedium)
                        .background(color = Color.Blue.copy(0.8f), shape = MaterialTheme.shapes.small)
                        .padding(horizontal = AppDimens.paddingSmall, vertical = 6.dp)
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium)
            ) {
                Text(
                    text = "${article.sourceName} . ${article.publishedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(AppDimens.dp_10))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 32.sp
                )
                Spacer(Modifier.height(AppDimens.paddingMedium))

                GlobalTranslate(
                    languages = uiState.availableLanguages,
                    isOpen = {
                        viewModel.loadLanguages()
                        viewModel.clearOnlyCurrentTranslation()
                    },
                    onTranslate = { source, target ->


                        viewModel.translateText(
                            title = article.title,
                            text = article.content,
                            targetName = target.name,
                            targetCode = target.code,
                            sourceName = source?.name,
                        )
                    },
                    loadLanguage = uiState.loadLanguages,
                    translating = uiState.translationLoading,
                    isPreviousTranslationAllowed = uiState.previousTranslations.isNotEmpty(),
                    history = uiState.previousTranslations,
                    currentTranslation = uiState.currentTranslation,
                    onClearAll = {
                        viewModel.clearAllMyTranslations(article.id)
                    },
                    onChipClick = {
                        viewModel.updateCurrentTranslation(it)
                    },
                    onTranslateAnother = { viewModel.clearCurrentTranslation() },
                    clearing = uiState.clearingTranslations
                )

                Spacer(Modifier.height(AppDimens.paddingMedium))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AsyncImage(
                        model = article.sourceIconUrl,
                        contentDescription = article.sourceName,
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.loading_img),
                        error = painterResource(R.drawable.ic_connection_error),
                        modifier = modifier
                            .size(AppDimens.iconMedium)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                    )
                    Spacer(Modifier.width(AppDimens.paddingSmall))
                    Column {
                        Text(
                            text = article.author,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.author),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                    }
                }
                Spacer(Modifier.height(AppDimens.paddingMedium))
                HorizontalDivider(
                    color = Color.Black.copy(0.1f),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(AppDimens.paddingSmall))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StoriesIcon(
                        icon = R.drawable.heart,
                        description = R.string.favourite,
                        numOf = "1123",
                    )
                    StoriesIcon(
                        icon = R.drawable.comment,
                        description = R.string.comment,
                        numOf = "112",
                    )
                    StoriesIcon(
                        icon = R.drawable.arrows,
                        description = R.string.repost,
                        numOf = "23",
                    )
                }
                Spacer(Modifier.height(AppDimens.paddingSmall))
                HorizontalDivider(
                    color = Color.Black.copy(0.1f),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(AppDimens.paddingLarge))
                Text(
                    text = article.content +"  "+ article.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Start
                )
                Spacer(Modifier.height(AppDimens.dp_100))
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator()
        }
    }


}