package global.app.globalintelligence.ui.screens.profile
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import global.app.globalintelligence.R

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient


@Composable
fun RegistrationLoginScreen(
    viewModel: ProfileLoginRegistrationViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navigateToHome: () -> Unit
) {
    val signIn = viewModel.signIn.collectAsStateWithLifecycle()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(
            brush = gradient
        ).verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Surface(
            color = Color.White,
            shape = MaterialTheme.shapes.medium
        ) {
            Image(
                painter = painterResource(id = R.drawable.global),
                contentDescription = stringResource(R.string.global),
                modifier = Modifier.padding(AppDimens.paddingMedium)
                    .align(Alignment.CenterHorizontally).size(AppDimens.iconMedium)
            )
        }
        Spacer(modifier = Modifier.height(AppDimens.paddingLarge))
        Text(
            text = if (signIn.value) stringResource(R.string.globalIn) else stringResource(R.string.joinGlobal),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = if (signIn.value) stringResource(R.string.startInf) else stringResource(R.string.createAccountS),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(AppDimens.paddingLarge))
        GlobalCardTextField(
            viewModel = viewModel,
            signIn = signIn.value,
            navigateToHome = navigateToHome
        )
    }
}

@Composable
private fun GlobalCardTextField(
    viewModel: ProfileLoginRegistrationViewModel,
    signIn: Boolean,
    navigateToHome: () -> Unit
) {

    val fullName = viewModel.fullName.collectAsStateWithLifecycle()
    val emailAddress = viewModel.emailAddress.collectAsStateWithLifecycle()
    val password = viewModel.password.collectAsStateWithLifecycle()
    val confirmPassword = viewModel.confirmPassword.collectAsStateWithLifecycle()
    val agreeTerms = viewModel.agreeTerms.collectAsStateWithLifecycle()

    val enableButton = when {
        signIn -> {
            emailAddress.value.isNotBlank() && password.value.isNotBlank()
        }

        else -> {
            fullName.value.isNotBlank() && emailAddress.value.isNotBlank() && password.value.isNotBlank() && confirmPassword.value.isNotBlank() && agreeTerms.value
        }
    }


    val context = LocalContext.current

    val spacer = Spacer(Modifier.height(AppDimens.dp_10))
    Card(
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(AppDimens.paddingMedium)
        ) {
            spacer
            Text(
                text = if (signIn) stringResource(R.string.welcomeBack) else stringResource(R.string.signUp),
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            if (!signIn) {
                Text(
                    text = stringResource(R.string.fullName),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                spacer
                GlobalTextField(
                    value = fullName.value,
                    onValueChange = { name ->
                        viewModel.onFullNameChanged(name)
                    },
                    label = stringResource(R.string.john),
                    modifier = Modifier.align(Alignment.Start).fillMaxWidth()
                )
                Spacer(Modifier.height(AppDimens.paddingMedium))
            }
            Text(
                text = stringResource(R.string.email),
                style = MaterialTheme.typography.labelMedium,
                color = Color.Black,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            spacer
            GlobalTextField(
                value = emailAddress.value,
                onValueChange = {
                    viewModel.onEmailAddressChanged(it)
                },
                label = stringResource(R.string.youexample),
                modifier = Modifier.align(Alignment.Start).fillMaxWidth()
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            Text(
                text = stringResource(R.string.password),
                style = MaterialTheme.typography.labelMedium,
                color = Color.Black,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            spacer
            GlobalTextField(
                value = password.value,
                onValueChange = {
                    viewModel.onPasswordChanged(it)
                },
                label = if (signIn) stringResource(R.string.enterPass) else stringResource(R.string.createPassword),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.align(Alignment.Start).fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            if (!signIn) {
                Spacer(Modifier.height(AppDimens.paddingMedium))
                Text(
                    text = stringResource(R.string.confirmPassword),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                spacer
                GlobalTextField(
                    value = confirmPassword.value,
                    onValueChange = {
                        viewModel.onConfirmPasswordChanged(it)
                    },
                    label = stringResource(R.string.confirmYPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Password),
                    modifier = Modifier.align(Alignment.Start).fillMaxWidth()
                )
                Spacer(Modifier.height(AppDimens.paddingSmall))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = agreeTerms.value,
                        onCheckedChange = {
                            viewModel.onAgreeTermsChanged(it)
                        },
                        modifier = Modifier.padding(end = AppDimens.paddingSmall)
                    )
                    Text(
                        text = stringResource(R.string.agreeTo),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Black,
                    )
                }
            }

            Spacer(Modifier.height(AppDimens.paddingMedium))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().padding(AppDimens.dp_25),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.textButtonColors(containerColor = Color.Blue, disabledContainerColor = Color.Gray),
                enabled = enableButton
            ) {
                Text(
                    text = if (signIn) stringResource(R.string.signIn) else stringResource(R.string.createAc),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (signIn) {
                TextButton(
                    onClick = {
                        Toast.makeText(context, "navigate to home screen", Toast.LENGTH_SHORT).show()
                        navigateToHome()
                    },
                    modifier = Modifier.fillMaxWidth().align(Alignment.End),
                ) {
                    Text(
                        text = stringResource(R.string.forgetPassword),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Blue,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(AppDimens.paddingSmall))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(
                        color = Color.Black.copy(0.3f),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.orContinue),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = AppDimens.paddingSmall)
                    )
                    HorizontalDivider(
                        color = Color.Black.copy(0.3f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(AppDimens.paddingMedium))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(AppDimens.borderThin, Color.Black),
                        colors = ButtonDefaults.textButtonColors(containerColor = Color.White)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.google),
                                contentDescription = stringResource(R.string.google),
                                modifier = Modifier.size(AppDimens.iconMedium)
                            )
                            Spacer(Modifier.width(AppDimens.paddingSmall))
                            Text(
                                text = stringResource(R.string.google),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                    }

                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(AppDimens.borderThin, Color.Black),
                        colors = ButtonDefaults.textButtonColors(containerColor = Color.White)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.facebook),
                                contentDescription = stringResource(R.string.facebook),
                                modifier = Modifier.size(AppDimens.iconMedium)
                            )
                            Spacer(Modifier.width(AppDimens.paddingSmall))
                            Text(
                                text = stringResource(R.string.facebook),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(AppDimens.paddingMedium))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.dontHaveAcc),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = {
                            viewModel.onSignInClicked(false)
                        },
                    ) {
                        Text(
                            text = stringResource(R.string.signUp),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Blue,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (!signIn) {
                TextButton(
                    onClick = {
                        viewModel.onSignInClicked(true)
                    },
                ) {
                    Text(
                        text = stringResource(R.string.signIn),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Blue,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}



@Composable
fun GlobalTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    OutlinedTextField(
        modifier = modifier
            .fillMaxWidth(),
        maxLines = maxLines,
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = label,
            )
        },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = Color.Blue, unfocusedBorderColor = Color.Black),
        singleLine = singleLine
    )
}