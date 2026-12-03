/*
 * Copyright (c) 2025 Vitor Pamplona
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to use,
 * copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the
 * Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
 * AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.vitorpamplona.amethyst.commons.ui.screen.loggedIn.shorts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitorpamplona.amethyst.commons.feeds.FeedState
import com.vitorpamplona.amethyst.commons.icons.symbols.MaterialSymbols
import com.vitorpamplona.amethyst.commons.model.Note
import com.vitorpamplona.amethyst.commons.model.navigation.routes.routeReplyTo
import com.vitorpamplona.amethyst.commons.ui.navigation.navs.INav
import com.vitorpamplona.amethyst.commons.ui.note.LikeReaction
import com.vitorpamplona.amethyst.commons.ui.note.ObserveLikeIcon
import com.vitorpamplona.amethyst.commons.ui.note.ReplyReaction
import com.vitorpamplona.amethyst.commons.ui.note.ShareReaction
import com.vitorpamplona.amethyst.commons.ui.platform.LocalAppPlatform
import com.vitorpamplona.amethyst.commons.ui.playback.composable.MediaControllerState
import com.vitorpamplona.amethyst.commons.viewmodels.AccountViewModel
import com.vitorpamplona.quartz.nip71Video.VideoEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Balash reels: one full-screen video per page, snapping vertically like a native short-video
 * feed. Each page is the height of the viewport, so the next video is already laid out and the
 * player can prepare it while the current one is on screen.
 */
