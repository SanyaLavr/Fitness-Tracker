package com.example.mindmuscle.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.usecase.auth.GetMergedProfileDisplayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getMergedProfileDisplay: GetMergedProfileDisplayUseCase
) : ViewModel() {

    fun buildMergedProfile(guestLabel: String): UserProfile = getMergedProfileDisplay(guestLabel)
}
