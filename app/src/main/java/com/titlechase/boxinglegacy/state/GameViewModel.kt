package com.titlechase.boxinglegacy.state

import androidx.lifecycle.ViewModel
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.MonthSummary
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.newCareer
import com.titlechase.boxinglegacy.sim.advanceWorld
import com.titlechase.boxinglegacy.sim.generateWorld
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class GameViewModel : ViewModel() {

    private val _career = MutableStateFlow<CareerState?>(null)
    val career: StateFlow<CareerState?> = _career.asStateFlow()

    private val _world = MutableStateFlow(generateWorld())
    val world: StateFlow<WorldState> = _world.asStateFlow()

    fun createCareer(fighter: Fighter, difficulty: Difficulty) {
        _career.value = newCareer(fighter, difficulty)
    }

    fun abandonCareer() {
        _career.value = null
    }

    fun advanceMonth(): MonthSummary {
        val current = _career.value
            ?: return MonthSummary(
                month = 1,
                year = 1960,
                moneyChange = 0,
                conditionChange = 0,
                ageChanged = false,
                headlines = emptyList(),
                rankChange = 0
            )

        val isJanuaryRollover = current.month == 12
        val newMonth = if (isJanuaryRollover) 1 else current.month + 1
        val newYear = if (isJanuaryRollover) current.year + 1 else current.year
        val newCondition = (current.condition + 10).coerceAtMost(100)
        val conditionChange = newCondition - current.condition
        val newCash = (current.cash - 200).coerceAtLeast(0)

        val updated = current.copy(
            fighter = if (isJanuaryRollover) {
                current.fighter.copy(age = current.fighter.age + 1)
            } else {
                current.fighter
            },
            month = newMonth,
            year = newYear,
            condition = newCondition,
            cash = newCash,
            netWorth = newCash,
            followers = current.followers + Random.nextInt(0, 4)
        )

        val newWorld = advanceWorld(_world.value)

        _career.value = updated
        _world.value = newWorld

        return MonthSummary(
            month = newMonth,
            year = newYear,
            moneyChange = -200,
            conditionChange = conditionChange,
            ageChanged = isJanuaryRollover,
            headlines = newWorld.news.take(3).map { it.headline },
            rankChange = 0
        )
    }
}
