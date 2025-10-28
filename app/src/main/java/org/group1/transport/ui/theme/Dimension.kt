package org.group1.transport.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp

object Dimensions {
    val paddingSmall = 8.dp
    val floatingButtonSize = 20.dp
    val dialogShape = RoundedCornerShape(8.dp)
}

val MaterialTheme.dimensions
    get() = Dimensions
