package edu.ucb.project.register.presentation.state

sealed interface RegisterEffect {
    data object NavigateBackToLogin : RegisterEffect
}
