package com.example.paypulse.data

import android.content.Context
import com.example.paypulse.BuildConfig
import com.example.paypulse.data.activation.ApiActivationRepository
import com.example.paypulse.data.auth.ApiAuthRepository
import com.example.paypulse.data.auth.EncryptedTokenStorage
import com.example.paypulse.data.auth.SessionStore
import com.example.paypulse.data.auth.TokenStorage
import com.example.paypulse.data.dashboard.ApiDashboardRepository
import com.example.paypulse.data.merchant.ApiMerchantRepository
import com.example.paypulse.data.outlet.ApiOutletRepository
import com.example.paypulse.data.passwordreset.ApiPasswordResetRepository
import com.example.paypulse.data.remote.ActivationApi
import com.example.paypulse.data.remote.AuthApi
import com.example.paypulse.data.remote.BearerTokenInterceptor
import com.example.paypulse.data.remote.CurrentUserApi
import com.example.paypulse.data.remote.DashboardApi
import com.example.paypulse.data.remote.ErrorResponseParser
import com.example.paypulse.data.remote.MerchantApi
import com.example.paypulse.data.remote.OutletApi
import com.example.paypulse.data.remote.PasswordResetApi
import com.example.paypulse.data.remote.ReportApi
import com.example.paypulse.data.remote.TerminalApi
import com.example.paypulse.data.remote.TokenRefreshAuthenticator
import com.example.paypulse.data.remote.TransactionApi
import com.example.paypulse.data.remote.UserApi
import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.createOkHttpClient
import com.example.paypulse.data.remote.createRetrofit
import com.example.paypulse.data.remote.withTokenAuthentication
import com.example.paypulse.data.report.ApiReportRepository
import com.example.paypulse.data.report.GeneratedReportStore
import com.example.paypulse.data.report.MediaStoreDownloadsWriter
import com.example.paypulse.data.report.ReportDownloadSaver
import com.example.paypulse.data.report.ReportSharer
import com.example.paypulse.data.security.KeystoreCipher
import com.example.paypulse.data.terminal.ApiTerminalRepository
import com.example.paypulse.data.transaction.ApiTransactionDetailsRepository
import com.example.paypulse.data.transaction.ApiTransactionRepository
import com.example.paypulse.data.user.ApiUserRepository
import com.example.paypulse.domain.activation.ActivationRepository
import com.example.paypulse.domain.auth.AuthRepository
import com.example.paypulse.domain.dashboard.DashboardRepository
import com.example.paypulse.domain.merchant.MerchantRepository
import com.example.paypulse.domain.outlet.OutletRepository
import com.example.paypulse.domain.passwordreset.PasswordResetRepository
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.terminal.TerminalRepository
import com.example.paypulse.domain.transaction.TransactionDetailsRepository
import com.example.paypulse.domain.transaction.TransactionRepository
import com.example.paypulse.domain.user.UserRepository
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.create
import java.io.File
import java.time.Clock

object AppContainer {
    private lateinit var applicationContext: Context

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    private val json: Json by lazy { createApiJson() }
    private val errorResponseParser: ErrorResponseParser by lazy { ErrorResponseParser(json) }
    private val httpClient: OkHttpClient by lazy { createOkHttpClient() }
    private val publicRetrofit: Retrofit by lazy { createRetrofit(BuildConfig.API_BASE_URL, json, httpClient) }
    private val authApi: AuthApi by lazy { publicRetrofit.create() }
    private val activationApi: ActivationApi by lazy { publicRetrofit.create() }
    private val passwordResetApi: PasswordResetApi by lazy { publicRetrofit.create() }
    private val tokenStorage: TokenStorage by lazy { EncryptedTokenStorage(applicationContext, KeystoreCipher()) }
    private val sessionStore: SessionStore by lazy { SessionStore() }

    private val authenticatedRetrofit: Retrofit by lazy {
        val client = httpClient.withTokenAuthentication(
            BearerTokenInterceptor(tokenStorage),
            TokenRefreshAuthenticator(authApi, tokenStorage, sessionStore, errorResponseParser)
        )
        createRetrofit(BuildConfig.API_BASE_URL, json, client)
    }
    private val currentUserApi: CurrentUserApi by lazy { authenticatedRetrofit.create() }
    private val dashboardApi: DashboardApi by lazy { authenticatedRetrofit.create() }
    private val transactionApi: TransactionApi by lazy { authenticatedRetrofit.create() }
    private val merchantApi: MerchantApi by lazy { authenticatedRetrofit.create() }
    private val outletApi: OutletApi by lazy { authenticatedRetrofit.create() }
    private val terminalApi: TerminalApi by lazy { authenticatedRetrofit.create() }
    private val reportApi: ReportApi by lazy { authenticatedRetrofit.create() }
    private val userApi: UserApi by lazy { authenticatedRetrofit.create() }

    val authRepository: AuthRepository by lazy {
        ApiAuthRepository(authApi, currentUserApi, errorResponseParser, tokenStorage, sessionStore)
    }

    val activationRepository: ActivationRepository by lazy {
        ApiActivationRepository(activationApi, errorResponseParser)
    }
    val passwordResetRepository: PasswordResetRepository by lazy {
        ApiPasswordResetRepository(passwordResetApi, errorResponseParser)
    }
    val userRepository: UserRepository by lazy { ApiUserRepository(userApi, errorResponseParser) }

    val clock: Clock = Clock.systemUTC()
    val dashboardRepository: DashboardRepository by lazy { ApiDashboardRepository(dashboardApi) }
    val transactionRepository: TransactionRepository by lazy { ApiTransactionRepository(transactionApi) }
    val transactionDetailsRepository: TransactionDetailsRepository by lazy {
        ApiTransactionDetailsRepository(transactionApi, errorResponseParser)
    }
    val merchantRepository: MerchantRepository by lazy { ApiMerchantRepository(merchantApi) }
    val outletRepository: OutletRepository by lazy { ApiOutletRepository(outletApi) }
    val terminalRepository: TerminalRepository by lazy { ApiTerminalRepository(terminalApi) }
    val reportRepository: ReportRepository by lazy { ApiReportRepository(reportApi, errorResponseParser) }
    val generatedReportStore: GeneratedReportStore by lazy {
        GeneratedReportStore(File(applicationContext.filesDir, "reports"), clock)
    }
    val reportDownloadSaver: ReportDownloadSaver by lazy {
        ReportDownloadSaver(generatedReportStore, MediaStoreDownloadsWriter(applicationContext.contentResolver))
    }
    val reportSharer: ReportSharer by lazy { ReportSharer(applicationContext, generatedReportStore) }
}