@Composable
fun ShortsFeedLoaded(
    loaded: FeedState.Loaded,
    listState: LazyListState,
    accountViewModel: AccountViewModel,
    nav: INav,
    filter: ReelFilter = ReelFilter.Global,
    bottomInset: Dp = 0.dp,
) {
    val items by loaded.feed.collectAsStateWithLifecycle()
    val snap = rememberSnapFlingBehavior(lazyListState = listState)

    val all = items.list
    val visible =
        remember(all, filter) {
            when (filter) {
                ReelFilter.Global -> all
                ReelFilter.Following -> all.filter { item -> item.author?.let { accountViewModel.account.isFollowing(it) } == true }
                ReelFilter.Local -> all.filter { item -> item.event?.tags?.any { it.firstOrNull() == "g" || it.firstOrNull() == "geo" } == true }
            }
        }

    Box(Modifier.fillMaxSize().background(Color.Black).padding(bottom = bottomInset)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            flingBehavior = snap,
        ) {
            itemsIndexed(
                visible,
                key = { _, item -> item.idHex },
                contentType = { _, item -> item.event?.kind ?: -1 },
            ) { _, item ->
                if (item.event is VideoEvent) {
                    BalashReelPage(item, accountViewModel, nav)
                }
            }
        }

        if (visible.isEmpty()) {
            Text(
                text = "لا توجد ريلز في هذا الفلتر",
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun LazyItemScope.BalashReelPage(
    note: Note,
    accountViewModel: AccountViewModel,
    nav: INav,
) {
    val event = note.event as? VideoEvent ?: return
    val backgroundColor = remember(note) { mutableStateOf(Color.Black) }
    val offer = remember(note.idHex) { offerFor(note) }
    val scope = rememberCoroutineScope()
    val speak = LocalAppPlatform.current.rememberSpeaker()

    var controller by remember { mutableStateOf<MediaControllerState?>(null) }
    var isPaused by remember { mutableStateOf(false) }
    var showHeart by remember { mutableStateOf(false) }
    var showOffer by remember { mutableStateOf(false) }
    var isLiked by remember { mutableStateOf(false) }

    ObserveLikeIcon(note, accountViewModel) { reaction ->
        SideEffect { isLiked = reaction != null }
    }

    Box(modifier = Modifier.fillParentMaxSize().background(Color.Black)) {
        VideoCardImage(
            note = note,
            event = event,
            backgroundColor = backgroundColor,
            accountViewModel = accountViewModel,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            onVideoControllerReady = { ready ->
                controller = ready
                isPaused = !ready.isPlaying()
            },
        )

        // Scrim: keeps the rail, price card and caption readable on any frame.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.35f),
                            0.18f to Color.Transparent,
                            0.5f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.92f),
                        ),
                    ),
        )

        // Tap: pause/play. Double tap: like with a heart burst. Long press: open the offer.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .pointerInput(note.idHex) {
                        detectTapGestures(
                            onTap = {
                                controller?.let {
                                    it.togglePlayPause()
                                    isPaused = !it.isPlaying()
                                }
                            },
                            onDoubleTap = {
                                if (!isLiked) accountViewModel.reactToOrDelete(note)
                                showHeart = true
                                scope.launch {
                                    delay(650)
                                    showHeart = false
                                }
                            },
                            onLongPress = { showOffer = true },
                        )
                    },
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, end = 78.dp, bottom = 104.dp),
        ) {
            BalashOfferCard(offer = offer, onClick = { showOffer = true })
            Spacer(Modifier.height(12.dp))
            Text(
                text = note.author?.toBestDisplayName().orEmpty(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val caption = event.title() ?: note.event?.content?.ifBlank { null }
            if (!caption.isNullOrBlank()) {
                var expanded by remember(note.idHex) { mutableStateOf(false) }
                Text(
                    text = caption,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 14.sp,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { expanded = !expanded },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (expanded) "أقل" else "المزيد",
                        color = BalashEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { expanded = !expanded }.padding(vertical = 4.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { speak(caption) }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            symbol = MaterialSymbols.AutoMirrored.VolumeUp,
                            contentDescription = "قراءة الوصف",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        BalashActionRail(
            note = note,
            accountViewModel = accountViewModel,
            nav = nav,
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 112.dp),
        )

        AnimatedVisibility(
            visible = showHeart,
            enter = scaleIn(initialScale = 0.4f) + fadeIn(),
            exit = scaleOut(targetScale = 1.6f) + fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Icon(
                symbol = MaterialSymbols.Favorite,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(120.dp),
            )
        }

        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier.size(84.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.38f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    symbol = MaterialSymbols.PlayArrow,
                    contentDescription = "تشغيل",
                    tint = Color.White,
                    modifier = Modifier.size(46.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = showOffer,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { showOffer = false },
            )
        }

        AnimatedVisibility(
            visible = showOffer,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BalashOfferSheet(offer = offer, onDismiss = { showOffer = false })
        }
    }
}

@Composable
private fun BalashActionRail(
    note: Note,
    accountViewModel: AccountViewModel,
    nav: INav,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LikeReaction(
            baseNote = note,
            grayTint = Color.White,
            accountViewModel = accountViewModel,
            nav = nav,
            iconSize = 30.dp,
            heartSizeModifier = Modifier.size(30.dp),
            iconFontSize = 26.sp,
        )
        ReplyReaction(
            baseNote = note,
            grayTint = Color.White,
            accountViewModel = accountViewModel,
            showCounter = true,
            iconSizeModifier = Modifier.size(30.dp),
        ) {
            nav.nav { routeReplyTo(note, accountViewModel.account) }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ShareReaction(
                note = note,
                accountViewModel = accountViewModel,
                nav = nav,
                grayTint = Color.White,
                barChartModifier = Modifier.size(30.dp),
            )
            Text("مشاركة", color = Color.White, fontSize = 11.sp)
        }
        BalashSaveButton(note = note, accountViewModel = accountViewModel)
    }
}

@Composable
private fun BalashSaveButton(
    note: Note,
    accountViewModel: AccountViewModel,
) {
    val scope = rememberCoroutineScope()
    var saved by remember(note.idHex) {
        mutableStateOf(accountViewModel.account.bookmarkState.isInPublicBookmarks(note))
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = {
                scope.launch {
                    if (saved) {
                        accountViewModel.account.removeBookmark(note, false)
                    } else {
                        accountViewModel.account.addBookmark(note, false)
                    }
                    saved = !saved
                }
            },
        ) {
            Icon(
                symbol = if (saved) MaterialSymbols.Bookmark else MaterialSymbols.BookmarkBorder,
                contentDescription = if (saved) "إزالة الحفظ" else "حفظ",
                tint = if (saved) BalashEmerald else Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(if (saved) "محفوظ" else "حفظ", color = Color.White, fontSize = 11.sp)
    }
}
