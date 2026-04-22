package com.androidapp.noteapp.ui.form.components.expiredDate

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CancelPresentation
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.utils.extractDateFromText
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ExpireDateAddition(
    title: String, content: String, expireDate: LocalDate?, onExpireDateChange: (LocalDate?) -> Unit
) {
    var detectedDate by remember { mutableStateOf<LocalDate?>(null) }

    LaunchedEffect(title, content) {
        delay(500)
        val textToScan = "$title $content".take(500)
        detectedDate = extractDateFromText(textToScan)
    }

    var selectedDate by remember(expireDate) {
        mutableStateOf(expireDate)
    }

    var showPicker by remember { mutableStateOf(false) }

    val displayedDate = selectedDate ?: detectedDate

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (displayedDate != null) {
            Text(
                if (expireDate == null) stringResource(R.string.detect_expire_date_text) else stringResource(
                    R.string.expire_date_alert
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = displayedDate.format(
                    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                ),
                style = MaterialTheme.typography.titleLarge,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = { showPicker = true },
                content = {
                    Icon(Icons.Default.EditCalendar, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.update_expire_date))
                },
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedButton(
                onClick = {
                    if (expireDate == null) {
                        onExpireDateChange(displayedDate)
                    } else {
                        onExpireDateChange(null)
                    }
                },
                content = {
                    Text(
                        if (expireDate == null) {
                            Icon(Icons.Default.LibraryAdd, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            stringResource(R.string.expire_date_btn_when_detect)
                        } else {
                            Icon(
                                Icons.Default.CancelPresentation,
                                null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            stringResource(R.string.cancel_expire_date)
                        }
                    )
                },
                shape = RoundedCornerShape(14.dp)
            )
        } else {
            OutlinedButton(
                onClick = { showPicker = true },
                content = {
                    Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.expire_date_btn))
                },
                shape = RoundedCornerShape(14.dp)
            )
        }

        if (showPicker) {
            DatePickerDialogComposable(
                initialDate = displayedDate ?: LocalDate.now(),
                onDateSelected = {
                    selectedDate = it
                    onExpireDateChange(it)
                    showPicker = false
                },
                onDismiss = { showPicker = false })
        }
    }
}
