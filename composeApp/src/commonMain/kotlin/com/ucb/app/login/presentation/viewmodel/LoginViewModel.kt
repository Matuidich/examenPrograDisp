package com.ucb.app.login.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucb.app.login.domain.model.LoginModel
import com.ucb.app.login.domain.usecase.DoLoginUseCase
import com.ucb.app.login.presentation.state.LoginEffect
import com.ucb.app.login.presentation.state.LoginEvent
import com.ucb.app.login.presentation.state.LoginUiState
import com.ucb.app.warehouse.domain.FormRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class LoginViewModel(
    val loginUseCase: DoLoginUseCase,
    private val formRepository: FormRepository
): ViewModel() {

    //mutable  observable (state)
    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    init {
        // PUNTO 6: Guardado automático cada 30 segundos de los cambios en el estado
        viewModelScope.launch {
            _state
                .debounce(30000) // 30 segundos
                .collectLatest { uiState ->
                    // Guardamos el email y password como un borrador
                    val draft = "email:${uiState.email},password:${uiState.password}"
                    formRepository.saveFormDraft(draft)
                }
        }

        // Recuperar borrador inicial
        viewModelScope.launch {
            formRepository.getFormDraft()?.let { draft ->
                // Aquí podrías parsear el string y actualizar el estado inicial
                // _state.value = _state.value.copy(email = ..., password = ...)
            }
        }
    }

    //effect mutable observable ( shared)
    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect = _effect.asSharedFlow()

    //events
    fun onEvent(event: LoginEvent) {
        when(event) {
            LoginEvent.OnClick -> sendLogin()
            is LoginEvent.OnEmailChanged -> {
                _state.value = _state.value.copy(email = event.value)
            }
            is LoginEvent.OnPasswordChanged -> {
                _state.value = _state.value.copy(password = event.value)
            }
        }
    }

    private fun sendLogin() {
        val model = LoginModel(
            _state.value.email,
            _state.value.password
        )
        viewModelScope.launch {
            loginUseCase.invoke(model)
        }

    }

    //effects
    private fun emit(effect: LoginEffect) {
        viewModelScope.launch {
            _effect.emit(effect)
        }
    }
}