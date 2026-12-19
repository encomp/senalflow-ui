package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.Modifier
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class ScreenshotTest {

    @Test
    fun sfButton_light() = capture("sfButton_light") {
        SfTheme(darkTheme = false) { OnBackground { SfButton("Play", {}) } }
    }

    @Test
    fun sfButton_dark() = capture("sfButton_dark") {
        SfTheme(darkTheme = true) { OnBackground { SfButton("Play", {}) } }
    }

    @Test
    fun sfButton_disabled() = capture("sfButton_disabled") {
        SfTheme(darkTheme = false) { OnBackground { SfButton("Play", {}, enabled = false) } }
    }

    @Test fun sfText_light() = capture("sfText_light") { SfTheme(false) { OnBackground { TextSample() } } }
    @Test fun sfText_dark() = capture("sfText_dark") { SfTheme(true) { OnBackground { TextSample() } } }

    @Test fun sfTextField_light() = capture("sfTextField_light") { SfTheme(false) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone") } } }
    @Test fun sfTextField_dark() = capture("sfTextField_dark") { SfTheme(true) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone") } } }
    @Test fun sfTextField_error() = capture("sfTextField_error") {
        SfTheme(false) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone", error = "That code doesn't match.") } }
    }
    @Test fun sfTextField_error_dark() = capture("sfTextField_error_dark") {
        SfTheme(true) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone", error = "That code doesn't match.") } }
    }

    @Test fun sfTextField_mono_light() = capture("sfTextField_mono_light") { SfTheme(false) { OnBackground { MonoFieldSample() } } }
    @Test fun sfTextField_mono_dark() = capture("sfTextField_mono_dark") { SfTheme(true) { OnBackground { MonoFieldSample() } } }

    @Test fun sfListItem_light() = capture("sfListItem_light") { SfTheme(false) { OnBackground { ListSample() } } }
    @Test fun sfListItem_dark() = capture("sfListItem_dark") { SfTheme(true) { OnBackground { ListSample() } } }

    @Test fun sfStatusDot_light() = capture("sfStatusDot_light") { SfTheme(false) { OnBackground { SfStatusDot(true, contentDescription = "Online") } } }
    @Test fun sfStatusDot_dark() = capture("sfStatusDot_dark") { SfTheme(true) { OnBackground { SfStatusDot(true, contentDescription = "Online") } } }
    @Test fun sfStatusDot_offline() = capture("sfStatusDot_offline") { SfTheme(false) { OnBackground { SfStatusDot(false, contentDescription = "Offline") } } }

    @Test fun sfScreen_light() = capture("sfScreen_light") { SfTheme(false) { SfScreen(Modifier.size(200.dp, 120.dp)) { SfText("Screen") } } }
    @Test fun sfScreen_dark() = capture("sfScreen_dark") { SfTheme(true) { SfScreen(Modifier.size(200.dp, 120.dp)) { SfText("Screen") } } }

    @Test
    @Config(qualifiers = "w411dp-h800dp-xxhdpi") // all four rows are taller than the default window at 200 % font
    fun sfListItem_fontScale2() = capture("sfListItem_fontScale2") { SfTheme(false) { OnBackground { Scaled { ListSample() } } } }
    @Test fun sfText_fontScale2() = capture("sfText_fontScale2") { SfTheme(false) { OnBackground { Scaled { TextSample() } } } }
    @Test fun sfTextField_fontScale2() = capture("sfTextField_fontScale2") {
        SfTheme(false) { OnBackground { Scaled { SfTextField("K7QPM", {}, "Code from your phone", error = "That code doesn't match.") } } }
    }

    @Test fun sfButtonVariants_light() = capture("sfButtonVariants_light") { SfTheme(false) { OnBackground { ButtonSample() } } }
    @Test fun sfButtonVariants_dark() = capture("sfButtonVariants_dark") { SfTheme(true) { OnBackground { ButtonSample() } } }

    @Test fun sfIconButton_light() = capture("sfIconButton_light") { SfTheme(false) { OnBackground { IconSample() } } }
    @Test fun sfIconButton_dark() = capture("sfIconButton_dark") { SfTheme(true) { OnBackground { IconSample() } } }

    @Test fun sfCard_light() = capture("sfCard_light") { SfTheme(false) { OnBackground { CardSample() } } }
    @Test fun sfCard_dark() = capture("sfCard_dark") { SfTheme(true) { OnBackground { CardSample() } } }

    @Test fun sfChip_light() = capture("sfChip_light") { SfTheme(false) { OnBackground { ChipSample() } } }
    @Test fun sfChip_dark() = capture("sfChip_dark") { SfTheme(true) { OnBackground { ChipSample() } } }

    @Test fun sfDialog_light() = capture("sfDialog_light") { SfTheme(false) { OnBackground { DialogSample() } } }
    @Test fun sfDialog_dark() = capture("sfDialog_dark") { SfTheme(true) { OnBackground { DialogSample() } } }

    // Three full-size buttons need more than Robolectric's default 470 dp of height.
    @Test @Config(qualifiers = "w320dp-h720dp-xxhdpi") fun sfPlayButton_light() = capture("sfPlayButton_light") { SfTheme(false) { OnBackground { PlaySample() } } }
    @Test @Config(qualifiers = "w320dp-h720dp-xxhdpi") fun sfPlayButton_dark() = capture("sfPlayButton_dark") { SfTheme(true) { OnBackground { PlaySample() } } }

    @Test fun sfPlayButton_progress_light() = capture("sfPlayButton_progress_light") { SfTheme(false) { OnBackground { ProgressSample() } } }
    @Test fun sfPlayButton_progress_dark() = capture("sfPlayButton_progress_dark") { SfTheme(true) { OnBackground { ProgressSample() } } }
    @Test fun sfPlayButton_small_light() = capture("sfPlayButton_small_light") { SfTheme(false) { OnBackground { SmallPlaySample() } } }
    @Test fun sfPlayButton_small_dark() = capture("sfPlayButton_small_dark") { SfTheme(true) { OnBackground { SmallPlaySample() } } }

    @Test fun sfLevelBars_active_light() = capture("sfLevelBars_active_light") { SfTheme(false) { OnBackground { SfLevelBars(active = true) } } }
    @Test fun sfLevelBars_active_dark() = capture("sfLevelBars_active_dark") { SfTheme(true) { OnBackground { SfLevelBars(active = true) } } }
    @Test fun sfLevelBars_still_light() = capture("sfLevelBars_still_light") { SfTheme(false) { OnBackground { SfLevelBars(active = true, still = true) } } }
    @Test fun sfLevelBars_still_dark() = capture("sfLevelBars_still_dark") { SfTheme(true) { OnBackground { SfLevelBars(active = true, still = true) } } }
    @Test fun sfLevelBars_inactive_light() = capture("sfLevelBars_inactive_light") { SfTheme(false) { OnBackground { SfLevelBars(active = false) } } }
    @Test fun sfLevelBars_inactive_dark() = capture("sfLevelBars_inactive_dark") { SfTheme(true) { OnBackground { SfLevelBars(active = false) } } }

    @Test fun sfMediaTile_badge_light() = capture("sfMediaTile_badge_light") { SfTheme(false) { OnBackground { TileSample() } } }
    @Test fun sfMediaTile_badge_dark() = capture("sfMediaTile_badge_dark") { SfTheme(true) { OnBackground { TileSample() } } }

    @Test fun sfMediaTile_fontScale2() = capture("sfMediaTile_fontScale2") { SfTheme(false) { OnBackground { Scaled { TileSample() } } } }

    @Test fun sfCheckRow_checked_light() = capture("sfCheckRow_checked_light") { SfTheme(false) { OnBackground { CheckSample(checked = true) } } }
    @Test fun sfCheckRow_checked_dark() = capture("sfCheckRow_checked_dark") { SfTheme(true) { OnBackground { CheckSample(checked = true) } } }
    @Test fun sfCheckRow_unchecked_light() = capture("sfCheckRow_unchecked_light") { SfTheme(false) { OnBackground { CheckSample(checked = false) } } }
    @Test fun sfCheckRow_unchecked_dark() = capture("sfCheckRow_unchecked_dark") { SfTheme(true) { OnBackground { CheckSample(checked = false) } } }
    @Test fun sfCheckRow_disabled_light() = capture("sfCheckRow_disabled_light") { SfTheme(false) { OnBackground { CheckSample(checked = false, selectable = false) } } }
    @Test fun sfCheckRow_disabled_dark() = capture("sfCheckRow_disabled_dark") { SfTheme(true) { OnBackground { CheckSample(checked = false, selectable = false) } } }

    @Test fun sfStepRow_active_light() = capture("sfStepRow_active_light") { SfTheme(false) { OnBackground { StepSample(SfStepState.Active) } } }
    @Test fun sfStepRow_active_dark() = capture("sfStepRow_active_dark") { SfTheme(true) { OnBackground { StepSample(SfStepState.Active) } } }
    @Test fun sfStepRow_done_light() = capture("sfStepRow_done_light") { SfTheme(false) { OnBackground { StepSample(SfStepState.Done) } } }
    @Test fun sfStepRow_done_dark() = capture("sfStepRow_done_dark") { SfTheme(true) { OnBackground { StepSample(SfStepState.Done) } } }
    @Test fun sfStepRow_waiting_light() = capture("sfStepRow_waiting_light") { SfTheme(false) { OnBackground { StepSample(SfStepState.Waiting) } } }
    @Test fun sfStepRow_waiting_dark() = capture("sfStepRow_waiting_dark") { SfTheme(true) { OnBackground { StepSample(SfStepState.Waiting) } } }

    // The Player is a tablet app: the row is drawn 600 dp wide, as on a tablet in portrait.
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_light() = capture("sfAppCheckRow_light") { SfTheme(false) { OnBackground { AppCheckSample() } } }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_dark() = capture("sfAppCheckRow_dark") { SfTheme(true) { OnBackground { AppCheckSample() } } }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_checked() = capture("sfAppCheckRow_checked") { SfTheme(false) { OnBackground { AppCheckSample(checked = true, tag = "New") } } }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_tag() = capture("sfAppCheckRow_tag") { SfTheme(false) { OnBackground { AppCheckSample(tag = "Reinstalled") } } }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_problem() = capture("sfAppCheckRow_problem") { SfTheme(false) { OnBackground { AppCheckSample(problem = "No Kids profile yet") } } }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_tag_dark() = capture("sfAppCheckRow_tag_dark") { SfTheme(true) { OnBackground { AppCheckSample(tag = "Reinstalled") } } }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_problem_dark() = capture("sfAppCheckRow_problem_dark") { SfTheme(true) { OnBackground { AppCheckSample(problem = "No Kids profile yet") } } }
    @Test @Config(qualifiers = "w640dp-h800dp-xxhdpi") fun sfAppCheckRow_font200() = capture("sfAppCheckRow_font200") {
        SfTheme(false) { OnBackground { CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) { AppCheckSample(tag = "New", problem = "No Kids profile yet") } } }
    }
    @Test @Config(qualifiers = "w640dp-h480dp-xxhdpi") fun sfAppCheckRow_reduced() = capture("sfAppCheckRow_reduced") {
        SfTheme(false, reducedMotion = true) { OnBackground { AppCheckSample(checked = true, tag = "New", problem = "No Kids profile yet") } }
    }

    @Test fun sfDialog_content_light() = capture("sfDialog_content_light") { SfTheme(false) { OnBackground { ContentDialogSample() } } }
    @Test fun sfDialog_content_dark() = capture("sfDialog_content_dark") { SfTheme(true) { OnBackground { ContentDialogSample() } } }
    @Test fun sfDialog_one_button_light() = capture("sfDialog_one_button_light") { SfTheme(false) { OnBackground { OneButtonDialogSample() } } }
    @Test fun sfDialog_one_button_dark() = capture("sfDialog_one_button_dark") { SfTheme(true) { OnBackground { OneButtonDialogSample() } } }
    @Test fun sfDialog_menu_light() = capture("sfDialog_menu_light") { SfTheme(false) { OnBackground { MenuDialogSample() } } }
    @Test fun sfDialog_menu_dark() = capture("sfDialog_menu_dark") { SfTheme(true) { OnBackground { MenuDialogSample() } } }

    @Test fun sfText_ellipsis_light() = capture("sfText_ellipsis_light") { SfTheme(false) { OnBackground { EllipsisSample() } } }
    @Test fun sfText_ellipsis_dark() = capture("sfText_ellipsis_dark") { SfTheme(true) { OnBackground { EllipsisSample() } } }
    @Test fun sfText_ellipsis_fontScale2() = capture("sfText_ellipsis_fontScale2") { SfTheme(false) { OnBackground { Scaled { EllipsisSample() } } } }

    @Test fun sfCard_warning_light() = capture("sfCard_warning_light") { SfTheme(false) { OnBackground { WarningSample() } } }
    @Test fun sfCard_warning_dark() = capture("sfCard_warning_dark") { SfTheme(true) { OnBackground { WarningSample() } } }

    @Test fun sfTabletBadge_kinds_light() = capture("sfTabletBadge_kinds_light") { SfTheme(false) { OnBackground { BadgeSample() } } }
    @Test fun sfTabletBadge_kinds_dark() = capture("sfTabletBadge_kinds_dark") { SfTheme(true) { OnBackground { BadgeSample() } } }
    @Test fun sfRouteLine_waiting_light() = capture("sfRouteLine_waiting_light") { SfTheme(false) { OnBackground { RouteSample(false) } } }
    @Test fun sfRouteLine_waiting_dark() = capture("sfRouteLine_waiting_dark") { SfTheme(true) { OnBackground { RouteSample(false) } } }
    @Test fun sfRouteLine_ready_light() = capture("sfRouteLine_ready_light") { SfTheme(false) { OnBackground { RouteSample(true) } } }
    @Test fun sfRouteLine_ready_dark() = capture("sfRouteLine_ready_dark") { SfTheme(true) { OnBackground { RouteSample(true) } } }
    @Test fun sfDownloadArrow_waiting_light() = capture("sfDownloadArrow_waiting_light") { SfTheme(false) { OnBackground { SfDownloadArrow(false) } } }
    @Test fun sfDownloadArrow_waiting_dark() = capture("sfDownloadArrow_waiting_dark") { SfTheme(true) { OnBackground { SfDownloadArrow(false) } } }
    @Test fun sfDownloadArrow_done_light() = capture("sfDownloadArrow_done_light") { SfTheme(false) { OnBackground { SfDownloadArrow(true) } } }
    @Test fun sfDownloadArrow_done_dark() = capture("sfDownloadArrow_done_dark") { SfTheme(true) { OnBackground { SfDownloadArrow(true) } } }
    @Test fun sfTitleTile_light() = capture("sfTitleTile_light") { SfTheme(false) { OnBackground { TitleTileSample() } } }
    @Test fun sfTitleTile_font200_light() = capture("sfTitleTile_font200_light") { SfTheme(false) { OnBackground { Scaled { TitleTileSample() } } } }
    @Test fun sfTitleTile_dark() = capture("sfTitleTile_dark") { SfTheme(true) { OnBackground { TitleTileSample() } } }
    @Test fun sfTitleTile_long_title_light() = capture("sfTitleTile_long_title_light") { SfTheme(false) { OnBackground { LongTitleTileSample() } } }
    @Test fun sfTitleTile_long_title_dark() = capture("sfTitleTile_long_title_dark") { SfTheme(true) { OnBackground { LongTitleTileSample() } } }
    @Test fun sfTitleTile_selected_light() = capture("sfTitleTile_selected_light") { SfTheme(false) { OnBackground { SelectedTitleTileSample() } } }
    @Test fun sfTitleTile_selected_dark() = capture("sfTitleTile_selected_dark") { SfTheme(true) { OnBackground { SelectedTitleTileSample() } } }
    @Test fun sfTitleTile_all_colors_light() = capture("sfTitleTile_all_colors_light") { SfTheme(false) { OnBackground { AllColorsTileSample() } } }
    @Test fun sfTitleTile_all_colors_dark() = capture("sfTitleTile_all_colors_dark") { SfTheme(true) { OnBackground { AllColorsTileSample() } } }

    @Test fun sfTitleBand_light() = capture("sfTitleBand_light") { SfTheme(false) { OnBackground { TitleBandSample() } } }
    @Test fun sfTitleBand_dark() = capture("sfTitleBand_dark") { SfTheme(true) { OnBackground { TitleBandSample() } } }

    @Test fun sfEmptyTile_light() = capture("sfEmptyTile_light") { SfTheme(false) { OnBackground { Box(Modifier.width(180.dp)) { SfEmptyTile() } } } }
    @Test fun sfEmptyTile_dark() = capture("sfEmptyTile_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(180.dp)) { SfEmptyTile() } } } }
    @Test fun sfNavBar_bar_light() = capture("sfNavBar_bar_light") { SfTheme(false) { OnBackground { Box(Modifier.width(360.dp)) { NavSample(rail = false) } } } }
    @Test fun sfNavBar_bar_dark() = capture("sfNavBar_bar_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(360.dp)) { NavSample(rail = false) } } } }
    @Test fun sfNavBar_rail_light() = capture("sfNavBar_rail_light") { SfTheme(false) { OnBackground { Box(Modifier.height(240.dp)) { NavSample(rail = true) } } } }
    @Test fun sfNavBar_rail_fontScale2() = capture("sfNavBar_rail_fontScale2") { SfTheme(false) { OnBackground { Scaled4Rail() } } }
    @Test fun sfNavBar_rail_dark() = capture("sfNavBar_rail_dark") { SfTheme(true) { OnBackground { Box(Modifier.height(240.dp)) { NavSample(rail = true) } } } }

    @Test fun sfSkipButton_light() = capture("sfSkipButton_light") { SfTheme(false) { OnBackground { SkipSample() } } }
    @Test fun sfSkipButton_dark() = capture("sfSkipButton_dark") { SfTheme(true) { OnBackground { SkipSample() } } }
    @Test fun sfSkipButton_fontScale2() = capture("sfSkipButton_fontScale2") { SfTheme(false) { OnBackground { Scaled { SkipSample() } } } }

    @Test fun sfControlsPlaceholder_light() = capture("sfControlsPlaceholder_light") { SfTheme(false) { OnBackground { SfControlsPlaceholder() } } }
    @Test fun sfControlsPlaceholder_dark() = capture("sfControlsPlaceholder_dark") { SfTheme(true) { OnBackground { SfControlsPlaceholder() } } }

    @Test fun sfLinkIllustration_light() = capture("sfLinkIllustration_light") { SfTheme(false) { OnBackground { LinkSample() } } }
    @Test fun sfLinkIllustration_dark() = capture("sfLinkIllustration_dark") { SfTheme(true) { OnBackground { LinkSample() } } }

    @Test fun linkIllustration_snapped_light() = capture("linkIllustration_snapped_light") { SfTheme(false) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true), snapped = setOf(0)) } } } }
    @Test fun linkIllustration_snapped_dark() = capture("linkIllustration_snapped_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true), snapped = setOf(0)) } } } }

    @Test fun linkIllustrationCompact_linked_light() = capture("linkIllustrationCompact_linked_light") { SfTheme(false) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, true), compact = true) } } } }
    @Test fun linkIllustrationCompact_linked_dark() = capture("linkIllustrationCompact_linked_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, true), compact = true) } } } }
    @Test fun linkIllustrationCompact_waiting_light() = capture("linkIllustrationCompact_waiting_light") { SfTheme(false) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(emptyList(), compact = true) } } } }
    @Test fun linkIllustrationCompact_waiting_dark() = capture("linkIllustrationCompact_waiting_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(emptyList(), compact = true) } } } }
    @Test fun linkIllustrationCompact_problem_light() = capture("linkIllustrationCompact_problem_light") { SfTheme(false) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(false, false), compact = true) } } } }
    @Test fun linkIllustrationCompact_problem_dark() = capture("linkIllustrationCompact_problem_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(false, false), compact = true) } } } }

    @Test fun sfScrollScreen_light() = capture("sfScrollScreen_light") { SfTheme(false) { ScrollSample() } }
    @Test fun sfScrollScreen_dark() = capture("sfScrollScreen_dark") { SfTheme(true) { ScrollSample() } }

    @Test fun sfMotionParts_light() = capture("sfMotionParts_light") { SfTheme(false) { OnBackground { MotionPartsSample() } } }
    @Test fun sfMotionParts_dark() = capture("sfMotionParts_dark") { SfTheme(true) { OnBackground { MotionPartsSample() } } }

    @Test fun sfSheet_light() = capture("sfSheet_light") { SfTheme(false) { SheetSample() } }
    @Test fun sfSheet_dark() = capture("sfSheet_dark") { SfTheme(true) { SheetSample() } }

    @Test fun sfNavBar_badge_light() = capture("sfNavBar_badge_light") { SfTheme(false) { OnBackground { Box(Modifier.width(360.dp)) { BadgeNavSample() } } } }
    @Test fun sfNavBar_badge_dark() = capture("sfNavBar_badge_dark") { SfTheme(true) { OnBackground { Box(Modifier.width(360.dp)) { BadgeNavSample() } } } }

    @Test fun sfIcons_trip_download_light() = capture("sfIcons_trip_download_light") { SfTheme(false) { OnBackground { TripIconSample() } } }
    @Test fun sfIcons_trip_download_dark() = capture("sfIcons_trip_download_dark") { SfTheme(true) { OnBackground { TripIconSample() } } }

    @Test fun sfSyncLine_waiting_light() = capture("sfSyncLine_waiting_light") { SfTheme(false) { OnBackground { SyncSample(SYNC_WAITING) } } }
    @Test fun sfSyncLine_waiting_dark() = capture("sfSyncLine_waiting_dark") { SfTheme(true) { OnBackground { SyncSample(SYNC_WAITING) } } }
    @Test fun sfSyncLine_together_light() = capture("sfSyncLine_together_light") { SfTheme(false) { OnBackground { SyncSample(SYNC_TOGETHER) } } }
    @Test fun sfSyncLine_together_dark() = capture("sfSyncLine_together_dark") { SfTheme(true) { OnBackground { SyncSample(SYNC_TOGETHER) } } }
    @Test fun sfSyncLine_dropped_light() = capture("sfSyncLine_dropped_light") { SfTheme(false) { OnBackground { SyncSample(SYNC_DROPPED) } } }
    @Test fun sfSyncLine_dropped_dark() = capture("sfSyncLine_dropped_dark") { SfTheme(true) { OnBackground { SyncSample(SYNC_DROPPED) } } }
    @Test fun sfSyncLine_needsTap_light() = capture("sfSyncLine_needsTap_light") { SfTheme(false) { OnBackground { SyncSample(SYNC_NEEDS_TAP) } } }
    @Test fun sfSyncLine_needsTap_dark() = capture("sfSyncLine_needsTap_dark") { SfTheme(true) { OnBackground { SyncSample(SYNC_NEEDS_TAP) } } }
    @Test fun sfPlayButton_count_light() = capture("sfPlayButton_count_light") { SfTheme(false) { OnBackground { CountSample() } } }
    @Test fun sfPlayButton_count_dark() = capture("sfPlayButton_count_dark") { SfTheme(true) { OnBackground { CountSample() } } }
    @Test fun sfIcons_sync_light() = capture("sfIcons_sync_light") { SfTheme(false) { OnBackground { SyncIconSample() } } }
    @Test fun sfIcons_sync_dark() = capture("sfIcons_sync_dark") { SfTheme(true) { OnBackground { SyncIconSample() } } }

    // Still frames, so motion is reduced: a running loop would keep Robolectric's looper busy for ever. MotionTest captures motion.
    @Test fun sfSnackbar_light() = capture("sfSnackbar_light") { SfTheme(false) { OnBackground { SnackSample() } } }
    @Test fun sfSnackbar_dark() = capture("sfSnackbar_dark") { SfTheme(true) { OnBackground { SnackSample() } } }
    @Test fun sfNavBar_ring_light() = capture("sfNavBar_ring_light") { SfTheme(false) { OnBackground { RingNavSample() } } }
    @Test fun sfNavBar_ring_dark() = capture("sfNavBar_ring_dark") { SfTheme(true) { OnBackground { RingNavSample() } } }
    @Test fun sfNavRail_selected_light() = capture("sfNavRail_selected_light") { SfTheme(false) { OnBackground { RailSample() } } }
    @Test fun sfNavRail_selected_dark() = capture("sfNavRail_selected_dark") { SfTheme(true) { OnBackground { RailSample() } } }
    @Test fun sfLinkBadge_waiting_light() = capture("sfLinkBadge_waiting_light") { SfTheme(false) { OnBackground { SfLinkBadge(linked = false) } } }
    @Test fun sfLinkBadge_waiting_dark() = capture("sfLinkBadge_waiting_dark") { SfTheme(true) { OnBackground { SfLinkBadge(linked = false) } } }
    @Test fun sfLinkBadge_linked_light() = capture("sfLinkBadge_linked_light") { SfTheme(false) { OnBackground { SfLinkBadge(linked = true) } } }
    @Test fun sfLinkBadge_linked_dark() = capture("sfLinkBadge_linked_dark") { SfTheme(true) { OnBackground { SfLinkBadge(linked = true) } } }

    @Test fun sfProStar_idle_light() = capture("sfProStar_idle_light") { SfTheme(false) { OnBackground { SfProStar(SfProStarState.Idle, "Not bought") } } }
    @Test fun sfProStar_idle_dark() = capture("sfProStar_idle_dark") { SfTheme(true) { OnBackground { SfProStar(SfProStarState.Idle, "Not bought") } } }
    @Test fun sfProStar_owned_light() = capture("sfProStar_owned_light") { SfTheme(false) { OnBackground { SfProStar(SfProStarState.Owned, "Pro") } } }
    @Test fun sfProStar_owned_dark() = capture("sfProStar_owned_dark") { SfTheme(true) { OnBackground { SfProStar(SfProStarState.Owned, "Pro") } } }
    @Test fun sfProStar_problem_light() = capture("sfProStar_problem_light") { SfTheme(false) { OnBackground { SfProStar(SfProStarState.Problem, "Not bought, payment failed") } } }
    @Test fun sfProStar_problem_dark() = capture("sfProStar_problem_dark") { SfTheme(true) { OnBackground { SfProStar(SfProStarState.Problem, "Not bought, payment failed") } } }
    @Test fun sfChip_leadingStar_light() = capture("sfChip_leadingStar_light") { SfTheme(false) { OnBackground { StarChipSample() } } }
    @Test fun sfChip_leadingStar_dark() = capture("sfChip_leadingStar_dark") { SfTheme(true) { OnBackground { StarChipSample() } } }
    @Test fun sfIcons_star_light() = capture("sfIcons_star_light") { SfTheme(false) { OnBackground { StarIconSample() } } }
    @Test fun sfIcons_star_dark() = capture("sfIcons_star_dark") { SfTheme(true) { OnBackground { StarIconSample() } } }
    @Test fun sfIcons_bellOff_light() = capture("sfIcons_bellOff_light") { SfTheme(false) { OnBackground { BellOffIconSample() } } }
    @Test fun sfIcons_info_light() = capture("sfIcons_info_light") { SfTheme(false) { OnBackground { InfoIconSample() } } }
    @Test fun sfIcons_info_dark() = capture("sfIcons_info_dark") { SfTheme(true) { OnBackground { InfoIconSample() } } }
    @Test fun sfIcons_bellOff_dark() = capture("sfIcons_bellOff_dark") { SfTheme(true) { OnBackground { BellOffIconSample() } } }

    private fun capture(name: String, content: @Composable () -> Unit) = captureStill("screenshots/$name.png", content)
}

