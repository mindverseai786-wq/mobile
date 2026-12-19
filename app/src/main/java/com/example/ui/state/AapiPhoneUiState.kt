package com.example.ui.state

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class YesChoice {
    FIRST_YES,
    SECOND_YES,
}

data class AapiPhoneUiState(
    val isCelebrating: Boolean = false,
    val selectedChoice: YesChoice? = null,
    val confettiBurstId: Int = 0,
    val characterPokeCount: Int = 0,
)

class AapiPhoneViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AapiPhoneUiState())
    val uiState: StateFlow<AapiPhoneUiState> = _uiState.asStateFlow()

    fun onYesClicked(choice: YesChoice) {
        _uiState.update { current ->
            current.copy(
                isCelebrating = true,
                selectedChoice = choice,
                confettiBurstId = current.confettiBurstId + 1,
            )
        }
    }

    fun onReplayConfetti() {
        _uiState.update { current ->
            current.copy(confettiBurstId = current.confettiBurstId + 1)
        }
    }

    fun onCharacterTapped() {
        _uiState.update { current ->
            current.copy(characterPokeCount = current.characterPokeCount + 1)
        }
    }

    fun onReset() {
        _uiState.update { current ->
            current.copy(
                isCelebrating = false,
                selectedChoice = null,
            )
        }
    }
}
