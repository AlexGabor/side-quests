package com.oanatopan.artproject.sumar.feature.journey

// Hidden for now (Oana, 2026-12-13): the station's photo box, the black square with a white border
// that held the placeholder rabbit. The toy now has no frame ("fără chenar la jucărie"): it's drawn
// free on the sky with the map (`Luggage.kt`), with its animations. Kept commented out in case the box
// comes back; nothing uses it.

// import androidx.compose.animation.AnimatedVisibility
// import androidx.compose.animation.fadeIn
// import androidx.compose.animation.fadeOut
// import androidx.compose.foundation.Image
// import androidx.compose.foundation.background
// import androidx.compose.foundation.border
// import androidx.compose.foundation.layout.Box
// import androidx.compose.foundation.layout.BoxWithConstraints
// import androidx.compose.foundation.layout.fillMaxSize
// import androidx.compose.foundation.layout.offset
// import androidx.compose.foundation.layout.size
// import androidx.compose.foundation.shape.RoundedCornerShape
// import androidx.compose.runtime.Composable
// import androidx.compose.ui.Modifier
// import androidx.compose.ui.draw.clip
// import androidx.compose.ui.geometry.Offset
// import androidx.compose.ui.geometry.Size
// import androidx.compose.ui.graphics.Color
// import androidx.compose.ui.layout.ContentScale
// import androidx.compose.ui.unit.Dp
// import androidx.compose.ui.unit.IntOffset
// import androidx.compose.ui.unit.dp
// import org.jetbrains.compose.resources.DrawableResource
// import org.jetbrains.compose.resources.painterResource
// import kotlin.math.roundToInt
//
// /** Side of the photo box on a station's screen. */
// private val PhotoBoxSize = 96.dp
//
// /** The photo box's white border and corners, like the label boxes in the map art. */
// private val PhotoBoxBorder = 4.dp
// private val PhotoBoxShape = RoundedCornerShape(3.dp)
//
// /**
//  * From the centre of the station's ring to the top-left corner of its photo box, in map units, the
//  * same along both axes: just clear of the ring, diagonally below it to the right.
//  */
// private const val PhotoBoxOffset = 24f
//
// /**
//  * The photo box of [station], on top of the map just below and to the right of its ring, wherever
//  * the camera has put that ring (stations near the map's edge sit off the focal point). Not part of
//  * the map: only the current station's box shows, while [visible], fading in and out.
//  *
//  * [zoom] is the camera's zoom. It's read as the box is placed, so the box follows the ring frame by
//  * frame while the camera zooms back out after the station's audio.
//  */
// @Composable
// internal fun StationPhotoOverlay(
//     station: Int,
//     visible: Boolean,
//     bottomPanelHeight: Dp,
//     zoom: () -> Float,
//     modifier: Modifier = Modifier,
// ) {
//     BoxWithConstraints(modifier.fillMaxSize()) {
//         val screen = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
//         AnimatedVisibility(
//             visible = visible,
//             modifier = Modifier.offset {
//                 val ring = route[station].position
//                 val camera = MapCamera(
//                     point = ring,
//                     zoom = zoom(),
//                     size = screen,
//                     density = density,
//                     bottomPanelHeight = bottomPanelHeight.toPx(),
//                 )
//                 val corner = camera.toScreen(ring + Offset(PhotoBoxOffset, PhotoBoxOffset))
//                 IntOffset(corner.x.roundToInt(), corner.y.roundToInt())
//             },
//             enter = fadeIn(),
//             exit = fadeOut(),
//         ) {
//             StationPhotoBox(route[station].photo)
//         }
//     }
// }
//
// /**
//  * A square styled like the label boxes in the map art: black, with a white border. Shows [photo],
//  * cropped to fill it, or stays empty when null.
//  */
// @Composable
// private fun StationPhotoBox(photo: DrawableResource?, modifier: Modifier = Modifier) {
//     Box(
//         modifier = modifier
//             .size(PhotoBoxSize)
//             .clip(PhotoBoxShape)
//             .background(Color.Black)
//             // Drawn over the photo, so its edges sit under the border.
//             .border(PhotoBoxBorder, Color.White, PhotoBoxShape),
//     ) {
//         if (photo != null) {
//             Image(
//                 painter = painterResource(photo),
//                 contentDescription = null,
//                 contentScale = ContentScale.Crop,
//                 modifier = Modifier.fillMaxSize(),
//             )
//         }
//     }
// }