// Tests may use Material directly; this only paints the theme background behind the component.
@Composable
private fun OnBackground(content: @Composable () -> Unit) =
    Surface(color = MaterialTheme.colorScheme.background) {
        Box(Modifier.padding(SfSpacing.m)) { content() }
    }

private val SYNC_WAITING = listOf(
    SfSyncDot("e", "E", 0.18f, SfSyncDotState.Waiting),
    SfSyncDot("n", "N", 0.54f, SfSyncDotState.Waiting),
    SfSyncDot("m", "M", 0.86f, SfSyncDotState.Waiting),
)
private val SYNC_TOGETHER = SYNC_WAITING.map { it.copy(position = 0.54f, state = SfSyncDotState.Together) }
private val SYNC_DROPPED = SYNC_TOGETHER.take(2) + SfSyncDot("m", "M", 0.86f, SfSyncDotState.Dropped)
private val SYNC_NEEDS_TAP = SYNC_TOGETHER.take(2) + SfSyncDot("m", "M", 0.02f, SfSyncDotState.NeedsTap)

@Composable
private fun SyncSample(dots: List<SfSyncDot>) = Box(Modifier.width(360.dp)) {
    SfSyncLine(dots, listOf("Start", "Ethan 7:40", "End"), pulse = 0, stateDescription = "In sync")
}

