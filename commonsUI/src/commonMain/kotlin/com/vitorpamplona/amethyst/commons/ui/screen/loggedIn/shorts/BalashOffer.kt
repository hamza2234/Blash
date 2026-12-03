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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitorpamplona.amethyst.commons.icons.symbols.MaterialSymbols
import com.vitorpamplona.amethyst.commons.model.Note

internal val BalashEmerald = Color(0xFF00C896)
internal val BalashEmeraldSoft = Color(0x3300C896)
internal val BalashDeep = Color(0xFF07110E)
internal val BalashAmber = Color(0xFFFFB020)
internal val BalashMuted = Color(0xB3FFFFFF)

@Composable
internal fun BalashOfferCard(
    offer: BalashOffer,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xF20B0F0E), Color(0xE6062A22))))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape).background(BalashEmeraldSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(offer.shop.take(1), color = BalashEmerald, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(offer.shop, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (offer.freeDelivery) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "توصيل مجاني",
                        color = BalashEmerald,
                        fontSize = 10.sp,
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BalashEmeraldSoft)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${offer.price} ر.س", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "${offer.oldPrice}",
                    color = BalashMuted,
                    fontSize = 12.sp,
                    textDecoration = TextDecoration.LineThrough,
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "-${offer.discount}%",
                    color = BalashDeep,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(BalashAmber)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                symbol = MaterialSymbols.QrCode2,
                contentDescription = "باركود العرض",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
internal fun BalashOfferSheet(
    offer: BalashOffer,
    onDismiss: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color(0xFF0B0F0E))
                .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(BalashEmeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(offer.shop.take(1), color = BalashEmerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(offer.shop, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("عرض خاص لفترة محدودة", color = BalashMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "-${offer.discount}%",
                color = BalashDeep,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(BalashAmber)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${offer.price} ر.س", color = Color.White, fontWeight = FontWeight.Black, fontSize = 30.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${offer.oldPrice} ر.س",
                color = BalashMuted,
                fontSize = 14.sp,
                textDecoration = TextDecoration.LineThrough,
            )
        }
        Spacer(Modifier.height(16.dp))
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BalashBarcode(code = offer.code, modifier = Modifier.fillMaxWidth().height(70.dp))
            Spacer(Modifier.height(10.dp))
            Text(
                text = offer.code,
                color = Color(0xFF0B0F0E),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(6.dp),
            ) {
                BalashQr(seed = offer.code.hashCode(), modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("امسح الباركود عند الكاشير", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("أو استخدم رمز العرض أعلاه", color = BalashMuted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BalashEmerald, contentColor = BalashDeep),
        ) {
            Text("تم", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun BalashBarcode(
    code: String,
    modifier: Modifier = Modifier,
) {
    val bars =
        remember(code) {
            val seed = code.fold(0) { acc, c -> acc * 31 + c.code }
            List(72) { i -> ((seed shr (i % 16)) + i * 7) % 5 != 0 }
        }
    Canvas(modifier) {
        val step = size.width / bars.size
        bars.forEachIndexed { i, on ->
            if (on) {
                drawRect(
                    color = Color(0xFF0B0F0E),
                    topLeft = Offset(i * step, 0f),
                    size = Size(step * 0.62f, size.height),
                )
            }
        }
    }
}

@Composable
private fun BalashQr(
    seed: Int,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val n = 21
        val cell = size.minDimension / n
        for (y in 0 until n) {
            for (x in 0 until n) {
                val inFinder = (x < 7 && y < 7) || (x >= n - 7 && y < 7) || (x < 7 && y >= n - 7)
                val on =
                    if (inFinder) {
                        val fx = x % 7
                        val fy = y % 7
                        fx == 0 || fx == 6 || fy == 0 || fy == 6 || (fx in 2..4 && fy in 2..4)
                    } else {
                        ((seed * 31 + x * 17 + y * 13) and 7) < 3
                    }
                if (on) {
                    drawRect(
                        color = Color(0xFF0B0F0E),
                        topLeft = Offset(x * cell, y * cell),
                        size = Size(cell, cell),
                    )
                }
            }
        }
    }
}

internal data class BalashOffer(
    val shop: String,
    val price: Int,
    val oldPrice: Int,
    val discount: Int,
    val code: String,
    val freeDelivery: Boolean,
)

internal fun offerFor(note: Note): BalashOffer {
    val hash = note.idHex.fold(0) { acc, c -> acc * 31 + c.code } and 0x7fffffff
    val discount = 15 + hash % 46
    val price = 49 + (hash / 7) % 900
    val oldPrice = (price * 100 / (100 - discount)).coerceAtLeast(price + 10)
    val shops = listOf("نون", "أمازون", "جرير", "إكسترا", "شي إن", "علي إكسبرس")
    val code = "BLSH-" + (1000 + hash % 9000) + "-" + (1000 + (hash / 13) % 9000)
    return BalashOffer(
        shop = shops[hash % shops.size],
        price = price,
        oldPrice = oldPrice,
        discount = discount,
        code = code,
        freeDelivery = hash % 3 != 0,
    )
}
