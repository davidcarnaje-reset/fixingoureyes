package com.davidjosh.fixingoureyes.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidjosh.fixingoureyes.ui.theme.FixingOurEyesTheme

@Composable
fun LockOverlayScreen(
    verseTheme: String = "Default",
    onCloseClick: () -> Unit,
    onLetMeInClick: () -> Unit
) {
    val (verseText, verseReference) = when (verseTheme) {
        "Time Management" -> 
            "“Look carefully then how you walk, not as unwise but as wise, making the best use of the time, because the days are evil.”" to "Ephesians 5:15-16"
        "Purity & Temptation" -> 
            "“No temptation has overtaken you that is not common to man. God is faithful, and he will not let you be tempted beyond your ability, but with the temptation he will also provide the way of escape, that you may be able to endure it.”" to "1 Corinthians 10:13"
        "Focus & Diligence" -> 
            "“Whatever you do, work heartily, as for the Lord and not for men.”" to "Colossians 3:23"
        else -> 
            "“Walk by the Spirit, and you will not gratify the desires of the flesh.”" to "Galatians 5:16"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Bible Verse Section
            Text(
                text = verseText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 32.sp
            )
            
            Text(
                text = "- $verseReference",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Action Buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onCloseClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Okay, I will close the app")
                }

                OutlinedButton(
                    onClick = onLetMeInClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Let me in (3 mins)")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LockOverlayScreenPreview() {
    FixingOurEyesTheme {
        LockOverlayScreen(
            verseTheme = "Time Management",
            onCloseClick = {},
            onLetMeInClick = {}
        )
    }
}
