package com.androidapp.noteapp.ui.home.components.dock.searchBar

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle

@Composable
fun highlightQuery(
    text: String,
    query: String
): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)

    val annotated = AnnotatedString.Builder()
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()

    var startIndex = 0

    while (true) {
        val index = lowerText.indexOf(lowerQuery, startIndex)
        if (index == -1) {
            annotated.append(text.substring(startIndex))
            break
        }

        // texte avant le match
        annotated.append(text.substring(startIndex, index))

        // texte surligné
        annotated.pushStyle(
            SpanStyle(
                background = MaterialTheme.colorScheme.primaryContainer,
                color = MaterialTheme.colorScheme.primary
            )
        )
        annotated.append(text.substring(index, index + query.length))
        annotated.pop()

        startIndex = index + query.length
    }

    return annotated.toAnnotatedString()
}
