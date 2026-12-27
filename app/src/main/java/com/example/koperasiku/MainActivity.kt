package com.example.koperasiku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.koperasiku.data.api.NetworkModule
import com.example.koperasiku.data.local.ProofFileManager
import com.example.koperasiku.data.local.ReportFileManager
import com.example.koperasiku.data.local.TokenDataStore
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.ui.theme.KoperasiKuTheme
import com.example.koperasiku.ui1.KoperasiNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenDataStore = TokenDataStore(applicationContext)
        val proofFileManager = ProofFileManager(applicationContext)
        val reportFileManager = ReportFileManager(applicationContext)
        val apiService = NetworkModule.provideApiService(tokenDataStore)
        val repository = KoperasiRepository(
            api = apiService,
            tokenDataStore = tokenDataStore,
            proofFileManager = proofFileManager,
            reportFileManager = reportFileManager
        )

        setContent {
            val session by repository.sessionFlow.collectAsState(initial = null)

            KoperasiKuTheme {
                Surface {
                    KoperasiNavGraph(
                        repository = repository,
                        session = session
                    )
                }
            }
        }
    }
}