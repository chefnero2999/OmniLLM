package com.omni.llm.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omni.llm.ui.theme.OmniPalette

/**
 * 3-screen skippable first-run onboarding (Phase 5c).
 * Screen 1: What runs on-device (local offline privacy).
 * Screen 2: What goes to the cloud (transparent keyless routing, linked to privacy policy).
 * Screen 3: How to add a model (download catalog or import GGUF).
 */
@Composable
fun WelcomeScreen(
    deviceSummary: String,
    onDownloadModel: () -> Unit,
    onEnableCloud: () -> Unit,
    onImport: () -> Unit,
    cloudEnabled: Boolean,
) {
    var step by remember { mutableStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Bar: Step Indicator & Skip
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .width(if (step == i) 24.dp else 8.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (step == i) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }
            TextButton(onClick = onDownloadModel) {
                Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Center Content Body
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
        ) {
            when (step) {
                0 -> {
                    // Screen 1: What runs on-device
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(OmniPalette.ok.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = OmniPalette.ok)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("100% On-Device", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Complete local privacy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "OmniLLM runs quantized GGUF language models directly on your phone's CPU and GPU via llama.cpp. " +
                                    "In local mode, zero prompts or files ever leave your device — the app functions completely offline in airplane mode.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 19.sp,
                            )
                            Text(
                                "Hardware Profile: $deviceSummary",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                1 -> {
                    // Screen 2: Transparent Keyless Cloud
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(OmniPalette.info.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Cloud, contentDescription = null, tint = OmniPalette.info)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Keyless Cloud", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Zero keys, zero accounts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "When opted-in, OmniLLM routes requests to verified open-weight cloud endpoints (OVHcloud, LLM7, Pollinations) " +
                                    "for high-speed agent execution and large models. Cleartext HTTP is blocked app-wide, and no personal telemetry is collected.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 19.sp,
                            )
                            OutlinedButton(
                                onClick = onEnableCloud,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = OmniPalette.info),
                            ) {
                                Text(if (cloudEnabled) "Cloud Fallback: ON (Tap to toggle)" else "Enable Cloud Fallback (Optional)")
                            }
                        }
                    }
                }
                2 -> {
                    // Screen 3: How to add a model
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Get Started", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Download or import your model", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onDownloadModel,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Explore Model Vault", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onImport,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Import Existing .GGUF File")
                        }
                    }
                }
            }
        }

        // Bottom Navigation Buttons
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Back")
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            if (step < 2) {
                Button(
                    onClick = { step++ },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Next")
                }
            } else {
                Button(
                    onClick = onDownloadModel,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Enter Studio")
                }
            }
        }
    }
}
