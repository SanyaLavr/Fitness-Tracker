package com.example.mindmuscle.data.repository

import com.example.mindmuscle.data.local.PasswordHasher
import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.HabitDao
import com.example.mindmuscle.data.local.dao.UserDao
import com.example.mindmuscle.data.local.dao.WeightLogDao
import com.example.mindmuscle.data.local.entities.HabitEntity
import com.example.mindmuscle.data.local.entities.UserEntity
import com.example.mindmuscle.data.local.entities.WeightLogEntity
import com.example.mindmuscle.domain.util.NutritionDateUtils
import com.example.mindmuscle.data.local.toUserData
import com.example.mindmuscle.data.local.toUserProfile
import com.example.mindmuscle.domain.model.SignInResult
import com.example.mindmuscle.domain.model.SignUpFieldErrors
import com.example.mindmuscle.domain.model.SignUpResult
import com.example.mindmuscle.domain.model.SignUpValidationStrings
import com.example.mindmuscle.domain.model.UserData
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val habitDao: HabitDao,
    private val weightLogDao: WeightLogDao,
    private val sessionManager: SessionManager
) : AuthRepository {

    @Volatile
    private var cachedUser: UserEntity? = null

    override fun profileFlow(): Flow<UserProfile?> =
        sessionManager.currentUserIdFlow.flatMapLatest { uid ->
            if (uid == null) flowOf(null)
            else userDao.observeUser(uid).map { it?.toUserProfile() }
        }

    override suspend fun refreshCache() {
        val uid = sessionManager.getCurrentUserId()
        cachedUser = if (uid != null) userDao.getUserById(uid) else null
    }

    override suspend fun saveUser(user: UserData) {
        val uid = sessionManager.getCurrentUserId() ?: return
        val cur = userDao.getUserById(uid) ?: return
        userDao.updateUser(
            cur.copy(
                name = user.name.trim(),
                email = user.email.trim().lowercase()
            )
        )
        refreshCache()
    }

    override fun markAsNewUser() = sessionManager.markAsNewUser()

    override fun isNewUser(): Boolean = sessionManager.isNewUser()

    override fun clearNewUserFlag() = sessionManager.clearNewUserFlag()

    override fun getUser(): UserData? {
        val uid = sessionManager.getCurrentUserId() ?: return null
        if (cachedUser?.userId == uid) return cachedUser?.toUserData()
        return runBlocking(Dispatchers.IO) {
            userDao.getUserById(uid)?.toUserData()
        }
    }

    override fun getProfile(): UserProfile? {
        val uid = sessionManager.getCurrentUserId() ?: return null
        if (cachedUser?.userId == uid) return cachedUser?.toUserProfile()
        return runBlocking(Dispatchers.IO) {
            userDao.getUserById(uid)?.toUserProfile()
        }
    }

    override fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    override fun isGuest(): Boolean = sessionManager.isGuest()

    override fun isSurveyCompleted(): Boolean {
        val uid = sessionManager.getCurrentUserId() ?: return false
        if (cachedUser?.userId == uid) return cachedUser?.isSurveyCompleted == true
        return runBlocking(Dispatchers.IO) {
            userDao.getUserById(uid)?.isSurveyCompleted == true
        }
    }

    override suspend fun login(email: String, password: String): SignInResult {
        val e = email.trim().lowercase()
        if (!e.contains("@") || !e.contains(".") || password.isBlank()) {
            return SignInResult.FailureInvalidInput
        }
        val user = userDao.getUserByEmail(e) ?: return SignInResult.FailureWrongCredentials
        if (user.passwordHash.isEmpty() || user.passwordHash != PasswordHasher.hash(password)) {
            return SignInResult.FailureWrongCredentials
        }
        sessionManager.saveSession(user.userId, user.email, isGuest = false)
        refreshCache()
        return SignInResult.Success
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        strings: SignUpValidationStrings
    ): SignUpResult {
        val errors = mutableMapOf<String, String>()
        if (name.isBlank()) errors["name"] = strings.nameRequired
        val em = email.trim().lowercase()
        if (!em.contains("@") || !em.contains(".")) errors["email"] = strings.emailInvalid
        if (password.length < 6) errors["password"] = strings.passwordMin
        if (password != confirmPassword) errors["confirm"] = strings.passwordMismatch

        if (errors.isNotEmpty()) {
            return SignUpResult.Failure(
                SignUpFieldErrors(
                    name = errors["name"],
                    email = errors["email"],
                    password = errors["password"],
                    confirmPassword = errors["confirm"]
                )
            )
        }
        if (userDao.getUserByEmail(em) != null) {
            return SignUpResult.Failure(
                SignUpFieldErrors(email = strings.emailAlreadyRegistered)
            )
        }
        val userId = UUID.randomUUID().toString()
        val user = UserEntity(
            userId = userId,
            name = name.trim(),
            email = em,
            passwordHash = PasswordHasher.hash(password),
            gender = null,
            age = null,
            heightCm = null,
            weightKg = null,
            goal = null,
            isSurveyCompleted = false
        )
        userDao.insertUser(user)
        seedDefaultHabits(userId)
        sessionManager.saveSession(userId, em, isGuest = false)
        sessionManager.markAsNewUser()
        refreshCache()
        return SignUpResult.Success
    }

    override suspend fun continueAsGuest() {
        val userId = UUID.randomUUID().toString()
        val user = UserEntity(
            userId = userId,
            name = "Гость",
            email = "",
            passwordHash = "",
            gender = null,
            age = null,
            heightCm = null,
            weightKg = null,
            goal = null,
            isSurveyCompleted = false
        )
        userDao.insertUser(user)
        seedDefaultHabits(userId)
        sessionManager.saveSession(userId, "", isGuest = true)
        refreshCache()
    }

    override suspend fun saveProfile(profile: UserProfile) {
        val uid = sessionManager.getCurrentUserId() ?: return
        val cur = userDao.getUserById(uid) ?: return
        val newWeight = profile.weightKg
        if (newWeight != null && newWeight != cur.weightKg) {
            val day = NutritionDateUtils.todayStartMillis()
            weightLogDao.deleteForDay(uid, day)
            weightLogDao.insert(
                WeightLogEntity(
                    entryId = UUID.randomUUID().toString(),
                    userId = uid,
                    dayStartMillis = day,
                    weightKg = newWeight
                )
            )
        }
        userDao.updateUser(
            cur.copy(
                name = profile.name.trim(),
                email = profile.email.trim().lowercase().ifBlank { cur.email },
                gender = profile.gender,
                age = profile.age,
                heightCm = profile.heightCm,
                weightKg = profile.weightKg,
                goal = profile.goal
            )
        )
        refreshCache()
    }

    override suspend fun setSurveyCompleted(completed: Boolean) {
        val uid = sessionManager.getCurrentUserId() ?: return
        val cur = userDao.getUserById(uid) ?: return
        userDao.updateUser(cur.copy(isSurveyCompleted = completed))
        refreshCache()
    }

    override fun logout() {
        sessionManager.logout()
        cachedUser = null
    }

    private suspend fun seedDefaultHabits(userId: String) {
        val now = System.currentTimeMillis()
        val defaults = listOf(
            HabitEntity(UUID.randomUUID().toString(), userId, "Тренировка", "🏋️", "#00E5FF", now, 0),
            HabitEntity(UUID.randomUUID().toString(), userId, "Пить воду", "💧", "#00E5FF", now, 1),
            HabitEntity(UUID.randomUUID().toString(), userId, "Медитация", "🧘", "#00E5FF", now, 2)
        )
        defaults.forEach { habitDao.insertHabit(it) }
    }
}
