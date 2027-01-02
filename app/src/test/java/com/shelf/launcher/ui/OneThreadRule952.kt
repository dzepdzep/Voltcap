package com.shelf.launcher.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher

/**
 * 952 (D1036, D1053): createComposeRule() whose effects stay on the test's thread. The plain one runs them "unconfined": work that comes back
 * from a background thread (a picture read there) goes on THERE, tells Compose about changes from there, and now and then left the
 * test's drawing loop standing for good (4 of 100 in Stuck952RoboTest; red checks of 842's and 909's tests). The app itself always goes back to the main thread.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
internal fun oneThreadComposeRule(): ComposeContentTestRule = createComposeRule(StandardTestDispatcher())
