/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.sections

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.dynamicisland.ui.components.rememberCachedAppIcon

@Composable
internal fun rememberAppIcon(packageName: String): ImageBitmap? = rememberCachedAppIcon(packageName)
