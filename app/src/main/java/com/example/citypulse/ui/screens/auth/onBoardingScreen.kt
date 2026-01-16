package com.example.citypulse.ui.screens.auth

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.citypulse.R
import kotlinx.coroutines.launch

private data class GuidePage(
    val title: String,
    val desc: String,
    val iconRes: Int
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onFinish: () -> Unit
) {
    val pages = listOf(
        GuidePage(
            title = "Welcome to CityPulse",
            desc = "Pantau kepuasan layanan publik lewat survey singkat dan mudah.",
            iconRes = R.drawable.satisfaction
        ),
        GuidePage(
            title = "Submit Survey",
            desc = "Beri rating 1–5 untuk layanan. Hasilnya masuk ke dashboard & trend.",
            iconRes = R.drawable.survey
        ),
        GuidePage(
            title = "Report Complaints",
            desc = "Laporkan masalah (jalan, sampah, transport, dll) dan pantau statusnya.",
            iconRes = R.drawable.complaint
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    // Monochrome tokens (anti “ungu” dari theme)
    val black = MaterialTheme.colorScheme.onSurface
    val white = MaterialTheme.colorScheme.surface
    val bg = MaterialTheme.colorScheme.background
    val softGray = black.copy(alpha = 0.06f)
    val textMuted = black.copy(alpha = 0.62f)

    // set icon order (3 icons) untuk rotasi kiri-tengah-kanan
    val iconPool = listOf(R.drawable.satisfaction, R.drawable.survey, R.drawable.complaint)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
        // sengaja TIDAK pakai statusBarsPadding() di root
    ) {
        // ===== Header: gambar login_header =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(bottomStart = 38.dp, bottomEnd = 38.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.login_header),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Scrim supaya teks kontras
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Header row aman dari status bar (ikon status bar tetap tampil)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CityPulse",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onSkip) {
                    Text(
                        "Skip",
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // ===== Big Card =====
        Card(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .padding(top = 240.dp) // ubah kalau mau lebih turun/naik
                .fillMaxWidth()
                .heightIn(min = 520.dp),
            shape = RoundedCornerShape(30.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(containerColor = white)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dots indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { i ->
                        val selected = i == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (selected) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) black
                                    else black.copy(alpha = 0.18f)
                                )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { idx ->
                    val p = pages[idx]

                    // Rotasi: cari posisi icon p.iconRes di pool lalu ambil kiri/kanan
                    val centerIndex = iconPool.indexOf(p.iconRes).coerceAtLeast(0)
                    val leftRes = iconPool[(centerIndex + 2) % 3]   // previous
                    val centerRes = iconPool[centerIndex]           // current page
                    val rightRes = iconPool[(centerIndex + 1) % 3]  // next

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Illustration area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(176.dp)
                                    .clip(CircleShape)
                                    .background(softGray)
                            )

                            StackCardDrawable(
                                modifier = Modifier
                                    .offset(x = (-70).dp, y = 10.dp)
                                    .graphicsLayer { rotationZ = -10f },
                                iconRes = leftRes,
                                black = black,
                                softGray = softGray,
                                cardBg = white
                            )
                            StackCardDrawable(
                                modifier = Modifier.offset(y = (-6).dp),
                                iconRes = centerRes,
                                black = black,
                                softGray = softGray,
                                cardBg = white
                            )
                            StackCardDrawable(
                                modifier = Modifier
                                    .offset(x = (70).dp, y = 10.dp)
                                    .graphicsLayer { rotationZ = 10f },
                                iconRes = rightRes,
                                black = black,
                                softGray = softGray,
                                cardBg = white
                            )

                            // Floating plus
                            Surface(
                                modifier = Modifier
                                    .size(56.dp)
                                    .align(Alignment.BottomCenter)
                                    .offset(y = 6.dp)
                                    .shadow(10.dp, CircleShape),
                                shape = CircleShape,
                                color = black
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        tint = white,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            p.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = black
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            p.desc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textMuted
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                val isLast = pagerState.currentPage == pages.lastIndex

                Button(
                    onClick = {
                        if (isLast) onFinish()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = softGray,
                        contentColor = black
                    )
                ) {
                    Surface(
                        shape = CircleShape,
                        color = black,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = white,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(if (isLast) "Get Started" else "Next", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StackCardDrawable(
    modifier: Modifier = Modifier,
    iconRes: Int,
    black: Color,
    softGray: Color,
    cardBg: Color
) {
    Surface(
        modifier = modifier
            .size(width = 100.dp, height = 114.dp)
            .shadow(10.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = cardBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(softGray),
                contentAlignment = Alignment.Center
            ) {
                // Pakai drawable (dan ditint hitam supaya tetap monochrome)
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(black)
                )
            }
        }
    }
}
