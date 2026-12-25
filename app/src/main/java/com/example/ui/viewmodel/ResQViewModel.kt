package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.ResQContent
import com.example.data.content.SimScenario
import com.example.data.local.AppDatabase
import com.example.data.local.ContactRequestEntity
import com.example.data.local.CritiqueNoteEntity
import com.example.data.local.PreferencesRepository
import com.example.data.repository.ResQRepository
import com.example.util.AlertTonePlayer
import com.example.util.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class AppTab(val route: String, val label: String, val shortLabel: String) {
    OVERVIEW("overview", "Overview", "Home"),
    PAPER("paper", "Paper", "Paper"),
    SIMULATOR("simulator", "Simulator", "Sim"),
    DIAGRAMS("diagrams", "Diagrams", "Diagrams"),
    CRITIQUE("critique", "Critique", "Critique"),
    COLLABORATE("collaborate", "Collaborate", "Collab")
}

enum class PipelineStage(val stepIndex: Int, val code: String, val subtitle: String) {
    WATCH(0, "WATCH", "Continuous Monitoring"),
    THINK(1, "THINK", "Edge Classification"),
    WARN(2, "WARN", "Conscious Override"),
    ACT(3, "ACT", "Discharge Ready & EMS")
}

data class SimEventEntry(
    val id: Long,
    val timestamp: String,
    val stage: String,
    val message: String,
    val scenarioId: String
)

data class SensorStreamSample(
    val index: Long,
    val timeLabel: String,
    val heartRateBpm: Int,
    val hrvRmssdMs: Float,
    val spo2Percent: Float,
    val motionIndex: Float,
    val signalQuality: Float,
    val scenario: SimScenario
)

data class SimulatorUiState(
    val scenario: SimScenario = SimScenario.NORMAL_SINUS,
    val stage: PipelineStage = PipelineStage.WATCH,
    val isStreamRunning: Boolean = true,
    val heartRateBpm: Int = 72,
    val spo2Percent: Float = 98.2f,
    val hrvMs: Float = 54.0f,
    val motionIndex: Float = 0.08f,
    val signalQuality: Float = 96.0f,
    val ecgSamples: List<Float> = List(96) { 0f },
    val streamHistory: List<SensorStreamSample> = emptyList(),
    val warnSecondsLeft: Int = 15,
    val beepEnabled: Boolean = true,
    val overrideCancelled: Boolean = false,
    val actAlertTimestamp: String? = null,
    val eventLog: List<SimEventEntry> = emptyList(),
    val activeSubTab: Int = 0 // 0 = Pipeline Sandbox, 1 = Advanced Analytics
)

data class SearchHit(
    val id: String,
    val tab: AppTab,
    val badge: String,
    val title: String,
    val snippet: String,
    val targetSectionId: String? = null
)

class ResQViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = ResQRepository(
        bookmarkDao = database.paperBookmarkDao(),
        critiqueNoteDao = database.critiqueNoteDao(),
        contactRequestDao = database.contactRequestDao()
    )
    private val prefsRepo = PreferencesRepository(application)
    private val networkMonitor = NetworkMonitor(application)
    private val tonePlayer = AlertTonePlayer()

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    val darkModeOverride: StateFlow<Boolean?> = prefsRepo.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val paperFontScale: StateFlow<Float> = prefsRepo.paperFontScaleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)
    val bookmarkedSectionIds: StateFlow<List<String>> = repository.bookmarkedSectionIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val critiqueNotes: StateFlow<List<CritiqueNoteEntity>> = repository.critiqueNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val contactRequests: StateFlow<List<ContactRequestEntity>> = repository.contactRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeTab = MutableStateFlow(AppTab.OVERVIEW)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _pendingPaperSectionId = MutableStateFlow<String?>(null)
    val pendingPaperSectionId: StateFlow<String?> = _pendingPaperSectionId.asStateFlow()

    private val _simState = MutableStateFlow(SimulatorUiState())
    val simState: StateFlow<SimulatorUiState> = _simState.asStateFlow()

    private val _searchVisible = MutableStateFlow(false)
    val searchVisible: StateFlow<Boolean> = _searchVisible.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var eventSeq = 1L
    private var sampleSeq = 1L
    private var ecgPhase = 0.0
    private var warnTickAccumMs = 0L
    private var analyticsTickAccumMs = 0L
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    init {
        networkMonitor.start()
        seedInitialStreamHistory()
        appendLog("WATCH", "Simulation engine initialized (Normal Sinus baseline).")
        startSimulationLoop()
    }

    private fun seedInitialStreamHistory() {
        val now = System.currentTimeMillis()
        val seeded = (0 until 32).map { i ->
            val t = Date(now - (32 - i) * 500L)
            val wave = sin(i * 0.45).toFloat()
            SensorStreamSample(
                index = sampleSeq++,
                timeLabel = timeFormatter.format(t),
                heartRateBpm = (72 + (wave * 3)).toInt(),
                hrvRmssdMs = (54f + wave * 6.5f).coerceIn(38f, 70f),
                spo2Percent = (98.2f + sin(i * 0.25).toFloat() * 0.4f).coerceIn(96.5f, 99.6f),
                motionIndex = (0.08f + kotlin.math.abs(sin(i * 0.7).toFloat()) * 0.06f).coerceIn(0.02f, 0.2f),
                signalQuality = 96.5f - kotlin.math.abs(wave) * 1.8f,
                scenario = SimScenario.NORMAL_SINUS
            )
        }
        _simState.update { it.copy(streamHistory = seeded) }
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            while (true) {
                delay(55L)
                val current = _simState.value
                if (!current.isStreamRunning) continue

                ecgPhase += 0.055
                val nextEcg = computeEcgSample(current.scenario, ecgPhase)
                val updatedEcg = (current.ecgSamples.drop(1) + nextEcg)

                analyticsTickAccumMs += 55L
                var newHistory = current.streamHistory
                var hr = current.heartRateBpm
                var hrv = current.hrvMs
                var spo2 = current.spo2Percent
                var motion = current.motionIndex
                var sqi = current.signalQuality

                if (analyticsTickAccumMs >= 495L) {
                    analyticsTickAccumMs = 0L
                    val jitter = Random.nextFloat() * 2f - 1f
                    when (current.scenario) {
                        SimScenario.NORMAL_SINUS -> {
                            hr = (72 + jitter * 4f).toInt().coerceIn(64, 84)
                            hrv = (54f + sin(ecgPhase * 0.8).toFloat() * 7f + jitter * 3f).coerceIn(36f, 74f)
                            spo2 = (98.2f + sin(ecgPhase * 0.3).toFloat() * 0.5f + jitter * 0.2f).coerceIn(96.5f, 99.6f)
                            motion = (0.09f + kotlin.math.abs(jitter) * 0.08f).coerceIn(0.02f, 0.22f)
                            sqi = (96f - motion * 30f + jitter * 1.5f).coerceIn(88f, 99f)
                        }
                        SimScenario.ARTIFACT -> {
                            val burst = if (Random.nextFloat() > 0.35f) 1f else 0.35f
                            hr = (88 + jitter * 18f * burst).toInt().coerceIn(68, 128)
                            hrv = (39f + jitter * 14f * burst).coerceIn(18f, 68f)
                            spo2 = (95.4f + jitter * 1.9f * burst).coerceIn(91.0f, 98.4f)
                            motion = (0.58f + Random.nextFloat() * 0.38f * burst).coerceIn(0.28f, 0.98f)
                            sqi = (58f - motion * 32f + jitter * 4f).coerceIn(18f, 72f)
                        }
                        SimScenario.SHOCKABLE_VF -> {
                            hr = (188 + jitter * 24f).toInt().coerceIn(155, 232)
                            hrv = (10f + jitter * 4f).coerceIn(4f, 18f)
                            val drift = (sin(ecgPhase * 0.25).toFloat() * 1.4f)
                            spo2 = (86.8f - kotlin.math.abs(drift) + jitter * 1.2f).coerceIn(79.0f, 92.5f)
                            motion = (0.14f + kotlin.math.abs(jitter) * 0.14f).coerceIn(0.04f, 0.35f)
                            sqi = (84f + jitter * 4f).coerceIn(74f, 93f)
                        }
                    }

                    val newSample = SensorStreamSample(
                        index = sampleSeq++,
                        timeLabel = timeFormatter.format(Date()),
                        heartRateBpm = hr,
                        hrvRmssdMs = hrv,
                        spo2Percent = spo2,
                        motionIndex = motion,
                        signalQuality = sqi,
                        scenario = current.scenario
                    )
                    newHistory = (current.streamHistory + newSample).takeLast(72)
                }

                // Handle WARN countdown when in VF scenario and not cancelled
                var nextStage = current.stage
                var nextSeconds = current.warnSecondsLeft
                var actTimestamp = current.actAlertTimestamp

                if (current.stage == PipelineStage.WARN && !current.overrideCancelled) {
                    warnTickAccumMs += 55L
                    if (warnTickAccumMs >= 1000L) {
                        warnTickAccumMs = 0L
                        nextSeconds = (current.warnSecondsLeft - 1).coerceAtLeast(0)
                        if (current.beepEnabled) {
                            tonePlayer.beep(urgent = nextSeconds <= 5)
                        }
                        if (nextSeconds == 0) {
                            nextStage = PipelineStage.ACT
                            actTimestamp = timeFormatter.format(Date())
                            appendLog("ACT", "Override expired — simulated shock-ready state & parallel EMS alert packet prepared.")
                        }
                    }
                } else {
                    warnTickAccumMs = 0L
                }

                _simState.update { state ->
                    state.copy(
                        ecgSamples = updatedEcg,
                        streamHistory = newHistory,
                        heartRateBpm = hr,
                        hrvMs = hrv,
                        spo2Percent = spo2,
                        motionIndex = motion,
                        signalQuality = sqi,
                        stage = nextStage,
                        warnSecondsLeft = nextSeconds,
                        actAlertTimestamp = actTimestamp
                    )
                }
            }
        }
    }

    private fun computeEcgSample(scenario: SimScenario, t: Double): Float {
        return when (scenario) {
            SimScenario.NORMAL_SINUS -> {
                val p = t % 0.85
                val pWave = 0.14 * exp(-((p - 0.16).pow(2.0)) / 0.0014)
                val qWave = -0.18 * exp(-((p - 0.29).pow(2.0)) / 0.0003)
                val rWave = 0.96 * exp(-((p - 0.32).pow(2.0)) / 0.00032)
                val sWave = -0.28 * exp(-((p - 0.355).pow(2.0)) / 0.00038)
                val tWave = 0.27 * exp(-((p - 0.56).pow(2.0)) / 0.0038)
                (pWave + qWave + rWave + sWave + tWave + sin(t * 2.0) * 0.02).toFloat()
            }
            SimScenario.ARTIFACT -> {
                val p = t % 0.72
                val qrs = 0.72 * exp(-((p - 0.30).pow(2.0)) / 0.00055)
                val wander = sin(t * 3.1) * 0.38 + sin(t * 7.8) * 0.19
                val jitter = sin(t * 29.0) * 0.22 + (Random.nextDouble() - 0.5) * 0.28
                (qrs + wander + jitter).toFloat().coerceIn(-1.05f, 1.05f)
            }
            SimScenario.SHOCKABLE_VF -> {
                val f1 = sin(t * 21.0) * 0.42
                val f2 = sin(t * 33.7 + 1.1) * 0.30
                val f3 = sin(t * 14.3 + 2.4) * 0.22
                val chaos = (Random.nextDouble() - 0.5) * 0.16
                (f1 + f2 + f3 + chaos).toFloat().coerceIn(-1.0f, 1.0f)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun navigateToPaperSection(sectionId: String) {
        _pendingPaperSectionId.value = sectionId
        _activeTab.value = AppTab.PAPER
    }

    fun consumePendingPaperSection() {
        _pendingPaperSectionId.value = null
    }

    fun setSimSubTab(index: Int) {
        _simState.update { it.copy(activeSubTab = index) }
    }

    fun setSimScenario(scenario: SimScenario) {
        warnTickAccumMs = 0L
        val nextStage = when (scenario) {
            SimScenario.NORMAL_SINUS -> PipelineStage.WATCH
            SimScenario.ARTIFACT -> PipelineStage.THINK
            SimScenario.SHOCKABLE_VF -> PipelineStage.WARN
        }
        _simState.update {
            it.copy(
                scenario = scenario,
                stage = nextStage,
                warnSecondsLeft = 15,
                overrideCancelled = false,
                actAlertTimestamp = null,
                isStreamRunning = true
            )
        }
        appendLog(
            stage = nextStage.code,
            message = when (scenario) {
                SimScenario.NORMAL_SINUS -> "Switched to Normal Sinus scenario — baseline WATCH monitoring."
                SimScenario.ARTIFACT -> "Motion Artifact injected — THINK gating suppresses false shock trigger."
                SimScenario.SHOCKABLE_VF -> "Simulated VF detected — WARN 15s conscious-override countdown started."
            }
        )
        if (scenario == SimScenario.SHOCKABLE_VF && _simState.value.beepEnabled) {
            tonePlayer.beep(urgent = false)
        }
    }

    fun cancelOverride() {
        warnTickAccumMs = 0L
        _simState.update {
            it.copy(
                overrideCancelled = true,
                stage = PipelineStage.WATCH,
                scenario = SimScenario.NORMAL_SINUS,
                warnSecondsLeft = 15,
                actAlertTimestamp = null
            )
        }
        appendLog("WARN", "Conscious-wearer override activated ('Cancel / I'm Conscious'). Discharge sequence halted.")
    }

    fun resetSimulator() {
        warnTickAccumMs = 0L
        _simState.update {
            it.copy(
                scenario = SimScenario.NORMAL_SINUS,
                stage = PipelineStage.WATCH,
                warnSecondsLeft = 15,
                overrideCancelled = false,
                actAlertTimestamp = null,
                isStreamRunning = true
            )
        }
        appendLog("WATCH", "Simulation pipeline reset to Normal Sinus baseline.")
    }

    fun toggleBeep() {
        _simState.update { it.copy(beepEnabled = !it.beepEnabled) }
    }

    fun toggleStreamRunning() {
        _simState.update { it.copy(isStreamRunning = !it.isStreamRunning) }
    }

    fun selectPipelineStageManual(stage: PipelineStage) {
        if (stage == PipelineStage.ACT && _simState.value.scenario != SimScenario.SHOCKABLE_VF) {
            appendLog("THINK", "ACT stage locked outside simulated shockable VF condition.")
            return
        }
        _simState.update {
            it.copy(
                stage = stage,
                actAlertTimestamp = if (stage == PipelineStage.ACT) timeFormatter.format(Date()) else it.actAlertTimestamp
            )
        }
    }

    fun clearEventLog() {
        _simState.update { it.copy(eventLog = emptyList()) }
    }

    private fun appendLog(stage: String, message: String) {
        val entry = SimEventEntry(
            id = eventSeq++,
            timestamp = timeFormatter.format(Date()),
            stage = stage,
            message = message,
            scenarioId = _simState.value.scenario.id
        )
        _simState.update { it.copy(eventLog = (listOf(entry) + it.eventLog).take(60)) }
    }

    fun buildEventLogJson(): String {
        val rows = _simState.value.eventLog.joinToString(",\n") { e ->
            val safeMsg = e.message.replace("\\", "\\\\").replace("\"", "\\\"")
            """  {"id": ${e.id}, "timestamp": "${e.timestamp}", "stage": "${e.stage}", "scenario": "${e.scenarioId}", "message": "$safeMsg"}"""
        }
        return "[\n$rows\n]"
    }

    fun buildAnalyticsStreamCsv(): String {
        val header = "index,time,scenario,hr_bpm,hrv_rmssd_ms,spo2_percent,motion_index,sqi_percent"
        val body = _simState.value.streamHistory.joinToString("\n") { s ->
            "${s.index},${s.timeLabel},${s.scenario.id},${s.heartRateBpm},${"%.1f".format(Locale.US, s.hrvRmssdMs)},${"%.1f".format(Locale.US, s.spo2Percent)},${"%.2f".format(Locale.US, s.motionIndex)},${"%.1f".format(Locale.US, s.signalQuality)}"
        }
        return "$header\n$body"
    }

    fun buildAnalyticsStreamJson(): String {
        val rows = _simState.value.streamHistory.joinToString(",\n") { s ->
            """  {"index": ${s.index}, "time": "${s.timeLabel}", "scenario": "${s.scenario.id}", "hrBpm": ${s.heartRateBpm}, "hrvMs": ${"%.1f".format(Locale.US, s.hrvRmssdMs)}, "spo2": ${"%.1f".format(Locale.US, s.spo2Percent)}, "motion": ${"%.2f".format(Locale.US, s.motionIndex)}, "sqi": ${"%.1f".format(Locale.US, s.signalQuality)}}"""
        }
        return "[\n$rows\n]"
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkMode(!currentlyDark)
        }
    }

    fun adjustPaperFontScale(delta: Float) {
        viewModelScope.launch {
            prefsRepo.setPaperFontScale(paperFontScale.value + delta)
        }
    }

    fun toggleBookmark(sectionId: String) {
        viewModelScope.launch {
            val isBookmarked = bookmarkedSectionIds.value.contains(sectionId)
            repository.toggleBookmark(sectionId, isBookmarked)
        }
    }

    fun addCritiqueNote(questionId: String, tag: String, text: String, authorLabel: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addCritiqueNote(questionId, tag, text, authorLabel)
        }
    }

    fun setCritiqueNoteReviewed(id: Long, reviewed: Boolean) {
        viewModelScope.launch {
            repository.setCritiqueNoteReviewed(id, reviewed)
        }
    }

    fun deleteCritiqueNote(id: Long) {
        viewModelScope.launch {
            repository.deleteCritiqueNote(id)
        }
    }

    fun addContactRequest(
        name: String,
        email: String,
        affiliation: String,
        interest: String,
        message: String
    ) {
        viewModelScope.launch {
            repository.addContactRequest(name, email, affiliation, interest, message)
        }
    }

    fun deleteContactRequest(id: Long) {
        viewModelScope.launch {
            repository.deleteContactRequest(id)
        }
    }

    fun openSearch() {
        _searchVisible.value = true
    }

    fun closeSearch() {
        _searchVisible.value = false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun computeSearchHits(query: String): List<SearchHit> {
        val q = query.trim().lowercase(Locale.US)
        val allHits = buildList {
            ResQContent.overviewStats.forEach {
                add(SearchHit("stat_${it.label}", AppTab.OVERVIEW, "Stat", "${it.value} — ${it.label}", it.detail))
            }
            ResQContent.comparisonRows.forEach {
                add(SearchHit("cmp_${it.dimension}", AppTab.OVERVIEW, "Compare", it.dimension, it.zeroSeconds))
            }
            ResQContent.paperSections.forEach {
                add(SearchHit("sec_${it.id}", AppTab.PAPER, "Paper §${it.number}", it.title, it.paragraphs.firstOrNull().orEmpty(), targetSectionId = it.id))
            }
            SimScenario.entries.forEach {
                add(SearchHit("sim_${it.id}", AppTab.SIMULATOR, "Simulator", it.label, it.summary))
            }
            add(
                SearchHit(
                    "sim_analytics",
                    AppTab.SIMULATOR,
                    "Analytics",
                    "Advanced Analytics Chart (HRV, SpO2, Motion)",
                    "Real-time multi-stream interactive chart with touch-to-scrub inspection."
                )
            )
            ResQContent.diagramBlocks.forEach {
                add(SearchHit("blk_${it.id}", AppTab.DIAGRAMS, "Diagram", it.title, it.roleSummary))
            }
            ResQContent.openQuestions.forEach {
                add(SearchHit("oq_${it.id}", AppTab.CRITIQUE, it.tag, "${it.code}: ${it.title}", it.summary))
            }
            critiqueNotes.value.forEach { n ->
                add(SearchHit("note_${n.id}", AppTab.CRITIQUE, "Note · ${n.tag}", n.authorLabel, n.text))
            }
            ResQContent.teamMembers.forEach {
                add(SearchHit("team_${it.name}", AppTab.COLLABORATE, "Team", it.name, "${it.credential} — ${it.focus}"))
            }
        }
        if (q.isBlank()) return allHits.take(10)
        return allHits.filter {
            it.title.lowercase(Locale.US).contains(q) ||
                it.snippet.lowercase(Locale.US).contains(q) ||
                it.badge.lowercase(Locale.US).contains(q)
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.stop()
        tonePlayer.release()
    }
}
