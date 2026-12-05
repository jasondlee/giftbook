@file:OptIn(
    com.github.takahirom.roborazzi.ExperimentalRoborazziApi::class,
    com.github.takahirom.roborazzi.InternalRoborazziApi::class,
)

package com.steeplesoft.giftbook.screenshot

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.github.takahirom.roborazzi.RoborazziComposeOptions
import com.github.takahirom.roborazzi.RoborazziComposePreviewTestCategory
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.composeTestRule
import com.github.takahirom.roborazzi.previewDevice
import org.junit.Rule
import org.junit.Test
import org.junit.experimental.categories.Category
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import sergio.sastre.composable.preview.scanner.android.AndroidComposablePreviewScanner
import sergio.sastre.composable.preview.scanner.android.AndroidPreviewInfo
import sergio.sastre.composable.preview.scanner.core.preview.ComposablePreview
import sergio.sastre.composable.preview.scanner.core.preview.getAnnotation
import java.util.Locale

/** Renders only explicitly tagged previews as upload-ready store screenshot PNGs. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = android.app.Application::class, manifest = Config.NONE, sdk = [34])
class StoreScreenshotGeneratorTest(
    private val preview: ComposablePreview<AndroidPreviewInfo>,
) {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    /** Captures the selected preview at its declared storefront resolution. */
    @Category(RoborazziComposePreviewTestCategory::class)
    @Test
    fun render() {
        val annotation = requireNotNull(preview.getAnnotation<StoreScreenshot>())
        Locale.setDefault(Locale.forLanguageTag(annotation.locale))

        val name = buildString {
            if (annotation.tag.isNotBlank()) {
                append(annotation.tag)
                append('_')
            }
            append(preview.methodName)
        }
        val filePath =
            "../distribution/store_screenshots/${annotation.locale}/${annotation.device.name.lowercase()}/$name.png"

        @Suppress("UNCHECKED_CAST")
        val ruleForOptions =
            composeRule as AndroidComposeTestRule<ActivityScenarioRule<out ComponentActivity>, *>
        val composeOptions = RoborazziComposeOptions {
            composeTestRule(ruleForOptions)
            previewDevice(
                "spec:width=${annotation.device.widthPx}px," +
                    "height=${annotation.device.heightPx}px," +
                    "dpi=${annotation.device.dpi}",
            )
        }

        preview.captureRoboImage(
            filePath = filePath,
            roborazziComposeOptions = composeOptions,
        )
    }

    companion object {
        private const val PACKAGE_ROOT = "com.steeplesoft.giftbook"
        private const val GENERATE_FLAG = "generateStoreScreenshots"

        /** Finds tagged previews only when the explicit generation property is enabled. */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun previews(): List<ComposablePreview<AndroidPreviewInfo>> {
            if (System.getProperty(GENERATE_FLAG) != "true") return emptyList()

            return AndroidComposablePreviewScanner()
                .scanPackageTrees(PACKAGE_ROOT)
                .includePrivatePreviews()
                .includeAnnotationInfoForAllOf(StoreScreenshot::class.java)
                .getPreviews()
                .filter { it.getAnnotation<StoreScreenshot>() != null }
        }
    }
}