@Composable
private fun CountSample() = SfPlayButton(playing = false, onClick = {}, contentDescription = "Pause all", count = 2, still = true)

@Composable
private fun SyncIconSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfIconImage(SfIcon.Sync, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.Sync, null)
}

@Composable
private fun SnackSample() = Box(Modifier.width(360.dp)) { SfSnackbar("Moon Bakery deleted", "Undo", {}, {}, holdMillis = null) }

@Composable
private fun RingNavSample() = Column(Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    for (ring in listOf(2 / 3f, 1f)) {
        SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, progress = ring)), selected = 1, onSelect = {}, rail = false)
    }
}

@Composable
private fun RailSample() = Box(Modifier.height(300.dp)) {
    SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip)), selected = 2, onSelect = {}, rail = true)
}

@Composable
private fun NavSample(rail: Boolean) =
    SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows)), selected = 1, onSelect = {}, rail = rail)

@Composable
private fun BadgeNavSample() =
    SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, badge = 3)), selected = 1, onSelect = {}, rail = false)

@Composable
private fun TripIconSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfIconImage(SfIcon.Trip, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.Download, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.Trip, null)
    SfIconImage(SfIcon.Download, null)
}

@Composable
private fun SheetSample() = Box(Modifier.size(360.dp, 420.dp).background(MaterialTheme.colorScheme.background)) {
    SfText("Behind the sheet", Modifier.padding(SfSpacing.m))
    SfSheet(onDismiss = {}) {
        SfText("Add to this trip", style = SfTextStyle.Title)
        SfCheckRow("Ethan's tablet", true, {}, supporting = "Netflix installed")
        SfCheckRow("Nate's tablet", true, {}, supporting = "Netflix installed")
        SfButton("Add 2 tablets", {}, Modifier.fillMaxWidth())
    }
}

