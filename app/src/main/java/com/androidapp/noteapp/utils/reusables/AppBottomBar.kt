package com.androidapp.noteapp.utils.reusables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppBottomBar(
    navigateToUserScreen: () -> Unit,
    navigateToMainScreen: () -> Unit,
    navigateToGameScreen: () -> Unit,
    navigateToFormScreen: () -> Unit
) {
    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        content = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp),
            ) {
                IconButton(onClick = { navigateToMainScreen() }) {
                    Icon(
                        Icons.Filled.Home,
                        contentDescription = "Home Button",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                IconButton(onClick = { navigateToUserScreen() }) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "Profile Button",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                IconButton(onClick = { navigateToGameScreen() }) {
                    Icon(
                        Icons.Filled.Games,
                        contentDescription = "Settings Button",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    ElevatedButton(
                        onClick = { navigateToFormScreen() },
                        content = {
                            Icon(
                                Icons.AutoMirrored.Filled.StickyNote2,
                                contentDescription = "Create note button",
                                Modifier.size(26.dp)
                            )
                        },
                        elevation = ButtonDefaults.elevatedButtonElevation(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.tertiary,
                            disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            disabledContentColor = MaterialTheme.colorScheme.secondary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(end = 20.dp)
                    )
                }
            }
        }
    )
}