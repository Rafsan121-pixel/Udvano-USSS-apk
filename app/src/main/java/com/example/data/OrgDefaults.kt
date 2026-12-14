package com.example.data

import com.example.data.model.OrgSettings

/**
 * Clean baseline organization configuration before Firebase Firestore `org_settings/config`
 * is initialized by the permanent Director account. Contains zero fake users or demo content.
 */
object OrgDefaults {
    val defaultOrgSettings = OrgSettings(
        initialSetupComplete = false
    )
}
