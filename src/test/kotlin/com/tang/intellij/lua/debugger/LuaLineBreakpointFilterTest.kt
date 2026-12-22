package com.tang.intellij.lua.debugger

import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class LuaLineBreakpointFilterTest : BasePlatformTestCase() {
    fun testOnlyClaimedFilesLoseEmmyLuaPlacement() {
        val owned = myFixture.addFileToProject("mod/control.lua", "local x = 1").virtualFile
        val plain = myFixture.addFileToProject("plain.lua", "local x = 1").virtualFile
        val type = LuaLineBreakpointType()
        assertTrue(type.canPutAt(owned, 0, project))

        var enabled = true
        val filters = listOf(
            LuaLineBreakpointFilter { _, _ -> false },
            LuaLineBreakpointFilter { p, file -> enabled && p === project && file == owned }
        )
        ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, filters, testRootDisposable)
        assertFalse(type.canPutAt(owned, 0, project))
        assertTrue(type.canPutAt(plain, 0, project))

        enabled = false
        assertTrue(type.canPutAt(owned, 0, project))
    }
}
