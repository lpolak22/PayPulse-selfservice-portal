package com.example.paypulse.ui.outlets.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.ui.components.SkeletonBlock
import com.example.paypulse.ui.components.rememberSkeletonAlpha

private const val SKELETON_TERMINALS = 3

@Composable
fun OutletDetailsSkeleton(modifier: Modifier = Modifier) {
    val alphaState = rememberSkeletonAlpha()
    val alpha = { alphaState.value }
    val description = stringResource(R.string.loading)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clearAndSetSemantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonBlock(alpha, Modifier.width(220.dp).height(32.dp), MaterialTheme.shapes.small)
        SkeletonBlock(alpha, Modifier.fillMaxWidth().height(112.dp), MaterialTheme.shapes.large)
        SkeletonBlock(alpha, Modifier.fillMaxWidth().height(288.dp), MaterialTheme.shapes.large)
        repeat(SKELETON_TERMINALS) {
            SkeletonBlock(alpha, Modifier.fillMaxWidth().height(72.dp), RoundedCornerShape(20.dp))
        }
    }
}
