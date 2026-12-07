package com.titlechase.boxinglegacy.state

import androidx.lifecycle.ViewModel
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.newCareer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {

    private val _career = MutableStateFlow<CareerState?>(null)
    val career: StateFlow<CareerState?> = _career.asStateFlow()

    fun createCareer(fighter: Fighter, difficulty: Difficulty) {
        _career.value = newCareer(fighter, difficulty)
    }

    fun abandonCareer() {
        _career.value = null
    }
}
