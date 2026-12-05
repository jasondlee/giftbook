package com.steeplesoft.giftbook.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.steeplesoft.camper.components.AsyncLoad
import com.steeplesoft.camper.components.ComboBox
import com.steeplesoft.camper.components.Status
import com.steeplesoft.giftbook.NavigationConfig
import com.steeplesoft.giftbook.model.Occasion
import com.steeplesoft.giftbook.model.OccasionProgress
import com.steeplesoft.giftbook.model.Recipient
import com.steeplesoft.giftbook.screenshot.StoreDevice
import com.steeplesoft.giftbook.screenshot.StoreScreenshot
import com.steeplesoft.giftbook.theme.AppTheme
import com.steeplesoft.giftbook.theme.Spacing
import com.steeplesoft.giftbook.theme.Typography
import com.steeplesoft.giftbook.ui.general.OccasionProgressRow
import com.steeplesoft.giftbook.ui.root.GiftBookScaffold
import kotlinx.datetime.LocalDate
import org.koin.compose.koinInject

/** Connects the home UI to its Decompose component and app navigation. */
@Composable
fun Home(
    component: HomeComponent,
    modifier: Modifier = Modifier,
) {
    val status by component.requestStatus.subscribeAsState()
    val occasions by component.occasions.subscribeAsState()
    val occasionProgress by component.occasionProgress.subscribeAsState()
    val selectedOccasion by component.selectedOccasion.subscribeAsState()
    val nav: StackNavigation<NavigationConfig> = koinInject()

    HomeContent(
        status = status,
        occasions = occasions,
        selectedOccasion = selectedOccasion.value,
        occasionProgress = occasionProgress,
        onOccasionChange = { occasion -> occasion?.let(component::onOccasionChange) },
        onRecipientClick = { progress ->
            nav.bringToFront(
                NavigationConfig.ViewOccasionRecipient(progress.recipient.id, progress.occasionId),
            )
        },
        modifier = modifier,
    )
}

/** Renders home state without requiring navigation, dependency injection, or database access. */
@Composable
fun HomeContent(
    status: Status,
    occasions: List<Occasion>,
    selectedOccasion: Occasion?,
    occasionProgress: List<OccasionProgress>,
    onOccasionChange: (Occasion?) -> Unit,
    onRecipientClick: (OccasionProgress) -> Unit,
    modifier: Modifier = Modifier,
) {
    AsyncLoad(status) {
        Column(modifier = modifier.fillMaxWidth()) {
            ComboBox(
                label = "Current Occasion",
                selected = selectedOccasion,
                onChange = onOccasionChange,
                items = occasions,
                itemLabel = { item -> item?.name ?: "--" },
            )

            LazyColumn(modifier = Modifier.testTag("recipientList")) {
                items(occasionProgress, key = { "${it.occasionId}:${it.recipient.id}" }) { progress ->
                    ElevatedCard(
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = Spacing.listItemBottomPadding),
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(Spacing.cardPadding)
                                .clickable { onRecipientClick(progress) },
                        ) {
                            Text(progress.recipient.name, fontSize = Typography.secondaryTextSize)
                            OccasionProgressRow(
                                targetCount = progress.targetCount,
                                actualCount = progress.actualCount,
                                targetCost = progress.targetCost,
                                actualCost = progress.actualCost,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Captures the shared home screen in its real app scaffold with stable preview data. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeStorePreview() {
    val occasion = Occasion(
        id = 1,
        name = "Christmas",
        eventDate = LocalDate(2027, 12, 25),
    )
    val progress = listOf(
        OccasionProgress(
            recipient = Recipient(id = 1, name = "Alex Morgan"),
            occasionId = occasion.id,
            targetCount = 3,
            actualCount = 1,
            targetCost = 150,
            actualCost = 45,
        ),
        OccasionProgress(
            recipient = Recipient(id = 2, name = "Jamie Lee"),
            occasionId = occasion.id,
            targetCount = 2,
            actualCount = 0,
            targetCost = 100,
            actualCost = 0,
        ),
    )

    AppTheme {
        GiftBookScaffold(
            selectedRoute = NavigationConfig.Home(),
            onBack = {},
            onNavigate = {},
            onAddOccasion = {},
            onAddRecipient = {},
            onAddIdea = {},
            onAddPurchase = {},
        ) { padding ->
            HomeContent(
                status = Status.SUCCESS,
                occasions = listOf(occasion),
                selectedOccasion = occasion,
                occasionProgress = progress,
                onOccasionChange = {},
                onRecipientClick = {},
                modifier = Modifier.padding(padding).padding(10.dp),
            )
        }
    }
}

/** Provides the GiftBook home screen at the current large iPhone store resolution. */
@Preview
@Composable
@StoreScreenshot(device = StoreDevice.IPHONE_6_9, tag = "01-home")
private fun HomeStoreScreenshotIphone() {
    HomeStorePreview()
}

/** Provides the GiftBook home screen at the Google Play phone store resolution. */
@Preview
@Composable
@StoreScreenshot(device = StoreDevice.PIXEL_PHONE, tag = "01-home")
private fun HomeStoreScreenshotAndroid() {
    HomeStorePreview()
}
