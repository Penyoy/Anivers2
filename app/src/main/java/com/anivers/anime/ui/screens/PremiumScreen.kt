package com.anivers.anime.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anivers.anime.data.local.SettingsStore
import com.anivers.anime.data.repository.PremiumRepository
import com.anivers.anime.ui.components.GlassBackground
import com.anivers.anime.ui.components.GlassTopBar
import com.anivers.anime.ui.theme.Accent
import com.anivers.anime.ui.theme.GlassBg
import com.anivers.anime.ui.theme.GlassBorder
import com.anivers.anime.ui.theme.Hairline
import com.anivers.anime.ui.theme.SurfacePanel
import com.anivers.anime.ui.theme.TextMuted
import com.anivers.anime.ui.theme.TextPrimary
import com.anivers.anime.ui.theme.TextSecondary
import com.anivers.anime.utils.Constants
import kotlinx.coroutines.launch

/** Payment lives here, not in the profile screen. */
@Composable
fun PremiumScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { PremiumRepository(context) }
    val store = remember { SettingsStore(context) }
    val settings by store.flow.collectAsState(initial = com.anivers.anime.data.local.AppSettings())
    val isAdmin = remember { repo.isAdmin() }
    var busyPlan by remember { mutableStateOf<String?>(null) }

    val plans = listOf(
        Triple("1m", "1 Bulan", Constants.PREMIUM_1M_PRICE to Constants.PREMIUM_1M_DAYS),
        Triple("3m", "3 Bulan", Constants.PREMIUM_3M_PRICE to Constants.PREMIUM_3M_DAYS),
        Triple("5m", "5 Bulan", Constants.PREMIUM_5M_PRICE to Constants.PREMIUM_5M_DAYS)
    )

    GlassBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)
        ) {
            GlassTopBar(title = "Premium", subtitle = "Buka semua anime tanpa kunci", onBack = onBack)

            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isAdmin) {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(SurfacePanel).border(1.dp, Hairline, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Accent, modifier = Modifier.size(32.dp))
                        Text("Akses Admin Aktif", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Akun ${Constants.ADMIN_EMAIL} memiliki akses premium permanen. Pembayaran tidak diperlukan.",
                            color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center
                        )
                    }
                } else {
                    if (settings.isPremium) {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                                .background(SurfacePanel).border(1.dp, Hairline, RoundedCornerShape(20.dp))
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Accent, modifier = Modifier.size(28.dp))
                            Text("Premium aktif", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Semua anime terbuka tanpa kunci", color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    Text("Pilih paket", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    for ((plan, label, priceAndDays) in plans) {
                        val (price, days) = priceAndDays
                        val selected = settings.premiumPlan == plan && settings.isPremium
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .background(if (selected) SurfacePanel else GlassBg)
                                .border(1.dp, if (selected) Accent else GlassBorder, RoundedCornerShape(16.dp))
                                .clickable(enabled = busyPlan == null) {
                                    busyPlan = plan
                                    scope.launch {
                                        try {
                                            val result = repo.purchase(plan)
                                            android.widget.Toast.makeText(
                                                context,
                                                if (result.isSuccess) "Premium $label aktif" else "Gagal: ${result.exceptionOrNull()?.message ?: "coba lagi"}",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        } catch (_: Exception) {
                                            android.widget.Toast.makeText(context, "Gagal memproses pembayaran", android.widget.Toast.LENGTH_SHORT).show()
                                        } finally {
                                            busyPlan = null
                                        }
                                    }
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(Color(0x0AFFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (busyPlan == plan) {
                                    CircularProgressIndicator(color = Accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Text(days.toString().take(1), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("$days hari akses penuh", color = TextMuted, fontSize = 11.sp)
                            }
                            Text("Rp$price", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        "Pembayaran saat ini memakai gateway placeholder. Status premium disimpan di akun Firebase dan diperbarui setelah pembayaran terverifikasi.",
                        color = TextMuted, fontSize = 10.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
