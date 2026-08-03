package com.rumeysa.kapis.feature.onboarding

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import com.rumeysa.kapis.R
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val onboardingPages = listOf(
        OnboardingPage(
            imageRes = R.drawable.onboarding_1,
            title = "Herkesin müsaitliğini tek tek sormaya son!",
            description = "Takviminizi eşitleyin, ortak zamanı saniyeler içinde bulalım."
        ),
        OnboardingPage(
            imageRes = R.drawable.onboarding_2,
            title = "Nereye gideceğinize yapay zeka karar versin",
            description = "Kararsız kalmaya son, en iyi mekanı biz bulalım."
        ),
        OnboardingPage(
            imageRes = R.drawable.onboarding_3,
            title = "Gruba özel mekan önerisi ve gerekçesi",
            description = "AI, grubun tercihlerine göre en mantıklı yerleri açıklar."
        )
    )

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { onboardingPages.size })
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            OnBoardItem(onboardingPages[page])
        }

        Column(
            modifier = Modifier.padding(
                top = 10.dp,
                end = 32.dp,
                start = 32.dp,
                bottom = 32.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(onboardingPages.size) { index ->
                    val isActive = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isActive) MaterialTheme.colorScheme.primary else Color.LightGray)
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < onboardingPages.size - 1) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        viewModel.completeOnboarding(onFinished)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (pagerState.currentPage == onboardingPages.size - 1) "Hemen Başla" else "Devam",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                )
            }


            if (pagerState.currentPage != onboardingPages.size - 1) {
                Text(
                    text = "Atla",
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clickable {
                            viewModel.completeOnboarding(onFinished)
                        },
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                    )
                )
            }
        }
    }
}

@Composable
fun OnBoardItem(page: OnboardingPage) {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = page.imageRes),
            contentDescription = page.title,
            modifier = Modifier.height(350.dp).width(350.dp).padding(bottom = 20.dp)
        )
        Text(
            text = page.title,
            style = TextStyle(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
        )
        Text(
            text = page.description,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.W400,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "KAPİŞ Onboarding Preview")
@Composable
fun OnboardingScreenPreview() {
    KapisUygulamaTheme {
        OnboardingScreen(
            onFinished = { }
        )
    }
}