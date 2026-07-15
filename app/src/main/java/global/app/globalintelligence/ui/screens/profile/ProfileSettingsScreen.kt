package global.app.globalintelligence.ui.screens.profile

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.R


@Composable
fun ProfileSettingsScreen(
    onLogoutClicked: () -> Unit,
    viewModel: ProfileLoginRegistrationViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    var deleteAccount by rememberSaveable { mutableStateOf(false) }

    if (deleteAccount) {
        GlobalAlert(
            content = {
                Text(
                    text = stringResource(R.string.wantToDeleteAcc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            },
            title = stringResource(R.string.deleteAccount),
            onDismissClicked = { deleteAccount = !deleteAccount },
            onConfirmClicked = {
                viewModel.deleteAccount(onDeleteSuccess = onLogoutClicked)
            },
            confirmButtonText = stringResource(R.string.confirm),
            isLoading = false
        )
    }
}