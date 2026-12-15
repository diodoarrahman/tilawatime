package io.github.diodoarrahman.tilawatime.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.diodoarrahman.tilawatime.shared.AppInfo

/**
 * Akar tampilan aplikasi. Saat ini hanya layar sementara;
 * navigasi 3 tab (Beranda, Mushaf, Progres) dibangun di milestone M2.
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = AppInfo.NAME, style = MaterialTheme.typography.headlineMedium)
                Text(text = "Baca dulu, baru main.", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
