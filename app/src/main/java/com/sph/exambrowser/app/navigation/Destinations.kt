package com.sph.exambrowser.app.navigation

object Destinations {
    const val SPLASH = "splash"
    const val ROLE_SELECTION = "role_selection"
    const val STUDENT_HOME = "student_home"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val VIOLATION_LIST = "violation_list"
    const val VIOLATION_DETAIL = "violation_detail/{violationId}"
    const val EXAM_CODE_MANAGEMENT = "exam_code_management"
    const val EXAM_BROWSER = "exam_browser"

    fun violationDetail(violationId: String): String {
        return "violation_detail/$violationId"
    }
}

