package com.example.paypulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.paypulse.R

data class BreadcrumbItem(val label: String, val onClick: (() -> Unit)? = null)

@Composable
fun Breadcrumb(items: List<BreadcrumbItem>, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) Separator()
            BreadcrumbLabel(item = item, modifier = if (index > 0) Modifier.weight(1f, fill = false) else Modifier)
        }
    }
}

@Composable
private fun Separator() {
    Text(
        text = stringResource(R.string.breadcrumb_separator),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.clearAndSetSemantics { }
    )
}

@Composable
private fun BreadcrumbLabel(item: BreadcrumbItem, modifier: Modifier) {
    val onClick = item.onClick
    if (onClick == null) {
        LabelText(text = item.label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
        return
    }
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 4.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        LabelText(text = item.label)
    }
}

@Composable
private fun LabelText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
