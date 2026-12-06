package edu.ucb.project.login.presentation.viewmodel

import edu.ucb.project.login.domain.model.User

sealed interface LoginEffect {
    data class NavigateToHome(val user: User) : LoginEffect
    data object NavigateToRegistration : LoginEffect
}