@Composable
private fun TextSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfText("Tablets", style = SfTextStyle.Title)
    SfText("Playing The Sea Explorers")
    SfText("Online", style = SfTextStyle.Label)
    SfText("K7QPM-W3XRA", style = SfTextStyle.Mono)
    SfText("Pair a tablet", style = SfTextStyle.Headline)
    SfText("Seen 2 min ago", style = SfTextStyle.Caption, tone = SfTextTone.Muted)
    SfText("Waiting for the tablet", style = SfTextStyle.Caption, tone = SfTextTone.Primary)
    SfText("Couldn't reach the tablet", style = SfTextStyle.Caption, tone = SfTextTone.Error)
}

@Composable
private fun ButtonSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfButton("Pair a tablet", {}, icon = SfIcon.Add)
    SfButton("Cancel", {}, variant = SfButtonVariant.Tonal)
    SfButton("Remove this tablet", {}, variant = SfButtonVariant.Danger)
    SfButton("Tablets", {}, variant = SfButtonVariant.Text, icon = SfIcon.Back)
}

@Composable
private fun IconSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
        SfIconButton(SfIcon.Settings, "Tablet settings", {})
        SfIcon.entries.take(5).forEach { SfIconImage(it, null) }
    }
    // Icons added later have their own goldens, so this one stays as it was.
    Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) { SfIcon.entries.drop(5).take(6).forEach { SfIconImage(it, null) } }
}

