package edu.ucb.project.login.presentation.viewmodel

sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToRegistration : LoginEffect
}
