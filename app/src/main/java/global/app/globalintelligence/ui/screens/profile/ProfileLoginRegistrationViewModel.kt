package global.app.globalintelligence.ui.screens.profile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow


class ProfileLoginRegistrationViewModel(

) : ViewModel() {

    val fullName = MutableStateFlow("")
    val emailAddress = MutableStateFlow("")
    val password = MutableStateFlow("")
    val confirmPassword = MutableStateFlow("")
    val agreeTerms = MutableStateFlow(false)

    val signIn = MutableStateFlow(true)

    fun onSignInClicked(signIn: Boolean) {
        this.signIn.value = signIn
    }



    fun onFullNameChanged(name: String) {
        fullName.value = name
    }

    fun onEmailAddressChanged(email: String) {
        emailAddress.value = email
    }

    fun onPasswordChanged(pass: String) {
        password.value = pass
    }

    fun onConfirmPasswordChanged(pass: String) {
        confirmPassword.value = pass
    }

    fun onAgreeTermsChanged(agree: Boolean) {
        agreeTerms.value = agree
    }
}
