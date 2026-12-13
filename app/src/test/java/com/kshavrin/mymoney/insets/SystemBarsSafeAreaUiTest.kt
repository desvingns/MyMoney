package com.kshavrin.mymoney.insets

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.kshavrin.mymoney.core.ui.theme.MyMoneyTheme
import com.kshavrin.mymoney.feature.dashboard.DashboardContent
import com.kshavrin.mymoney.feature.dashboard.DashboardState
import com.kshavrin.mymoney.feature.dashboard.components.DashboardDrawerOverlay
import com.kshavrin.mymoney.feature.dashboard.components.DrawerSide
import com.kshavrin.mymoney.feature.dictionaries.accounts.AccountEditContent
import com.kshavrin.mymoney.feature.dictionaries.accounts.AccountEditState
import com.kshavrin.mymoney.feature.settings.root.SettingsRootContent
import com.kshavrin.mymoney.feature.settings.root.SettingsState
import com.kshavrin.mymoney.feature.support.SupportContent
import com.kshavrin.mymoney.feature.support.SupportState
import com.kshavrin.mymoney.feature.transactionslist.list.TransactionsListContent
import com.kshavrin.mymoney.feature.transactionslist.list.TransactionsListUiState
import com.kshavrin.mymoney.feature.transactionslist.search.SearchContent
import com.kshavrin.mymoney.feature.transactionslist.search.SearchState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.kshavrin.mymoney.feature.dashboard.R as DashboardR
import com.kshavrin.mymoney.feature.dictionaries.R as DictionariesR
import com.kshavrin.mymoney.feature.settings.R as SettingsR
import com.kshavrin.mymoney.feature.support.R as SupportR
import com.kshavrin.mymoney.feature.transactionslist.R as TransactionsListR

/**
 * Every screen's key controls must stay inside the window minus the system bars and the cutout,
 * whichever side the 3-button navigation bar is on.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h914dp-xxhdpi", application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SystemBarsSafeAreaUiTest(
    private val bars: FakeSystemBars,
) {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun dashboardTopBarAndActionButtonsStayClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                DashboardContent(state = DashboardState(isLoading = false), onEvent = {})
            }
        }

        listOf(
            DashboardR.string.dashboard_menu,
            DashboardR.string.dashboard_overflow_menu,
            DashboardR.string.fab_expense_content_description,
            DashboardR.string.fab_transfer_content_description,
            DashboardR.string.fab_income_content_description,
        ).forEach { description ->
            rule
                .onNodeWithContentDescription(text(description))
                .assertInsideSafeArea(rule, bars, text(description))
        }
    }

    @Test
    fun dashboardDrawersStayClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                Box(Modifier.fillMaxSize()) {
                    DashboardDrawerOverlay(open = true, side = DrawerSide.Left, onDismiss = {}) {
                        Box(Modifier.fillMaxSize().testTag(LEFT_DRAWER_TAG))
                    }
                    DashboardDrawerOverlay(open = true, side = DrawerSide.Right, onDismiss = {}) {
                        Box(Modifier.fillMaxSize().testTag(RIGHT_DRAWER_TAG))
                    }
                }
            }
        }

        rule.onNodeWithTag(LEFT_DRAWER_TAG).assertInsideSafeArea(rule, bars, "left drawer")
        rule.onNodeWithTag(RIGHT_DRAWER_TAG).assertInsideSafeArea(rule, bars, "right drawer")
    }

    @Test
    fun formBottomBarSaveButtonStaysClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                AccountEditContent(state = AccountEditState(), onEvent = {})
            }
        }

        rule
            .onNodeWithContentDescription(text(DictionariesR.string.dictionaries_back))
            .assertInsideSafeArea(rule, bars, "back")
        rule
            .onNodeWithText(text(DictionariesR.string.dictionaries_save))
            .assertInsideSafeArea(rule, bars, "save")
    }

    @Test
    fun settingsTopAppBarStaysClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                SettingsRootContent(
                    state = SettingsState(),
                    onEvent = {},
                    onOpenTheme = {},
                    onOpenChartSettings = {},
                    onOpenLanguage = {},
                    onOpenBackup = {},
                    onOpenAbout = {},
                    onOpenLicences = {},
                    onBack = {},
                )
            }
        }

        rule
            .onNodeWithContentDescription(text(SettingsR.string.settings_back))
            .assertInsideSafeArea(rule, bars, "back")
    }

    @Test
    fun transactionsListTopAppBarStaysClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                TransactionsListContent(
                    state = TransactionsListUiState(),
                    onEvent = {},
                    onSearch = {},
                    onBack = {},
                )
            }
        }

        listOf(
            TransactionsListR.string.transactions_list_back,
            TransactionsListR.string.transactions_list_search,
        ).forEach { description ->
            rule
                .onNodeWithContentDescription(text(description))
                .assertInsideSafeArea(rule, bars, text(description))
        }
    }

    @Test
    fun searchTopBarStaysClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                SearchContent(
                    state = SearchState(),
                    snackbarHostState = remember { SnackbarHostState() },
                    onEvent = {},
                    onLaunchVoice = {},
                    voiceSearchAvailable = false,
                )
            }
        }

        rule
            .onNodeWithContentDescription(text(TransactionsListR.string.transactions_list_back))
            .assertInsideSafeArea(rule, bars, "back")
    }

    @Test
    fun supportBackButtonAndLastSectionStayClearOfSystemBars() {
        rule.setContentUnderSystemBars(bars) {
            MyMoneyTheme {
                SupportContent(
                    state = SupportState(),
                    onEvent = {},
                    plusSlot = {
                        Box(Modifier.fillMaxWidth().height(48.dp).testTag(SUPPORT_LAST_SECTION_TAG))
                    },
                )
            }
        }

        rule
            .onNodeWithContentDescription(text(SupportR.string.support_back))
            .assertInsideSafeArea(rule, bars, "back")
        rule
            .onNodeWithTag(SUPPORT_LAST_SECTION_TAG)
            .performScrollTo()
            .assertInsideSafeArea(rule, bars, "last section")
    }

    private fun text(resourceId: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(resourceId)

    companion object {
        private const val LEFT_DRAWER_TAG = "safe_area_left_drawer"
        private const val RIGHT_DRAWER_TAG = "safe_area_right_drawer"
        private const val SUPPORT_LAST_SECTION_TAG = "safe_area_support_last_section"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun bars(): List<Array<Any>> = FakeSystemBars.entries.map { arrayOf(it) }
    }
}
