package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.AiInsightResult
import com.example.data.ai.HealthAiRepository
import com.example.data.ai.PlaceholderHealthAiRepository
import com.example.data.local.BroadcastMessageEntity
import com.example.data.local.DefineHealthDatabase
import com.example.data.local.DispatchLogEntity
import com.example.data.local.HealthCheckInEntity
import com.example.data.local.HealthTipEntity
import com.example.data.local.MpesaTransactionEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserProfileEntity
import com.example.data.local.UserSessionPrefs
import com.example.data.mpesa.MpesaPaymentStatus
import com.example.data.mpesa.MpesaRepository
import com.example.notifications.DailyReminderScheduler
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class DefineHealthUiState(
    val session: UserSessionPrefs = UserSessionPrefs(),
    val activeUser: UserProfileEntity? = null,
    val allMembers: List<UserProfileEntity> = emptyList(),
    val userCheckIns: List<HealthCheckInEntity> = emptyList(),
    val allCheckIns: List<HealthCheckInEntity> = emptyList(),
    val tips: List<HealthTipEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val broadcasts: List<BroadcastMessageEntity> = emptyList(),
    val dispatchLogs: List<DispatchLogEntity> = emptyList(),
    val userTransactions: List<MpesaTransactionEntity> = emptyList(),
    val allTransactions: List<MpesaTransactionEntity> = emptyList(),
    val aiInsight: AiInsightResult? = null,
    val isRefreshingAi: Boolean = false
)

