package com.androidapp.noteapp.ui.note.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.androidapp.noteapp.ui.form.components.photos.getMediaType

@Composable
fun PhotosGrid(
    photos: List<String>
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var gridHeight by remember { mutableStateOf(200.dp) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        if (photos.isNotEmpty()) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { change, dragAmount ->
                                change.consume()
                                val delta = (dragAmount / density.density).dp
                                gridHeight = (gridHeight - delta).coerceIn(150.dp, 600.dp)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), CircleShape)
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    items(photos) { photo ->
                        val mediaType = getMediaType(context.contentResolver, photo.toUri())
                        val itemModifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(0.75f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.LightGray)

                        if (mediaType == "Image") {
                            AsyncImage(
                                model = photo,
                                contentDescription = "Selected Image",
                                contentScale = ContentScale.Crop,
                                modifier = itemModifier
                            )
                        } else if (mediaType == "Video") {
                            val imageLoader = ImageLoader.Builder(context)
                                .components { VideoFrameDecoder.Factory() }
                                .build()

                            val request = ImageRequest.Builder(context)
                                .data(photo)
                                .crossfade(true)
                                .build()

                            Box(modifier = itemModifier) {
                                AsyncImage(
                                    model = request,
                                    imageLoader = imageLoader,
                                    contentDescription = "Video Thumbnail",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )

                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                                )

                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play Button",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}