@Composable
private fun CardSample() = SfCard(Modifier.width(300.dp)) {
    SfText("Tablets can't reach this phone", style = SfTextStyle.Title)
    SfText("No hotspot or Wi-Fi is on.", style = SfTextStyle.Caption, tone = SfTextTone.Muted)
    SfButton("Open hotspot settings", {}, Modifier.fillMaxWidth())
}

@Composable
private fun ChipSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfChip("Hub on", online = true)
    SfChip("Hub off", online = false)
    SfChip("+1 more")
}

@Composable
private fun StarChipSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfChip("PRO", leading = SfIcon.Star)
    SfChip("Needs Pro", leading = SfIcon.Star)
    SfChip("Active")
}

@Composable
private fun InfoIconSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfIconImage(SfIcon.Info, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.Info, null)
}

@Composable
private fun BellOffIconSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfIconImage(SfIcon.BellOff, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.BellOff, null)
}

@Composable
private fun StarIconSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfIconImage(SfIcon.Star, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.Star, null)
}

@Composable
private fun DialogSample() = Box(Modifier.width(320.dp)) {
    SfDialogCard("Remove Ethan's tablet?", "Remove", {}, "Keep", {}, destructive = true) {
        SfText("It has to be paired again with a new code.", tone = SfTextTone.Muted)
    }
}

