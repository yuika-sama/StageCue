package com.stagecue.shared.mvi

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

interface UiState
interface UiIntent
interface UiEffect

/**
 * Pure Kotlin MVI store (KMP-ready) enforcing Unidirectional Data Flow:
 * Intent -> Reduce/Effect -> Immutable StateFlow<S> + one-shot Flow<E>.
 */
abstract class MviStore<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    protected val currentState: S
        get() = _state.value

    abstract fun processIntent(intent: I)

    protected fun setState(reducer: S.() -> S) {
        _state.update(reducer)
    }

    protected fun sendEffect(effect: E) {
        _effects.trySend(effect)
    }
}