class DefineHealthViewModel(
    private val appContext: Context,
    private val db: DefineHealthDatabase,
    private val prefs: SessionPreferences,
    private val aiRepository: HealthAiRepository,
    private val mpesaRepository: MpesaRepository
) : ViewModel() {

    private val userDao = db.userProfileDao()
    private val checkInDao = db.healthCheckInDao()
    private val tipDao = db.healthTipDao()
    private val productDao = db.productDao()
    private val broadcastDao = db.broadcastDao()
    private val dispatchLogDao = db.dispatchLogDao()
    private val mpesaDao = db.mpesaTransactionDao()

    private val _aiInsight = MutableStateFlow<AiInsightResult?>(null)
    private val _isRefreshingAi = MutableStateFlow(false)

    private val _mpesaStatus = MutableStateFlow<MpesaPaymentStatus>(MpesaPaymentStatus.Idle)
    val mpesaStatus: StateFlow<MpesaPaymentStatus> = _mpesaStatus.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var paymentJob: Job? = null

    val hasLiveDarajaConfig: Boolean
        get() = mpesaRepository.hasLiveDarajaCredentials()

    val uiState: StateFlow<DefineHealthUiState> = combine(
        prefs.sessionFlow,
        userDao.observeAllUsers(),
        checkInDao.observeAllCheckIns(),
        tipDao.observeAllTips(),
        productDao.observeAllProducts(),
        broadcastDao.observeAllBroadcasts(),
        dispatchLogDao.observeDispatchLogs(),
        mpesaDao.observeAllTransactions(),
        _aiInsight,
        _isRefreshingAi
    ) { values ->
        val session = values[0] as UserSessionPrefs
        @Suppress("UNCHECKED_CAST")
        val allUsers = values[1] as List<UserProfileEntity>
        @Suppress("UNCHECKED_CAST")
        val allCheckIns = values[2] as List<HealthCheckInEntity>
        @Suppress("UNCHECKED_CAST")
        val allTips = values[3] as List<HealthTipEntity>
        @Suppress("UNCHECKED_CAST")
        val products = values[4] as List<ProductEntity>
        @Suppress("UNCHECKED_CAST")
        val broadcasts = values[5] as List<BroadcastMessageEntity>
        @Suppress("UNCHECKED_CAST")
        val dispatchLogs = values[6] as List<DispatchLogEntity>
        @Suppress("UNCHECKED_CAST")
        val allTransactions = values[7] as List<MpesaTransactionEntity>
        val aiInsight = values[8] as AiInsightResult?
        val isRefreshingAi = values[9] as Boolean

        val activeUser = allUsers.firstOrNull { it.id == session.activeUserId }
        val members = allUsers.filter { it.role == "USER" }
        val userCheckIns = if (activeUser != null) allCheckIns.filter { it.userId == activeUser.id } else emptyList()
        val visibleTips = if (activeUser != null) {
            allTips.filter { it.targetUserId == null || it.targetUserId == activeUser.id }
        } else allTips
        val userTransactions = if (activeUser != null) {
            allTransactions.filter { it.userId == activeUser.id }
        } else emptyList()

        DefineHealthUiState(
            session = session,
            activeUser = activeUser,
            allMembers = members,
            userCheckIns = userCheckIns,
            allCheckIns = allCheckIns,
            tips = visibleTips,
            products = products,
            broadcasts = broadcasts,
            dispatchLogs = dispatchLogs,
            userTransactions = userTransactions,
            allTransactions = allTransactions,
            aiInsight = aiInsight,
            isRefreshingAi = isRefreshingAi
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DefineHealthUiState()
    )

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun createUserAccount(
        fullName: String,
        email: String,
        phoneNumber: String,
        age: Int,
        gender: String,
        heightCm: Float,
        weightKg: Float,
        occupation: String,
        activityLevel: String,
        wellnessFocus: String,
        sleepGoalHours: Float,
        waterGoalGlasses: Int,
        healthNotes: String
    ) {
        viewModelScope.launch {
            val normalizedPhone = mpesaRepository.normalizeKenyanPhone(phoneNumber) ?: phoneNumber.trim()
            val newUser = UserProfileEntity(
                fullName = fullName.trim(),
                email = email.trim(),
                phoneNumber = normalizedPhone,
                role = "USER",
                age = age,
                gender = gender,
                heightCm = heightCm,
                weightKg = weightKg,
                occupation = occupation.trim(),
                activityLevel = activityLevel,
                wellnessFocus = wellnessFocus,
                sleepGoalHours = sleepGoalHours,
                waterGoalGlasses = waterGoalGlasses,
                healthNotes = healthNotes.trim()
            )
            val newId = userDao.insertUser(newUser)
            prefs.setActiveUser(newId, adminMode = false)
            DailyReminderScheduler.scheduleDailyReminder(appContext, 9, 0)

            val savedUser = newUser.copy(id = newId)
            refreshAiInsightsForUser(savedUser, emptyList())
            _snackbarMessage.value = "Welcome to Define Health, ${savedUser.fullName}!"
        }
    }

    fun signInWithUser(user: UserProfileEntity, asAdmin: Boolean = false) {
        viewModelScope.launch {
            prefs.setActiveUser(user.id, adminMode = asAdmin)
            val checkIns = checkInDao.observeCheckInsForUser(user.id).first()
            if (!asAdmin) {
                refreshAiInsightsForUser(user, checkIns)
            }
        }
    }

    fun enterAdminMode() {
        viewModelScope.launch {
            val existingAdmin = userDao.getUserByEmail("admin@definehealth.app")
                ?: userDao.observeAllUsers().first().firstOrNull { it.role == "ADMIN" }
            if (existingAdmin != null) {
                prefs.setActiveUser(existingAdmin.id, adminMode = true)
            } else {
                prefs.setAdminMode(true)
            }
        }
    }

    fun switchToMemberOrSignOut() {
        viewModelScope.launch {
            prefs.setActiveUser(null, adminMode = false)
            _aiInsight.value = null
        }
    }

    fun updateUserProfile(updated: UserProfileEntity) {
        viewModelScope.launch {
            userDao.updateUser(updated)
            val checkIns = checkInDao.observeCheckInsForUser(updated.id).first()
            refreshAiInsightsForUser(updated, checkIns)
            _snackbarMessage.value = "Health profile updated"
        }
    }

    fun submitDailyCheckIn(
        energyLevel: Int,
        mood: String,
        stressLevel: Int,
        sleepHours: Float,
        waterGlasses: Int,
        physicalSymptoms: String,
        mentalNote: String
    ) {
        val user = uiState.value.activeUser ?: return
        viewModelScope.launch {
            val sleepScore = ((sleepHours / user.sleepGoalHours.coerceAtLeast(6f)) * 35f).coerceIn(0f, 35f)
            val hydrationScore = ((waterGlasses.toFloat() / user.waterGoalGlasses.coerceAtLeast(4)) * 25f).coerceIn(0f, 25f)
            val energyScore = (energyLevel / 5f) * 40f
            val physicalScore = (sleepScore + hydrationScore + energyScore).roundToInt().coerceIn(20, 100)

            val moodBonus = when (mood) {
                "Happy", "Calm", "Focused" -> 45
                "Tired" -> 30
                else -> 20
            }
            val stressInverse = ((6 - stressLevel) / 5f) * 55f
            val mentalScore = (moodBonus + stressInverse).roundToInt().coerceIn(20, 100)

            val entity = HealthCheckInEntity(
                userId = user.id,
                energyLevel = energyLevel,
                mood = mood,
                stressLevel = stressLevel,
                sleepHours = sleepHours,
                waterGlasses = waterGlasses,
                physicalSymptoms = physicalSymptoms.trim(),
                mentalNote = mentalNote.trim(),
                physicalScore = physicalScore,
                mentalScore = mentalScore
            )
            checkInDao.insertCheckIn(entity)

            val updatedCheckIns = checkInDao.observeCheckInsForUser(user.id).first()
            refreshAiInsightsForUser(user, updatedCheckIns)
            _snackbarMessage.value = "Daily check-in logged! Physical $physicalScore% • Mental $mentalScore%"
        }
    }

    fun refreshAiInsights() {
        val user = uiState.value.activeUser ?: return
        viewModelScope.launch {
            refreshAiInsightsForUser(user, uiState.value.userCheckIns)
        }
    }

    private suspend fun refreshAiInsightsForUser(
        user: UserProfileEntity,
        checkIns: List<HealthCheckInEntity>
    ) {
        _isRefreshingAi.value = true
        try {
            val catalog = productDao.getAllProductsOnce()
            val result = aiRepository.generatePersonalizedInsights(user, checkIns, catalog)
            _aiInsight.value = result

            tipDao.clearSampleTipsForUser(user.id)
            result.generatedTips.forEach { tip ->
                tipDao.insertTip(tip)
            }
        } finally {
            _isRefreshingAi.value = false
        }
    }

    fun sendTestCheckInNotification() {
        NotificationHelper.showDailyCheckInNotification(appContext)
        _snackbarMessage.value = "Daily check-in notification sent"
    }

    fun toggleDailyReminder(enabled: Boolean) {
        viewModelScope.launch {
            val current = uiState.value.session
            prefs.setReminderSettings(enabled, current.reminderHour, current.reminderMinute)
            if (enabled) {
                DailyReminderScheduler.scheduleDailyReminder(
                    appContext,
                    current.reminderHour,
                    current.reminderMinute
                )
                _snackbarMessage.value = "Daily check-in notifications enabled"
            } else {
                DailyReminderScheduler.cancelDailyReminder(appContext)
                _snackbarMessage.value = "Daily check-in notifications paused"
            }
        }
    }

    // --- M-Pesa STK Push Flow ---

    fun resetMpesaState() {
        paymentJob?.cancel()
        _mpesaStatus.value = MpesaPaymentStatus.Idle
    }

    fun startMpesaPayment(
        product: ProductEntity,
        quantity: Int,
        phoneNumber: String,
        simulateOutcome: String = "SUCCESS"
    ) {
        val userId = uiState.value.activeUser?.id ?: 0L
        paymentJob?.cancel()
        paymentJob = viewModelScope.launch {
            try {
                mpesaRepository.executeStkPush(
                    userId = userId,
                    product = product,
                    quantity = quantity,
                    rawPhoneNumber = phoneNumber,
                    simulateOutcome = simulateOutcome
                ).collect { status ->
                    _mpesaStatus.value = status
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mpesaStatus.value = MpesaPaymentStatus.Failed(e.localizedMessage ?: "M-Pesa request failed")
            }
        }
    }

    // --- Admin Dashboard Actions ---

    fun sendAdminBroadcast(
        title: String,
        message: String,
        category: String,
        targetFocus: String,
        sendPush: Boolean,
        sendEmail: Boolean
    ) {
        viewModelScope.launch {
            val members = userDao.getAllMembersOnce()
            val recipients = if (targetFocus == "All Users") members else members.filter { it.wellnessFocus == targetFocus }
            val count = recipients.size.coerceAtLeast(members.size)

            broadcastDao.insertBroadcast(
                BroadcastMessageEntity(
                    title = title.trim(),
                    message = message.trim(),
                    category = category,
                    targetFocus = targetFocus,
                    sentViaPush = sendPush,
                    sentViaEmail = sendEmail,
                    recipientCount = count
                )
            )

            if (sendPush) {
                NotificationHelper.showAdminBroadcastNotification(appContext, title.trim(), message.trim())
                dispatchLogDao.insertLog(
                    DispatchLogEntity(
                        channel = "PUSH",
                        recipientEmail = "$targetFocus ($count users)",
                        subject = title.trim(),
                        body = message.trim(),
                        status = "DELIVERED"
                    )
                )
            }
            if (sendEmail) {
                val targetEmails = recipients.takeIf { it.isNotEmpty() }?.joinToString(", ") { it.email } ?: "All Members"
                dispatchLogDao.insertLog(
                    DispatchLogEntity(
                        channel = "EMAIL",
                        recipientEmail = targetEmails,
                        subject = "[Define Health] ${title.trim()}",
                        body = message.trim(),
                        status = "DELIVERED"
                    )
                )
            }
            _snackbarMessage.value = "Broadcast sent to $count member(s)"
        }
    }

    fun addAdminHealthTip(
        title: String,
        body: String,
        category: String,
        targetUserId: Long?,
        sendPush: Boolean,
        sendEmail: Boolean
    ) {
        viewModelScope.launch {
            tipDao.insertTip(
                HealthTipEntity(
                    targetUserId = targetUserId,
                    title = title.trim(),
                    body = body.trim(),
                    category = category,
                    source = "ADMIN",
                    sentViaPush = sendPush,
                    sentViaEmail = sendEmail
                )
            )

            val recipientLabel = if (targetUserId != null) {
                userDao.getUserById(targetUserId)?.email ?: "Member #$targetUserId"
            } else {
                "All Members"
            }

            if (sendPush) {
                NotificationHelper.showHealthTipNotification(appContext, title.trim(), body.trim(), openStore = false)
                dispatchLogDao.insertLog(
                    DispatchLogEntity(
                        channel = "PUSH",
                        recipientEmail = recipientLabel,
                        subject = "Health Tip: ${title.trim()}",
                        body = body.trim(),
                        status = "DELIVERED"
                    )
                )
            }
            if (sendEmail) {
                dispatchLogDao.insertLog(
                    DispatchLogEntity(
                        channel = "EMAIL",
                        recipientEmail = recipientLabel,
                        subject = "[Define Health Tip] ${title.trim()}",
                        body = body.trim(),
                        status = "DELIVERED"
                    )
                )
            }
            _snackbarMessage.value = "Health tip published & dispatched!"
        }
    }

    fun addAdminProductRecommendation(
        name: String,
        description: String,
        category: String,
        priceKes: Int,
        recommendedFor: String,
        sendPush: Boolean,
        sendEmail: Boolean
    ) {
        viewModelScope.launch {
            productDao.insertProduct(
                ProductEntity(
                    name = name.trim(),
                    description = description.trim(),
                    category = category,
                    priceKes = priceKes,
                    recommendedFor = recommendedFor.trim(),
                    isRecommended = true,
                    sentViaPush = sendPush,
                    sentViaEmail = sendEmail
                )
            )

            val summary = "${name.trim()} (KES $priceKes) — Recommended for: ${recommendedFor.trim()}"
            if (sendPush) {
                NotificationHelper.showHealthTipNotification(
                    appContext,
                    "New Wellness Pick: ${name.trim()}",
                    summary,
                    openStore = true
                )
                dispatchLogDao.insertLog(
                    DispatchLogEntity(
                        channel = "PUSH",
                        recipientEmail = "All Members",
                        subject = "Recommended Product: ${name.trim()}",
                        body = summary,
                        status = "DELIVERED"
                    )
                )
            }
            if (sendEmail) {
                dispatchLogDao.insertLog(
                    DispatchLogEntity(
                        channel = "EMAIL",
                        recipientEmail = "All Members",
                        subject = "[Define Health Store] ${name.trim()}",
                        body = "${description.trim()}\nPrice: KES $priceKes\nIdeal for: ${recommendedFor.trim()}",
                        status = "DELIVERED"
                    )
                )
            }
            _snackbarMessage.value = "Product recommendation added & dispatched!"
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = DefineHealthDatabase.getInstance(app)
                val prefs = SessionPreferences(app)
                val aiRepo = PlaceholderHealthAiRepository()
                val mpesaRepo = MpesaRepository(db.mpesaTransactionDao())
                DefineHealthViewModel(
                    appContext = app,
                    db = db,
                    prefs = prefs,
                    aiRepository = aiRepo,
                    mpesaRepository = mpesaRepo
                )
            }
        }
    }
}
