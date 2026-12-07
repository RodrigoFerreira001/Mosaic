package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema

/** `containerInsets` for the status bar, navigation bar and cutouts combined. */
fun containerInsetsSystemBars() = WindowInsetsSchema.SystemBars

/** `containerInsets` for the app's caption bar (desktop/large-screen window chrome). */
fun containerInsetsCaptionBar() = WindowInsetsSchema.CaptionBar

/** `containerInsets` for the status bar only. */
fun containerInsetsStatusBar() = WindowInsetsSchema.StatusBar

/** `containerInsets` for the navigation bar only. */
fun containerInsetsNavigationBar() = WindowInsetsSchema.NavigationBar

/** `containerInsets` for the on-screen keyboard (IME), growing as it appears. */
fun containerInsetsIme() = WindowInsetsSchema.Ime

/** `containerInsets` for a display cutout (e.g. camera notch). */
fun containerInsetsDisplayCutout() = WindowInsetsSchema.DisplayCutout

/** `containerInsets` for a waterfall (curved-edge) display. */
fun containerInsetsWaterfall() = WindowInsetsSchema.Waterfall
