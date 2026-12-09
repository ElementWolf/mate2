package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundSynthesizer
import com.example.data.MasteryRepository
import com.example.data.UserTelemetry
import com.example.math.BootcampRoute
import com.example.math.ClassicExercises
import com.example.math.MathExercise
import com.example.math.MathProblemGenerator
import com.example.math.SubSkill
import com.example.math.TopicModule
import com.example.math.TrainingMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    DASHBOARD,
    BOOTCAMP,
    TRAINER,
    CLASSIC_BANK,
    EXAM_SUMMARY
}

data class ExamResultSummary(
    val totalQuestions: Int,
    val cleanFirstTryCount: Int,
    val totalMistakes: Int,
    val elapsedSeconds: Int,
    val weakSkills: List<SubSkill>
)

data class TrainerUiState(
    val screen: AppScreen = AppScreen.DASHBOARD,
    val mode: TrainingMode = TrainingMode.ADAPTIVE_INFINITE,
    val focusModule: TopicModule? = null,
    val telemetry: UserTelemetry = UserTelemetry(),
    val currentExercise: MathExercise? = null,
    val currentStepIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val stepSolved: Boolean = false,
    val bugAlertText: String? = null,
    val showHint: Boolean = false,
    val hadErrorInCurrentExercise: Boolean = false,
    val exerciseCompleted: Boolean = false,
    val adaptiveTargetSkill: SubSkill? = null,
    val adaptiveCleanCount: Int = 0,
    val reinforcementQueue: List<SubSkill> = emptyList(),
    // Exam simulator fields
    val examQueue: List<MathExercise> = emptyList(),
    val examIndex: Int = 0,
    val examMistakes: Int = 0,
    val examCleanQuestions: Int = 0,
    val examSecondsRemaining: Int = 300,
    val examTotalSeconds: Int = 300,
    val examWeakSkills: List<SubSkill> = emptyList(),
    val examSummary: ExamResultSummary? = null,
    // Visual feedback triggers
    val shakeTrigger: Int = 0,
    val burstTrigger: Int = 0,
    val showCheatSheet: Boolean = false,
    // Bootcamp desde Cero fields
    val activeBootcampRoute: BootcampRoute? = null,
    val bootcampCardIndex: Int = 0,
    val bootcampSelectedOption: Int? = null,
    val bootcampCardSolved: Boolean = false,
    val bootcampFeedback: String? = null,
    val bootcampIsError: Boolean = false,
    val bootcampRouteFinished: Boolean = false
)

class CalculoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MasteryRepository(application.applicationContext)
    private val sound = SoundSynthesizer()

    private val _uiState = MutableStateFlow(TrainerUiState())
    val uiState: StateFlow<TrainerUiState> = _uiState.asStateFlow()

    private var stepStartTimeMs: Long = System.currentTimeMillis()
    private var examTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.telemetryFlow.collect { telemetry ->
                sound.isMuted = telemetry.isMuted
                _uiState.update { it.copy(telemetry = telemetry) }
            }
        }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.telemetry.isMuted
        sound.isMuted = nextMuted
        if (!nextMuted) sound.playClick()
        viewModelScope.launch {
            repository.setMuted(nextMuted)
        }
    }

    fun openCheatSheet() {
        sound.playClick()
        _uiState.update { it.copy(showCheatSheet = true) }
    }

    fun closeCheatSheet() {
        sound.playClick()
        _uiState.update { it.copy(showCheatSheet = false) }
    }

    fun navigateHome() {
        examTimerJob?.cancel()
        sound.playClick()
        _uiState.update {
            it.copy(
                screen = AppScreen.DASHBOARD,
                currentExercise = null,
                bugAlertText = null,
                showHint = false
            )
        }
    }

    fun openClassicBank() {
        sound.playClick()
        _uiState.update { it.copy(screen = AppScreen.CLASSIC_BANK) }
    }

    fun startBootcamp(route: BootcampRoute) {
        sound.playClick()
        _uiState.update {
            it.copy(
                screen = AppScreen.BOOTCAMP,
                activeBootcampRoute = route,
                bootcampCardIndex = 0,
                bootcampSelectedOption = null,
                bootcampCardSolved = false,
                bootcampFeedback = null,
                bootcampIsError = false,
                bootcampRouteFinished = false
            )
        }
    }

    fun selectBootcampOption(optionIdx: Int) {
        val state = _uiState.value
        val route = state.activeBootcampRoute ?: return
        val card = route.cards.getOrNull(state.bootcampCardIndex) ?: return
        if (state.bootcampCardSolved) return

        val option = card.options.getOrNull(optionIdx) ?: return
        val isCorrect = optionIdx == card.correctIndex

        if (isCorrect) {
            val isLastCard = state.bootcampCardIndex >= route.cards.lastIndex
            if (isLastCard) {
                sound.playComboFanfare()
                viewModelScope.launch {
                    repository.recordBootcampCompleted(route.id)
                }
            } else {
                sound.playStepSuccess(state.bootcampCardIndex + 1)
            }
            _uiState.update {
                it.copy(
                    bootcampSelectedOption = optionIdx,
                    bootcampCardSolved = true,
                    bootcampFeedback = option.feedback,
                    bootcampIsError = false,
                    bootcampRouteFinished = isLastCard,
                    burstTrigger = if (isLastCard) it.burstTrigger + 1 else it.burstTrigger
                )
            }
        } else {
            sound.playError()
            _uiState.update {
                it.copy(
                    bootcampSelectedOption = optionIdx,
                    bootcampFeedback = option.feedback,
                    bootcampIsError = true,
                    shakeTrigger = it.shakeTrigger + 1
                )
            }
        }
    }

    fun nextBootcampCard() {
        sound.playClick()
        val state = _uiState.value
        val route = state.activeBootcampRoute ?: return
        if (state.bootcampCardIndex < route.cards.lastIndex) {
            _uiState.update {
                it.copy(
                    bootcampCardIndex = it.bootcampCardIndex + 1,
                    bootcampSelectedOption = null,
                    bootcampCardSolved = false,
                    bootcampFeedback = null,
                    bootcampIsError = false
                )
            }
        }
    }

    fun previousBootcampCard() {
        sound.playClick()
        val state = _uiState.value
        if (state.bootcampCardIndex > 0) {
            _uiState.update {
                it.copy(
                    bootcampCardIndex = it.bootcampCardIndex - 1,
                    bootcampSelectedOption = null,
                    bootcampCardSolved = false,
                    bootcampFeedback = null,
                    bootcampIsError = false,
                    bootcampRouteFinished = false
                )
            }
        }
    }

    fun practiceFromBootcamp() {
        val route = _uiState.value.activeBootcampRoute ?: return
        startModuleTraining(route.targetModule)
    }

    fun startAdaptiveInfinite() {
        sound.playClick()
        val weakest = pickWeakestSkill(_uiState.value.telemetry)
        val exercise = MathProblemGenerator.generateForSubSkill(weakest)
        stepStartTimeMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                screen = AppScreen.TRAINER,
                mode = TrainingMode.ADAPTIVE_INFINITE,
                focusModule = null,
                currentExercise = exercise,
                currentStepIndex = 0,
                selectedOptionIndex = null,
                stepSolved = false,
                bugAlertText = null,
                showHint = false,
                hadErrorInCurrentExercise = false,
                exerciseCompleted = false,
                adaptiveTargetSkill = weakest,
                adaptiveCleanCount = _uiState.value.telemetry.cleanStreakBySkill[weakest] ?: 0
            )
        }
    }

    fun startModuleTraining(module: TopicModule) {
        sound.playClick()
        val exercise = MathProblemGenerator.generateForModule(module)
        stepStartTimeMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                screen = AppScreen.TRAINER,
                mode = TrainingMode.MODULE_FOCUS,
                focusModule = module,
                currentExercise = exercise,
                currentStepIndex = 0,
                selectedOptionIndex = null,
                stepSolved = false,
                bugAlertText = null,
                showHint = false,
                hadErrorInCurrentExercise = false,
                exerciseCompleted = false
            )
        }
    }

    fun startClassicExercise(exercise: MathExercise) {
        sound.playClick()
        stepStartTimeMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                screen = AppScreen.TRAINER,
                mode = TrainingMode.CLASSIC_BANK,
                focusModule = exercise.module,
                currentExercise = exercise,
                currentStepIndex = 0,
                selectedOptionIndex = null,
                stepSolved = false,
                bugAlertText = null,
                showHint = false,
                hadErrorInCurrentExercise = false,
                exerciseCompleted = false
            )
        }
    }

    fun startExamSimulator() {
        sound.playClick()
        val questions = listOf(
            MathProblemGenerator.generateForModule(TopicModule.DOMAIN),
            MathProblemGenerator.generateForModule(TopicModule.LIMITS),
            MathProblemGenerator.generateForModule(TopicModule.PARTIALS),
            MathProblemGenerator.generateForSubSkill(SubSkill.LIMITS_PARABOLIC_PATH),
            MathProblemGenerator.generateForSubSkill(SubSkill.ECONOMIC_MARGINALS)
        ).shuffled()

        stepStartTimeMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                screen = AppScreen.TRAINER,
                mode = TrainingMode.EXAM_SIMULATOR,
                focusModule = null,
                examQueue = questions,
                examIndex = 0,
                examMistakes = 0,
                examCleanQuestions = 0,
                examSecondsRemaining = 300,
                examTotalSeconds = 300,
                examWeakSkills = emptyList(),
                examSummary = null,
                currentExercise = questions.first(),
                currentStepIndex = 0,
                selectedOptionIndex = null,
                stepSolved = false,
                bugAlertText = null,
                showHint = false,
                hadErrorInCurrentExercise = false,
                exerciseCompleted = false
            )
        }
        startExamTimer()
    }

    private fun startExamTimer() {
        examTimerJob?.cancel()
        examTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (state.screen != AppScreen.TRAINER || state.mode != TrainingMode.EXAM_SIMULATOR) {
                    break
                }
                if (state.examSecondsRemaining <= 1) {
                    finishExam(elapsed = state.examTotalSeconds)
                    break
                } else {
                    _uiState.update { it.copy(examSecondsRemaining = it.examSecondsRemaining - 1) }
                }
            }
        }
    }

    fun toggleHint() {
        sound.playClick()
        _uiState.update { it.copy(showHint = !it.showHint) }
    }

    fun selectOption(optionIdx: Int) {
        val state = _uiState.value
        val exercise = state.currentExercise ?: return
        if (state.stepSolved || state.exerciseCompleted) return
        val step = exercise.steps.getOrNull(state.currentStepIndex) ?: return

        val elapsedMs = System.currentTimeMillis() - stepStartTimeMs
        val isCorrect = optionIdx == step.correctIndex

        if (isCorrect) {
            val fastBonus = elapsedMs <= 12_000L
            val nextStreak = state.telemetry.currentStreak + 1
            val isLastStep = state.currentStepIndex >= exercise.steps.lastIndex

            if (isLastStep) {
                sound.playComboFanfare()
            } else {
                sound.playStepSuccess(nextStreak)
            }

            viewModelScope.launch {
                repository.recordStepOutcome(
                    skill = exercise.subSkill,
                    correct = true,
                    fastBonus = fastBonus
                )
                if (isLastStep) {
                    repository.recordExerciseCompleted(
                        skill = exercise.subSkill,
                        hadErrorsInExercise = state.hadErrorInCurrentExercise,
                        classicId = if (exercise.isClassic) exercise.id else null
                    )
                }
            }

            val updatedCleanCount = if (isLastStep && !state.hadErrorInCurrentExercise) {
                state.adaptiveCleanCount + 1
            } else if (isLastStep) {
                0
            } else {
                state.adaptiveCleanCount
            }

            val updatedCleanQuestions = if (isLastStep && !state.hadErrorInCurrentExercise) {
                state.examCleanQuestions + 1
            } else {
                state.examCleanQuestions
            }

            _uiState.update {
                it.copy(
                    selectedOptionIndex = optionIdx,
                    stepSolved = true,
                    bugAlertText = null,
                    exerciseCompleted = isLastStep,
                    adaptiveCleanCount = updatedCleanCount,
                    examCleanQuestions = updatedCleanQuestions,
                    burstTrigger = if (isLastStep) it.burstTrigger + 1 else it.burstTrigger
                )
            }
        } else {
            sound.playError()
            val bugMsg = step.options.getOrNull(optionIdx)?.bugExplanation
                ?.ifBlank { "Revisa los signos y condiciones de este paso." }
                ?: "Revisa los signos y condiciones de este paso."

            viewModelScope.launch {
                repository.recordStepOutcome(
                    skill = exercise.subSkill,
                    correct = false,
                    fastBonus = false
                )
            }

            val updatedQueue = if (exercise.subSkill in state.reinforcementQueue) {
                state.reinforcementQueue
            } else {
                state.reinforcementQueue + exercise.subSkill
            }

            val updatedWeakExam = if (exercise.subSkill in state.examWeakSkills) {
                state.examWeakSkills
            } else {
                state.examWeakSkills + exercise.subSkill
            }

            _uiState.update {
                it.copy(
                    selectedOptionIndex = optionIdx,
                    bugAlertText = bugMsg,
                    hadErrorInCurrentExercise = true,
                    adaptiveCleanCount = 0,
                    reinforcementQueue = updatedQueue,
                    examMistakes = it.examMistakes + 1,
                    examWeakSkills = updatedWeakExam,
                    shakeTrigger = it.shakeTrigger + 1
                )
            }
        }
    }

    fun advanceStepOrExercise() {
        sound.playClick()
        val state = _uiState.value
        val exercise = state.currentExercise ?: return

        if (!state.exerciseCompleted) {
            stepStartTimeMs = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    currentStepIndex = it.currentStepIndex + 1,
                    selectedOptionIndex = null,
                    stepSolved = false,
                    bugAlertText = null,
                    showHint = false
                )
            }
            return
        }

        // Exercise completed: load next exercise according to mode
        when (state.mode) {
            TrainingMode.EXAM_SIMULATOR -> {
                val nextIdx = state.examIndex + 1
                if (nextIdx >= state.examQueue.size) {
                    val elapsed = state.examTotalSeconds - state.examSecondsRemaining
                    finishExam(elapsed)
                } else {
                    stepStartTimeMs = System.currentTimeMillis()
                    _uiState.update {
                        it.copy(
                            examIndex = nextIdx,
                            currentExercise = state.examQueue[nextIdx],
                            currentStepIndex = 0,
                            selectedOptionIndex = null,
                            stepSolved = false,
                            bugAlertText = null,
                            showHint = false,
                            hadErrorInCurrentExercise = false,
                            exerciseCompleted = false
                        )
                    }
                }
            }
            TrainingMode.ADAPTIVE_INFINITE -> {
                val currentTarget = state.adaptiveTargetSkill
                val cleanNow = state.adaptiveCleanCount
                val (nextSkill, nextCleanCount, remainingQueue) = when {
                    currentTarget != null && cleanNow < 3 -> {
                        Triple(currentTarget, cleanNow, state.reinforcementQueue - currentTarget)
                    }
                    state.reinforcementQueue.isNotEmpty() -> {
                        val queued = state.reinforcementQueue.first()
                        Triple(queued, 0, state.reinforcementQueue.drop(1))
                    }
                    else -> {
                        val weakest = pickWeakestSkill(state.telemetry, exclude = currentTarget)
                        Triple(weakest, 0, emptyList())
                    }
                }
                val nextEx = MathProblemGenerator.generateForSubSkill(nextSkill)
                stepStartTimeMs = System.currentTimeMillis()
                _uiState.update {
                    it.copy(
                        currentExercise = nextEx,
                        currentStepIndex = 0,
                        selectedOptionIndex = null,
                        stepSolved = false,
                        bugAlertText = null,
                        showHint = false,
                        hadErrorInCurrentExercise = false,
                        exerciseCompleted = false,
                        adaptiveTargetSkill = nextSkill,
                        adaptiveCleanCount = nextCleanCount,
                        reinforcementQueue = remainingQueue
                    )
                }
            }
            TrainingMode.MODULE_FOCUS -> {
                val mod = state.focusModule ?: exercise.module
                val nextEx = MathProblemGenerator.generateForModule(mod)
                stepStartTimeMs = System.currentTimeMillis()
                _uiState.update {
                    it.copy(
                        currentExercise = nextEx,
                        currentStepIndex = 0,
                        selectedOptionIndex = null,
                        stepSolved = false,
                        bugAlertText = null,
                        showHint = false,
                        hadErrorInCurrentExercise = false,
                        exerciseCompleted = false
                    )
                }
            }
            TrainingMode.CLASSIC_BANK -> {
                val classics = ClassicExercises.all
                val curIdx = classics.indexOfFirst { it.id == exercise.id }
                val nextEx = classics[(curIdx + 1) % classics.size]
                stepStartTimeMs = System.currentTimeMillis()
                _uiState.update {
                    it.copy(
                        currentExercise = nextEx,
                        currentStepIndex = 0,
                        selectedOptionIndex = null,
                        stepSolved = false,
                        bugAlertText = null,
                        showHint = false,
                        hadErrorInCurrentExercise = false,
                        exerciseCompleted = false
                    )
                }
            }
        }
    }

    private fun finishExam(elapsed: Int) {
        examTimerJob?.cancel()
        sound.playComboFanfare()
        val state = _uiState.value
        val summary = ExamResultSummary(
            totalQuestions = state.examQueue.size,
            cleanFirstTryCount = state.examCleanQuestions,
            totalMistakes = state.examMistakes,
            elapsedSeconds = elapsed.coerceAtLeast(1),
            weakSkills = state.examWeakSkills
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.EXAM_SUMMARY,
                examSummary = summary
            )
        }
    }

    private fun pickWeakestSkill(telemetry: UserTelemetry, exclude: SubSkill? = null): SubSkill {
        val candidates = if (exclude != null && telemetry.masteryBySkill.size > 1) {
            telemetry.masteryBySkill.filterKeys { it != exclude }
        } else {
            telemetry.masteryBySkill
        }
        return candidates.minByOrNull { it.value }?.key ?: SubSkill.DOMAIN_RADICAL_LOG
    }

    override fun onCleared() {
        examTimerJob?.cancel()
        super.onCleared()
    }
}
