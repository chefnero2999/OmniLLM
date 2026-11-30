package com.omni.llm.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ChangelogSyncTest {

    @Test
    fun testChangelogVersionsInSync() {
        var dir: File? = File(".").canonicalFile
        var changelogFile: File? = null
        while (dir != null) {
            val candidate = File(dir, "CHANGELOG.md")
            if (candidate.exists()) {
                changelogFile = candidate
                break
            }
            dir = dir.parentFile
        }

        assertTrue("CHANGELOG.md should exist in project root", changelogFile != null && changelogFile.exists())
        val text = changelogFile!!.readText()
        assertTrue("CHANGELOG.md must contain v3.4.0", text.contains("## [v3.4.0]"))
        assertTrue("CHANGELOG.md must contain v3.3.1", text.contains("## [v3.3.1]"))

        val root = changelogFile.parentFile
        val settingsFile = File(root, "app/src/main/java/com/omni/llm/ui/SettingsScreen.kt")
        assertTrue("SettingsScreen.kt should exist", settingsFile.exists())
        val settingsText = settingsFile.readText()
        assertTrue("In-app changelog must contain v3.4.0", settingsText.contains("version = \"v3.4.0\""))
        assertTrue("In-app changelog must contain v3.3.1", settingsText.contains("version = \"v3.3.1\""))
    }
}