@Composable
private fun ContentDialogSample() = Box(Modifier.width(320.dp)) {
    SfDialogCard("Paste a link", "Play", {}, "Cancel", {}, destructive = false) {
        Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            SfText("1. Open the show in its app.")
            SfText("2. Tap Share, then Copy link.")
            SfText("3. Paste it here.")
            SfTextField("https://example.com/title/123", {}, "Link")
        }
    }
}

@Composable
private fun OneButtonDialogSample() = Box(Modifier.width(320.dp)) {
    SfDialogCard("Can't play this yet", "OK", {}, null, {}, destructive = false) {
        SfText("This app's links can't be started from here yet.", tone = SfTextTone.Muted)
    }
}

@Composable
private fun MenuDialogSample() = Box(Modifier.width(320.dp)) {
    SfDialogCard("Grown-ups", null, {}, "Cancel", {}, destructive = false) {
        Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            SfButton("Kids profiles", {}, Modifier.fillMaxWidth())
            SfButton("Pair with a new phone", {}, Modifier.fillMaxWidth(), variant = SfButtonVariant.Tonal)
        }
    }
}

@Composable
private fun AppCheckSample(checked: Boolean = false, tag: String? = null, problem: String? = null) = SfCard(Modifier.width(600.dp)) {
    SfAppCheckRow(
        "Netflix", "Profile icon, top right.\nPick the Kids profile.", checked, {}, { SfButton("Open Netflix", {}, variant = SfButtonVariant.Tonal) },
        leading = { SfAppIcon(null, "Netflix", SfSizes.listItemImageTile) }, tag = tag, problem = problem,
    )
}

