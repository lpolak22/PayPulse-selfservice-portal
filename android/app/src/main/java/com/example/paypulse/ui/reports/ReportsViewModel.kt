package com.example.paypulse.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.paypulse.core.report.ReportFormat
import com.example.paypulse.core.report.ReportFormats
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.data.AppContainer
import com.example.paypulse.domain.dashboard.DashboardPeriod
import com.example.paypulse.domain.merchant.MerchantRepository
import com.example.paypulse.domain.outlet.OutletRepository
import com.example.paypulse.domain.report.GeneratedReport
import com.example.paypulse.domain.report.GeneratedReportRepository
import com.example.paypulse.domain.report.GenerationResult
import com.example.paypulse.domain.report.ReportDownloads
import com.example.paypulse.domain.report.ReportGenerator
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.report.ReportSaveResult
import com.example.paypulse.domain.report.periodContaining
import com.example.paypulse.ui.reports.preview.ReportPreviewLoader
import com.example.paypulse.ui.reports.preview.ReportPreviewUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.Clock
import java.time.LocalDate

class ReportsViewModel(
    clock: Clock,
    private val merchantRepository: MerchantRepository,
    private val outletRepository: OutletRepository,
    reportRepository: ReportRepository,
    private val generatedReports: GeneratedReportRepository,
    private val downloads: ReportDownloads,
    private val formats: List<ReportFormat>,
    exportDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        initialState(LocalDate.now(clock.withZone(DashboardPeriod.ZONE)), formats.map { it.toOption() })
            .copy(canSaveToDownloads = downloads.isAvailable)
    )
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    private val _previewState = MutableStateFlow<ReportPreviewUiState>(ReportPreviewUiState.Loading)
    val previewState: StateFlow<ReportPreviewUiState> = _previewState.asStateFlow()

    private val generator = ReportGenerator(reportRepository, exportDispatcher)
    private val previewLoader = ReportPreviewLoader(generatedReports, reportRepository, formats)
    private var reportsJob: Job? = null
    private var previewJob: Job? = null
    private var previewId: String? = null
    private var merchantsJob: Job? = null
    private var outletsJob: Job? = null
    private var lastRequest: ReportRequest? = null

    init {
        loadMerchants()
        reportsJob = viewModelScope.launch { showStoredReports() }
    }

    fun onEvent(event: ReportsEvent) {
        when (event) {
            is ReportsEvent.MerchantSelected -> selectMerchant(event.id)
            is ReportsEvent.OutletSelected -> updateCriteria { it.copy(selectedOutletId = event.id) }
            is ReportsEvent.TypeSelected -> selectType(event.type)
            is ReportsEvent.PeriodDateSelected -> updateCriteria { it.copy(period = it.type.periodContaining(event.date)) }
            is ReportsEvent.FormatSelected -> updateCriteria { it.copy(selectedFormatId = event.id) }
            ReportsEvent.GenerateClicked -> generateSelected()
            ReportsEvent.RetryGenerate -> lastRequest?.let(::generate)
            ReportsEvent.RetryMerchants -> loadMerchants()
            ReportsEvent.RetryOutlets -> _uiState.value.selectedMerchantId?.let(::loadOutlets)
            is ReportsEvent.ReportClicked -> loadPreview(event.id)
            is ReportsEvent.PreviewOpened -> if (event.id != previewId) loadPreview(event.id)
            ReportsEvent.RetryPreview -> previewId?.let(::loadPreview)
            is ReportsEvent.SaveClicked -> saveToDownloads(event.id)
            is ReportsEvent.ShareClicked -> share(event.id)
            is ReportsEvent.ShareFinished -> finishSharing(event.opened)
            ReportsEvent.MessageShown -> _uiState.update { it.copy(message = null) }
            ReportsEvent.MenuClicked -> Unit
        }
    }

    private fun loadMerchants() {
        merchantsJob?.cancel()
        _uiState.update { it.copy(merchants = ReportOptions.Loading) }
        merchantsJob = viewModelScope.launch {
            val merchants = merchantRepository.loadAllReportOptions()
            _uiState.update { it.copy(merchants = merchants) }
            (merchants as? ReportOptions.Loaded)?.options?.singleOrNull()?.let { selectMerchant(it.id) }
        }
    }

    private fun selectMerchant(id: Long) {
        updateCriteria { it.copy(selectedMerchantId = id, selectedOutletId = null) }
        loadOutlets(id)
    }

    private fun selectType(type: ReportType) {
        updateCriteria { it.copy(type = type, period = type.periodContaining(it.period.from)) }
    }

    private fun updateCriteria(change: (ReportsUiState) -> ReportsUiState) {
        _uiState.update { change(it).withoutNoDataMessage() }
    }

    private fun loadOutlets(merchantId: Long) {
        outletsJob?.cancel()
        _uiState.update { it.copy(outlets = ReportOptions.Loading) }
        outletsJob = viewModelScope.launch {
            val outlets = outletRepository.loadAllReportOptions(merchantId)
            _uiState.update { it.copy(outlets = outlets) }
        }
    }

    private fun generateSelected() {
        val state = _uiState.value
        if (!state.canGenerate) return
        state.toRequest()?.let(::generate)
    }

    private fun generate(request: ReportRequest) {
        val format = formats.find { it.id == request.format.id } ?: return
        lastRequest = request
        _uiState.update { it.copy(generation = ReportGeneration.Generating) }
        viewModelScope.launch {
            val result = generator.generate(request.toFilter(), format)
            showResult(result, request)
        }
    }

    private suspend fun showResult(result: GenerationResult, request: ReportRequest) {
        when (result) {
            is GenerationResult.Generated -> storeGenerated(result.generated, request)
            GenerationResult.NoData -> _uiState.update { it.copy(generation = ReportGeneration.NoData) }
            GenerationResult.Failed -> _uiState.update { it.copy(generation = ReportGeneration.Failed) }
        }
    }

    private suspend fun storeGenerated(generated: GeneratedReport, request: ReportRequest) {
        try {
            val stored = generatedReports.save(request.toFileDetails(generated), generated.bytes)
            previewLoader.keep(stored.id, generated.report)
            reportsJob?.cancel()
            showStoredReports()
            _uiState.update { it.copy(generation = ReportGeneration.Idle) }
        } catch (error: IOException) {
            _uiState.update { it.copy(generation = ReportGeneration.Failed) }
        }
    }

    private suspend fun showStoredReports() {
        val reports = generatedReports.list().map { it.toItem() }
        _uiState.update { it.copy(reports = reports) }
    }

    private fun loadPreview(id: String) {
        previewId = id
        previewJob?.cancel()
        _previewState.value = ReportPreviewUiState.Loading
        previewJob = viewModelScope.launch { _previewState.value = previewLoader.load(id) }
    }

    private fun saveToDownloads(id: String) {
        viewModelScope.launch {
            val result = generatedReports.find(id)?.let { downloads.save(it) } ?: ReportSaveResult.Failed
            _uiState.update { it.copy(message = result.toMessage()) }
        }
    }

    private fun share(id: String) {
        viewModelScope.launch {
            val report = generatedReports.find(id)
            _uiState.update {
                if (report == null) it.copy(message = ReportMessage.ShareFailed) else it.copy(reportToShare = report)
            }
        }
    }

    private fun finishSharing(opened: Boolean) {
        _uiState.update { it.copy(reportToShare = null, message = if (opened) it.message else ReportMessage.ShareFailed) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ReportsViewModel(
                    clock = AppContainer.clock,
                    merchantRepository = AppContainer.merchantRepository,
                    outletRepository = AppContainer.outletRepository,
                    reportRepository = AppContainer.reportRepository,
                    generatedReports = AppContainer.generatedReportStore,
                    downloads = AppContainer.reportDownloadSaver,
                    formats = ReportFormats.available()
                )
            }
        }
    }
}

private fun initialState(today: LocalDate, formats: List<ReportFormatOption>) = ReportsUiState(
    today = today,
    type = ReportType.WEEKLY,
    period = ReportType.WEEKLY.periodContaining(today),
    formats = formats,
    selectedFormatId = formats.firstOrNull()?.id
)

private fun ReportFormat.toOption() = ReportFormatOption(id = id, label = label)

private fun ReportsUiState.toRequest(): ReportRequest? {
    val merchant = (merchants as? ReportOptions.Loaded)?.options?.find { it.id == selectedMerchantId } ?: return null
    val format = formats.find { it.id == selectedFormatId } ?: return null
    val outlet = (outlets as? ReportOptions.Loaded)?.options?.find { it.id == selectedOutletId }
    return ReportRequest(merchant = merchant, outlet = outlet, type = type, period = period, format = format)
}

private fun ReportsUiState.withoutNoDataMessage(): ReportsUiState =
    if (generation == ReportGeneration.NoData) copy(generation = ReportGeneration.Idle) else this

private fun ReportSaveResult.toMessage(): ReportMessage = when (this) {
    is ReportSaveResult.Saved -> ReportMessage.Saved(fileName)
    ReportSaveResult.Failed -> ReportMessage.SaveFailed
}
