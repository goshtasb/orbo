package com.orbo.features.handoff.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orbo.features.summary.SessionRecord
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class ParentTab { Kids, Summaries, Settings }

data class KidCardState(val profile: KidProfile, val lastSession: SessionRecord?)

data class ParentHomeUiState(
    val kids: List<KidCardState> = emptyList(),
    val qsOfferVisible: Boolean = true,
    val tab: ParentTab = ParentTab.Kids,
)

/** P8 state: kid cards with their last session (events only) and the Quick Settings offer card. */
@HiltViewModel
class ParentHomeViewModel @Inject constructor(profiles: ProfileRepository, summaries: SummaryApi) : ViewModel() {
    private val qsOfferVisible = MutableStateFlow(true)
    private val tab = MutableStateFlow(ParentTab.Kids)

    val state: StateFlow<ParentHomeUiState> = combine(
        profiles.snapshot, summaries.lastSessionByProfile(), qsOfferVisible, tab,
    ) { settings, last, qs, t ->
        ParentHomeUiState(settings.profiles.map { KidCardState(it, last[it.id]) }, qs, t)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentHomeUiState())

    fun selectTab(t: ParentTab) { tab.value = t }

    /** "Not now" and "Add tile" both dismiss the card. TODO(handoff): call requestAddTileService once the QS tile exists (M2). */
    fun dismissQsOffer() { qsOfferVisible.value = false }
}
