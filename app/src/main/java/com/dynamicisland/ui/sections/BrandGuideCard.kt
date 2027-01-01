/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.sections

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.ui.SettingsCard

/** Brand ids the guide knows; detection maps a manufacturer prefix onto one. */
enum class BrandGuide {
    Samsung,
    Xiaomi,
    Huawei,
    Oppo,
    Vivo,
    Google;

    companion object {
        /** Detects from [Build.MANUFACTURER]; falls back to [Google] for everything else. */
        fun detect(manufacturer: String = Build.MANUFACTURER): BrandGuide {
            val m = manufacturer.lowercase()
            return when {
                "samsung" in m -> Samsung
                "xiaomi" in m || "redmi" in m || "poco" in m -> Xiaomi
                "huawei" in m || "honor" in m -> Huawei
                "oppo" in m || "realme" in m || "oneplus" in m -> Oppo
                "vivo" in m || "iqoo" in m -> Vivo
                else -> Google
            }
        }
    }
}

/**
 * One UI / MIUI / EMUI-style setup wizard: the phone's maker is detected and the
 * card walks through that brand's autostart and battery steps, which are the reason
 * most fresh installs "the island never shows up".
 */
@Composable
fun BrandGuideCard() {
    val detected = remember { BrandGuide.detect() }
    var selected by rememberSaveable { mutableStateOf(detected) }

    SettingsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardTitleBlock(
                title = stringResource(R.string.brand_guide_title),
                description = stringResource(R.string.brand_guide_intro)
            )
            Text(
                text = stringResource(
                    R.string.brand_guide_detected,
                    stringResource(brandNameRes(detected))
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(brandStepsRes(selected)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrandGuide.entries.forEach { brand ->
                    FilterChip(
                        selected = selected == brand,
                        onClick = { selected = brand },
                        label = {
                            Text(
                                stringResource(brandNameRes(brand)),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun brandNameRes(brand: BrandGuide): Int = when (brand) {
    BrandGuide.Samsung -> R.string.brand_name_samsung
    BrandGuide.Xiaomi -> R.string.brand_name_xiaomi
    BrandGuide.Huawei -> R.string.brand_name_huawei
    BrandGuide.Oppo -> R.string.brand_name_oppo
    BrandGuide.Vivo -> R.string.brand_name_vivo
    BrandGuide.Google -> R.string.brand_name_google
}

private fun brandStepsRes(brand: BrandGuide): Int = when (brand) {
    BrandGuide.Samsung -> R.string.brand_steps_samsung
    BrandGuide.Xiaomi -> R.string.brand_steps_xiaomi
    BrandGuide.Huawei -> R.string.brand_steps_huawei
    BrandGuide.Oppo -> R.string.brand_steps_oppo
    BrandGuide.Vivo -> R.string.brand_steps_vivo
    BrandGuide.Google -> R.string.brand_steps_google
}
