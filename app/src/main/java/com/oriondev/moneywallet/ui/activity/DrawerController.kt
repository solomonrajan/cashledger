package com.oriondev.moneywallet.ui.activity

interface DrawerController : ToolbarController {
    fun setDrawerLockMode(lockMode: Int)
    fun openDrawer()
}

interface MainNavigationHost {
    fun navigateToSection(sectionId: Int)
    fun navigateToAllWalletsOverview() {
        navigateToSection(sectionId = MainActivity.ID_SECTION_OVERVIEW)
    }
}