@Composable
private fun CheckSample(checked: Boolean, selectable: Boolean = true) = Box(Modifier.width(320.dp)) {
    SfCheckRow("Ethan's tablet", checked, if (selectable) ({}) else null, supporting = "Online · app installed")
}

@Composable
// On a card, as on the board: the done row's fill is the screen background.
private fun StepSample(state: SfStepState) = SfCard(Modifier.width(380.dp)) {
    SfStepRow(2, "Display over other apps", "Lets the phone start a show here", state, doneLabel = "Allowed")
}

@Composable
private fun PlaySample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfPlayButton(playing = false, onClick = {}, contentDescription = "Play")
    SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause")
    SfPlayButton(playing = false, onClick = {}, contentDescription = "Play", enabled = false)
}

@Composable
private fun ProgressSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause", progress = 0.27f)
    SfPlayButton(playing = false, onClick = {}, contentDescription = "Play", progress = 0.27f)
}

/** The Remote's compact-height floor (R23): ring and button shrink together, the button stays at least 48 dp. */
@Composable
private fun SmallPlaySample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    Box(Modifier.size(120.dp)) { SfPlayButton(playing = false, onClick = {}, contentDescription = "Play", progress = 0.27f) }
    Box(Modifier.size(40.dp)) { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause") }
}

