package com.rumeysa.kapis.core.navigation

import kotlinx.serialization.Serializable


@Serializable
object Splash

@Serializable
object Onboarding

@Serializable
object Login

@Serializable
object Register



@Serializable
object Home

@Serializable
object Profile


@Serializable
object CreateEvent


@Serializable
data class JoinEvent(val eventId: String)

@Serializable
data class RoomRoute(val eventId: String)

@Serializable
data class AnswersRoute(val eventId: String)