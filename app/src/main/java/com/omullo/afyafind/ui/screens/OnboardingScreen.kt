package com.omullo.afyafind.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.omullo.afyafind.R
import com.omullo.afyafind.data.preferences.AppPreferences
import com.omullo.afyafind.navigation.Screen
import com.omullo.afyafind.ui.theme.PrimaryLight
import com.omullo.afyafind.ui.theme.AccentLight
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val prefs = remember { AppPreferences(navController.context) }
    val pagerState = rememberPagerState(pageCount = { 3 })

    val slides = listOf(
        OnboardingSlide(
            R.string.onboarding_title_1,
            R.string.onboarding_subtitle_1,
            R.drawable.ic_logo // Replace with illustrations if available
        ),
        OnboardingSlide(
            R.string.onboarding_title_2,
            R.string.onboarding_subtitle_2,
            R.drawable.ic_logo
        ),
        OnboardingSlide(
            R.string.onboarding_title_3,
            R.string.onboarding_subtitle_3,
            R.drawable.ic_logo
        )
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingSlideContent(slides[page], pagerState.currentPage == page)
            }

            // Bottom Navigation with Premium Polish
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skip Button (Fades on last page)
                AnimatedVisibility(
                    visible = pagerState.currentPage < 2,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    TextButton(onClick = {
                        scope.launch {
                            prefs.setOnboardingComplete(true)
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    }) {
                        Text(
                            stringResource(R.string.onboarding_skip),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Modern Indicators
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { index ->
                        val width by animateDpAsState(
                            targetValue = if (pagerState.currentPage == index) 24.dp else 8.dp,
                            label = ""
                        )
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == index)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                )
                        )
                    }
                }

                // Action Button
                Button(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            scope.launch {
                                prefs.setOnboardingComplete(true)
                                navController.navigate(Screen.Auth.route) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pagerState.currentPage == 2) Color(0xFF27AE60) else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        if (pagerState.currentPage == 2)
                            stringResource(R.string.onboarding_get_started)
                        else
                            stringResource(R.string.onboarding_next),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

data class OnboardingSlide(
    val titleRes: Int,
    val subtitleRes: Int,
    val imageRes: Int
)

@Composable
fun OnboardingSlideContent(slide: OnboardingSlide, isSelected: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // High-Polish Gradient Illustration Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = 48.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(PrimaryLight.copy(alpha = 0.15f), Color.Transparent),
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = slide.imageRes),
                contentDescription = null,
                modifier = Modifier.size(160.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = stringResource(slide.titleRes),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(slide.subtitleRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}
