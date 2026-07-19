package com.rumeysa.kapis.feature.onboarding

// 3 onboardingin içinde olucak şeyler(resim, kalın yazı,ince yazı9
data class OnboardingPage(
    val imageRes: Int, // her resmin id si var o
    val title : String, // kalın fontla yazacağım cümle
    val description: String // ince fontla yazacağım cümle
)

