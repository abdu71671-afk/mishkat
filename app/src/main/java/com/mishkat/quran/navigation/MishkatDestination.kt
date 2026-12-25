package com.mishkat.quran.navigation

sealed class MishkatDestination(val route: String) {
    data object Splash : MishkatDestination("splash")
    data object Onboarding : MishkatDestination("onboarding")
    data object MainShell : MishkatDestination("main_shell")
    data object Search : MishkatDestination("search")
    data object CommuteMode : MishkatDestination("commute_mode")
    data object DownloadManager : MishkatDestination("download_manager")
    data object KhatmahPlanner : MishkatDestination("khatmah_planner")
    data object HifzSession : MishkatDestination("hifz_session")
    data object Settings : MishkatDestination("settings")
}
