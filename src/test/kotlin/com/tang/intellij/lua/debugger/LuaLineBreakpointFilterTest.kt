package com.tang.intellij.lua.debugger

import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.LoggedErrorProcessor
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class LuaLineBreakpointFilterTest : BasePlatformTestCase() {
    fun testOnlyClaimedFilesLoseEmmyLuaPlacement() {
        val owned = myFixture.addFileToProject("mod/control.lua", "local x = 1").virtualFile
        val plain = myFixture.addFileToProject("plain.lua", "local x = 1").virtualFile
        val type = LuaLineBreakpointType()
        var enabled = false
        val filters = listOf(
            LuaLineBreakpointFilter { _, _ -> false },
            LuaLineBreakpointFilter { p, file -> enabled && p === project && file == owned }
        )
        ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, filters, testRootDisposable)
        assertTrue(type.canPutAt(owned, 0, project))
        enabled = true
        assertFalse(type.canPutAt(owned, 0, project))
        assertTrue(type.canPutAt(plain, 0, project))

        enabled = false
        assertTrue(type.canPutAt(owned, 0, project))
    }

    fun testBrokenFilterDoesNotBlockOtherFiltersOrOrdinaryPlacement() {
        val file = myFixture.addFileToProject("control.lua", "local x = 1").virtualFile
        val type = LuaLineBreakpointType()
        var claimed = false
        val filters = listOf(
            LuaLineBreakpointFilter { _, _ -> error("broken filter") },
            LuaLineBreakpointFilter { _, _ -> claimed }
        )
        ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, filters, testRootDisposable)
        LoggedErrorProcessor.executeAndReturnLoggedError { assertTrue(type.canPutAt(file, 0, project)) }
        claimed = true
        LoggedErrorProcessor.executeAndReturnLoggedError { assertFalse(type.canPutAt(file, 0, project)) }
    }

    fun testFilterCancellationPropagates() {
        val file = myFixture.addFileToProject("control.lua", "local x = 1").virtualFile
        val filter = LuaLineBreakpointFilter { _, _ -> throw ProcessCanceledException() }
        ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, listOf(filter), testRootDisposable)
        org.junit.Assert.assertThrows(ProcessCanceledException::class.java) {
            LuaLineBreakpointType().canPutAt(file, 0, project)
        }
    }
}
