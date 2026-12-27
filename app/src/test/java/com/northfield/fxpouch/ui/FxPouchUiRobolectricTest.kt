package com.northfield.fxpouch.ui

import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import com.northfield.fxpouch.MainActivity
import com.northfield.fxpouch.data.local.ThemePreference
import com.northfield.fxpouch.domain.model.DccEvaluation
import com.northfield.fxpouch.ui.components.DccMarkupDialCanvas
import com.northfield.fxpouch.ui.theme.FxPouchTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h915dp")
class FxPouchUiRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartEmptyState_createTripAndLogExpenseFlow_updatesDeckAndLedger() {
        composeRule.onNodeWithTag("card_empty_onboarding").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_empty_create_trip").performClick()

        composeRule.onNodeWithTag("input_trip_name").performTextReplacement("Osaka Ramen Tour")
        composeRule.onNodeWithTag("input_trip_budget").performTextReplacement("50000")
        composeRule.onNodeWithTag("btn_save_trip")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("card_active_envelope").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_active_envelope").assertIsDisplayed()
        composeRule.onNodeWithTag("card_runway_telemetry").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_envelope_log_expense").performScrollTo().performClick()
        composeRule.onNodeWithTag("input_expense_amount").performTextReplacement("2500")
        composeRule.onNodeWithTag("input_expense_merchant").performTextReplacement("Kuromon Market")
        composeRule.onNodeWithTag("btn_save_expense")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("btn_save_expense").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("list_deck").performScrollToNode(hasTestTag("item_expense_0"))
        composeRule.onNodeWithTag("item_expense_0").assertIsDisplayed()
    }

    @Test
    fun dccTab_displaysLiveDialAndAirportTrapPreset() {
        composeRule.onNodeWithTag("tab_dcc").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("card_dcc_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_dcc_sample_trap").performClick()
        composeRule.onNodeWithTag("text_dcc_verdict").assertIsDisplayed()
    }

    @Test
    fun darkTheme_and_150FontScale_renderDialWithoutCrash() {
        composeRule.activity.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = currentDensity.density, fontScale = 1.5f),
            ) {
                FxPouchTheme(themePreference = ThemePreference.DARK) {
                    DccMarkupDialCanvas(
                        evaluation = DccEvaluation(
                            localBillAmount = 15240.0,
                            midMarketLocalPerHome = 152.4,
                            dccOfferedHomeAmount = 109.5,
                            cardFxFeePercent = 0.0,
                            trueMidMarketHome = 100.0,
                            cardWithBankFeeHome = 100.0,
                            dccMarkupPercent = 9.5,
                            dccHiddenCostHome = 9.5,
                            shouldPayLocal = true,
                        ),
                        homeCurrency = "USD",
                        localCurrency = "JPY",
                    )
                }
            }
        }
        composeRule.onNodeWithTag("card_dcc_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("text_dcc_markup_pct").assertIsDisplayed()
    }
}
