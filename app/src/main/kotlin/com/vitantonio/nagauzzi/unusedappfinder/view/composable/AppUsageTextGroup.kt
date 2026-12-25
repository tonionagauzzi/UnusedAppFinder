package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitantonio.nagauzzi.unusedappfinder.R
import com.vitantonio.nagauzzi.unusedappfinder.extension.getString
import com.vitantonio.nagauzzi.unusedappfinder.view.theme.UnusedAppListTheme
import java.time.Instant

@Composable
fun AppUsageTextGroup(
    modifier: Modifier,
    name: String,
    lastUsedTime: Long?,
    installedTime: Long,
) {
    AppUsageText(
        modifier = modifier,
        innerModifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
        fontSize = 16.sp,
        text = name
    )
    AppUsageText(
        modifier = modifier,
        innerModifier = Modifier.padding(top = 2.dp),
        text = stringResource(R.string.label_last_used_date) + stringResource(R.string.label_separator)
    )
    AppUsageText(
        modifier = modifier,
        text = lastUsedTime?.let { formatDate(it) } ?: stringResource(R.string.label_unknown)
    )
    AppUsageText(
        modifier = modifier,
        innerModifier = Modifier.padding(top = 2.dp),
        text = stringResource(R.string.label_installed_date) + stringResource(R.string.label_separator)
    )
    AppUsageText(
        modifier = modifier,
        innerModifier = Modifier.padding(bottom = 12.dp),
        text = formatDate(installedTime)
    )
}

@Composable
private fun AppUsageText(
    modifier: Modifier,
    innerModifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp,
    text: String,
) {
    Text(
        modifier = modifier
            .width(128.dp)
            .then(innerModifier),
        fontSize = fontSize,
        maxLines = 1,
        text = text,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun formatDate(epochMilli: Long): String =
    Instant.ofEpochMilli(epochMilli).getString(stringResource(R.string.format_date))

@Preview(showBackground = true)
@Composable
fun PreviewAppUsageTextGroup() {
    UnusedAppListTheme {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AppUsageTextGroup(
                modifier = Modifier,
                name = "name0",
                installedTime = 0,
                lastUsedTime = 0
            )
        }
    }
}
