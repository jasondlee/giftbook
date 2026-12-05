package com.steeplesoft.giftbook.screenshot

/** Marks a Compose preview for store capture so the generator can skip unrelated previews. */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class StoreScreenshot(
    val device: StoreDevice = StoreDevice.IPHONE_6_9,
    val locale: String = "en",
    val tag: String = "",
)

/** Defines store capture dimensions and density so previews render at target-device scale. */
enum class StoreDevice(
    val widthPx: Int,
    val heightPx: Int,
    val dpi: Int,
) {
    IPHONE_6_9(widthPx = 1320, heightPx = 2868, dpi = 460),
    PIXEL_PHONE(widthPx = 1080, heightPx = 1920, dpi = 480),
}