@Composable
private fun TileSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfMediaTile(badge = "47 min")
    SfMediaTile(badge = null, Modifier.size(64.dp, 36.dp))
}

@Composable
private fun EllipsisSample() = Column(Modifier.width(260.dp), verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfText("The Sea Explorers and the Very Long Journey to the Kelp Forest at the Bottom of the Sea", style = SfTextStyle.Title, maxLines = 2, overflow = TextOverflow.Ellipsis)
    SfText("S2 · E4 Kelp Forest, a long episode name that keeps going", tone = SfTextTone.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun WarningSample() = SfCard(Modifier.width(320.dp), tone = SfCardTone.Warning) {
    SfText("Needs a parent on the tablet.", style = SfTextStyle.Label)
    SfText("Notification access was turned off, so play and pause won't work.", style = SfTextStyle.Caption)
}

@Composable
private fun SkipSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfSkipButton(SfSkipDirection.Back, {}, "Back 10 seconds")
    SfSkipButton(SfSkipDirection.Forward, {}, "Forward 10 seconds")
    SfSkipButton(SfSkipDirection.Back, {}, "Back 10 seconds", enabled = false)
}

@Composable
private fun LinkSample() = Column(Modifier.width(340.dp), verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfLinkIllustration(emptyList())
    SfLinkIllustration(listOf(true))
    SfLinkIllustration(listOf(true, false))
    SfLinkIllustration(listOf(true, true, false))
}

@Composable
private fun ListSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfListItem("Ethan's tablet", supporting = "Playing The Sea Explorers", trailing = { SfStatusDot(true, contentDescription = "Online") }, onClick = {})
    SfListItem("Nate's tablet", supporting = "Seen 2 min ago", trailing = { SfStatusDot(false, contentDescription = "Offline") })
    SfListItem("Mia's tablet", supporting = "Online", leading = SfIcon.Tablet, onClick = {})
    SfListItem("Leo's tablet", supporting = "Seen 1 h ago", leading = SfIcon.Tablet, leadingActive = false)
}

@Composable
private fun Scaled(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
        Box(Modifier.width(260.dp)) { content() }
    }
}

@Composable
private fun ScrollSample() = SfScrollScreen(
    Modifier.size(320.dp, 460.dp),
    bottom = { SfButton("Pair a tablet", {}, Modifier.fillMaxWidth()) },
) {
    SfText("Tablets", style = SfTextStyle.Headline)
    repeat(6) { SfListItem("Tablet ${it + 1}", supporting = "Online") }
}

@Composable
private fun MonoFieldSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfTextField("K7QPM-W3XRA-5TBCE-H4N2Z-Q", {}, "Code from your phone", mono = true)
    SfTextField("", {}, "Code from your phone", mono = true, placeholder = "XXXXX-XXXXX-XXXXX-XXXXX-X")
}

@Composable
private fun MotionPartsSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
    SfLinkLine()
    SfCountdownRing(0.75f)
    SfScanFrame { Box(Modifier.size(48.dp)) }
    Box(Modifier.padding(SfSpacing.s)) { SfSuccessBurst() }
}

@Composable
private fun BadgeSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
    SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
    SfTabletBadge("M", SfBadgeKind.Unknown, "Mia: not checked yet")
    SfTabletBadge("S", SfBadgeKind.Downloaded, "Spare: downloaded")
    SfTabletBadge("L", SfBadgeKind.Check, "Leo: check the download")
}

@Composable
private fun RouteSample(ready: Boolean) = Box(Modifier.width(350.dp)) { SfRouteLine(0.7f, ready) }

@Composable
private fun TileBadges(): @Composable RowScope.() -> Unit = {
    SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
    SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
    SfTabletBadge("M", SfBadgeKind.Unknown, "Mia: not checked yet")
}

@Composable
private fun TitleBandSample() = Box(Modifier.width(260.dp)) {
    SfTitleBand(0) { SfText("Moon Bakery", style = SfTextStyle.Title) }
}

@Composable
private fun TitleTileSample() = SfTitleTile("Moon Bakery", "Netflix", 0, {}, Modifier.width(170.dp), badges = TileBadges())

@Composable
private fun LongTitleTileSample() =
    SfTitleTile("The Very Long Adventures of Moon Bakery and the Kelp Forest Explorers at the Bottom of the Sea", "Netflix", 1, {}, Modifier.width(170.dp), badges = TileBadges())

@Composable
private fun SelectedTitleTileSample() = Box(Modifier.padding(SfSpacing.xs)) {
    SfTitleTile("Moon Bakery", "Netflix", 0, {}, Modifier.width(170.dp), selected = true, badges = TileBadges())
}

@Composable
private fun AllColorsTileSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    repeat(2) { r ->
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            repeat(3) { c ->
                SfTitleTile("Title ${r * 3 + c}", "Netflix", r * 3 + c, {}, Modifier.width(88.dp)) {
                    SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
                    SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
                }
            }
        }
    }
}

@Composable
private fun Scaled4Rail() {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
        Box(Modifier.height(440.dp)) { SfNavBar(RAIL_FOUR, selected = 0, onSelect = {}, rail = true) }
    }
}
