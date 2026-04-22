package com.androidapp.noteapp.ui.home.components.notes

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.R

@Composable
fun EmptyListScreen(
    navigateToForm: () -> Unit
) {
    Text(
        text = stringResource(R.string.no_note_alert),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.tertiary,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.size(20.dp))

    Button(
        onClick = navigateToForm,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.tertiary
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(10.dp),
        content = {
            Text(
                stringResource(R.string.create_note),
                fontSize = 20.sp
            )
        }
    )
}