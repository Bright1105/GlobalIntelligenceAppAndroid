package global.app.globalintelligence.ui.screens.profile
import android.util.Log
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient
import kotlinx.coroutines.launch


@Composable
fun RegistrationLoginScreen(
    viewModel: ProfileLoginRegistrationViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(
            brush = gradient
        ).verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Surface(
            color = Color.White,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.size(80.dp),
            shadowElevation = AppDimens.cardElevation
        ) {
            Image(
                painter = painterResource(id = R.drawable.globalnetwork),
                contentDescription = stringResource(R.string.global),
                modifier = Modifier.padding(AppDimens.paddingSmall)
                    .fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(AppDimens.paddingLarge))
        Text(
            text = if (uiState.isSignInMode) stringResource(R.string.globalIn) else stringResource(R.string.joinGlobal),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = if (uiState.isSignInMode) stringResource(R.string.startInf) else stringResource(R.string.createAccountS),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(AppDimens.paddingLarge))
        GlobalCardTextField(
            viewModel = viewModel,
            signIn = uiState.isSignInMode,
            navigateToHome = navigateToHome
        )
    }
}

@Composable
private fun PasswordRequirementsList(requirements: PasswordRequirements) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(Color.Gray.copy(0.05f), MaterialTheme.shapes.small)
            .padding(12.dp)
    ) {
        Text(
            text = stringResource(R.string.PasswordMust),
            style = MaterialTheme.typography.labelMedium,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        RequirementItem(R.string.passwordC, requirements.hasMinLength)
        RequirementItem(R.string.passwordUL, requirements.hasUppercase)
        RequirementItem(R.string.passwordN, requirements.hasDigit)
        RequirementItem(R.string.passwordS, requirements.hasSpecialChar)
    }
}

@Composable
private fun RequirementItem(text: Int, isMet: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Icon(
            painter = painterResource(if (isMet) R.drawable.check else R.drawable.cancelr),
            contentDescription = stringResource(if (isMet) R.string.passwordR else R.string.passwordRN),
            tint = if (isMet) Color(0xFF4CAF50) else Color.Gray,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.labelSmall,
            color = if (isMet) Color.Black else Color.Gray
        )
    }
}

val WEB_CLIENT_ID = "929089334231-3m0d9s99c9h4t31vebhph6oqe5r1ohhu.apps.googleusercontent.com"

@Composable
private fun GlobalCardTextField(
    viewModel: ProfileLoginRegistrationViewModel,
    signIn: Boolean,
    navigateToHome: () -> Unit
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val spacer = Spacer(Modifier.height(AppDimens.dp_10))

    val scope = rememberCoroutineScope()
    val credentialManager = CredentialManager.create(context)

    LaunchedEffect(uiState.signErrorMessage) {
        uiState.signErrorMessage?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }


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
            if (uiState.emailError != null) {
                Text(
                    text = uiState.emailError!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Red,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = stringResource(R.string.email),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            spacer
            GlobalTextField(
                value = uiState.email,
                onValueChange = {
                    viewModel.onEmailAddressChanged(it)
                },
                label = stringResource(R.string.youexample),
                modifier = Modifier.align(Alignment.Start).fillMaxWidth(),
                isError = uiState.emailError != null
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            if (uiState.passwordError != null) {
                Text(
                    text = uiState.passwordError!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Red,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = stringResource(R.string.password),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            spacer
            GlobalTextField(
                value = uiState.password,
                onValueChange = {
                    viewModel.onPasswordChanged(it)
                },
                label = if (signIn) stringResource(R.string.enterPass) else stringResource(R.string.createPassword),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.align(Alignment.Start).fillMaxWidth(),
                isError = uiState.passwordError != null
            )
            if (!signIn && uiState.password.isNotEmpty()) {
                PasswordRequirementsList(uiState.passwordRequirements)
            }
            if (!signIn) {
                Spacer(Modifier.height(AppDimens.paddingMedium))
                if (uiState.confirmPasswordError != null) {
                    Text(
                        text = uiState.confirmPasswordError!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Red,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = stringResource(R.string.confirmPassword),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Black,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                spacer
                GlobalTextField(
                    value = uiState.confirmPassword,
                    onValueChange = {
                        viewModel.onConfirmPasswordChanged(it)
                    },
                    label = stringResource(R.string.confirmYPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.align(Alignment.Start).fillMaxWidth(),
                    isError = uiState.confirmPasswordError != null
                )
                Spacer(Modifier.height(AppDimens.paddingSmall))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = uiState.agreeTerms,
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
            if (signIn) {
                TextButton(
                    onClick = {
                        Toast.makeText(context, "navigate to home screen", Toast.LENGTH_SHORT)
                            .show()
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
            }

            Button(
                onClick = { viewModel.onAuthenticate(
                    navigateToHome = navigateToHome
                )},
                modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimens.dp_25, vertical = AppDimens.paddingMedium),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.textButtonColors(containerColor = Color.Blue, disabledContainerColor = Color.Gray),
                enabled = viewModel.isFormValid() && !uiState.signLoading
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.signLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (signIn) stringResource(R.string.signIn) else stringResource(R.string.createAc),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(AppDimens.paddingMedium))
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
                    text = if (signIn) stringResource(R.string.orContinue) else stringResource(R.string.orSign),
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
                    onClick = {
                        val googleOption = GetGoogleIdOption.Builder()
                            .setFilterByAuthorizedAccounts(uiState.isSignInMode)
                            .setAutoSelectEnabled(true)
                            .setServerClientId(WEB_CLIENT_ID)
                            .build()

                        val request = GetCredentialRequest.Builder()
                            .addCredentialOption(googleOption)
                            .build()

                        scope.launch {
                            try {
                                val result = credentialManager.getCredential(
                                    request = request,
                                    context = context
                                )
                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)

                                viewModel.onGoogleSignInResult(
                                    idToken = googleIdTokenCredential.idToken,
                                    navigateToHome = navigateToHome
                                )
                            } catch (e: GetCredentialException) {
                                Log.e("Auth", "Google Sign In Canceled of Failed: ${e.message}")
                            } catch (e: Exception) {
                                Toast.makeText(context, "An error occurred", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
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
                        if (uiState.googleSignLoading) {
                            Spacer(Modifier.width(AppDimens.paddingSmall))
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Blue, strokeWidth = 2.dp)
                        }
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
                    text = if (signIn) stringResource(R.string.dontHaveAcc) else stringResource(R.string.haveAnAcc),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = {
                        viewModel.onToggleMode()
                    },
                ) {
                    Text(
                        text = if (signIn) stringResource(R.string.signUp) else stringResource(R.string.signIn),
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
    leadIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    isError: Boolean = false,
    readOnly: Boolean = false,
    shape: Shape = MaterialTheme.shapes.medium
) {
    OutlinedTextField(
        modifier = modifier
            .fillMaxWidth(),
        maxLines = maxLines,
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        placeholder = {
            Text(
                text = label,
            )
        },
        trailingIcon = trailingIcon,
        leadingIcon = leadIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color.Blue,
            unfocusedBorderColor = Color.Black,
            errorBorderColor = Color.Red,
            disabledTextColor = Color.Black
        ),
        isError = isError,
        singleLine = singleLine
    )
}