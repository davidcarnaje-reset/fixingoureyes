package com.davidjosh.fixingoureyes

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private lateinit var viewModel: MainViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val application = mock<Application>()
        whenever(application.applicationContext).thenReturn(application)
        viewModel = MainViewModel(application)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_isCorrect() {
        assertTrue(viewModel.showSplash)
        assertEquals("dashboard", viewModel.currentScreen)
        assertFalse(viewModel.isAppLocked)
    }

    @Test
    fun onSplashFinished_updatesState() {
        viewModel.onSplashFinished()
        assertFalse(viewModel.showSplash)
    }

    @Test
    fun navigateTo_updatesCurrentScreen() {
        viewModel.navigateTo("create_groupment")
        assertEquals("create_groupment", viewModel.currentScreen)
        
        viewModel.navigateTo("dashboard")
        assertEquals("dashboard", viewModel.currentScreen)
    }

    @Test
    fun setLocked_updatesLockState() {
        viewModel.setLocked(true)
        assertTrue(viewModel.isAppLocked)
        
        viewModel.setLocked(false)
        assertFalse(viewModel.isAppLocked)
    }
}
