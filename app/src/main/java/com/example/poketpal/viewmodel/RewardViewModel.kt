package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.core.utils.GamificationEngine
import com.example.poketpal.model.Badge
import com.example.poketpal.model.Reward
import com.example.poketpal.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RewardUiState(
    val user: User? = null,
    val availableRewards: List<Reward> = emptyList(),
    val earnedBadges: List<Badge> = emptyList(),
    val lockedBadges: List<Badge> = emptyList(),
    val isLoading: Boolean = false,
    val rewardRedeemed: Boolean = false
)

@HiltViewModel
class RewardViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(RewardUiState())
    val uiState: StateFlow<RewardUiState> = _uiState.asStateFlow()

    init {
        loadRewardsData()
    }

    private fun loadRewardsData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Mocking user and data
            val mockUser = User(
                uid = "child_123",
                name = "Alex",
                xp = 1250,
                level = GamificationEngine.calculateLevel(1250),
                coins = 500,
                badges = listOf("1", "2"),
                streak = 7
            )
            
            val allBadges = GamificationEngine.availableBadges
            val earned = allBadges.filter { mockUser.badges.contains(it.id) }
            val locked = allBadges.filter { !mockUser.badges.contains(it.id) }
            
            val rewards = listOf(
                Reward("1", "New Avatar", "Unlock a cool robot avatar", 100, ""),
                Reward("2", "Dark Theme", "Unlock premium dark theme", 200, ""),
                Reward("3", "Custom Fonts", "Personalize your app fonts", 300, "")
            )

            _uiState.update { it.copy(
                user = mockUser,
                availableRewards = rewards,
                earnedBadges = earned,
                lockedBadges = locked,
                isLoading = false
            )}
        }
    }

    fun redeemReward(reward: Reward) {
        val user = _uiState.value.user ?: return
        if (user.coins >= reward.costInCoins) {
            viewModelScope.launch {
                // Deduct coins in repository logic here
                _uiState.update { it.copy(rewardRedeemed = true) }
            }
        }
    }

    fun dismissRedeemSuccess() {
        _uiState.update { it.copy(rewardRedeemed = false) }
    }
}
