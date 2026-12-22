package com.tang.intellij.lua.debugger

import com.intellij.openapi.application.runWriteAction
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.LoggedErrorProcessor
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.xdebugger.XDebuggerManager
import com.intellij.xdebugger.breakpoints.XBreakpointType
import org.junit.Assert.assertThrows as assertJUnitThrows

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

    fun testExistingBreakpointSurvivesSuppressionAndCanBeRemoved() {
        val file = myFixture.addFileToProject("control.lua", "local x = 1").virtualFile
        val type = XBreakpointType.EXTENSION_POINT_NAME.findExtensionOrFail(LuaLineBreakpointType::class.java)
        val manager = XDebuggerManager.getInstance(project).breakpointManager
        val breakpoint = runWriteAction {
            manager.addLineBreakpoint(type, file.url, 0, type.createBreakpointProperties(file, 0))
        }
        try {
            val filter = LuaLineBreakpointFilter { _, _ -> true }
            ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, listOf(filter), testRootDisposable)
            assertFalse(type.canPutAt(file, 0, project))
            assertTrue(breakpoint.isEnabled)
            assertTrue(breakpoint in manager.getBreakpoints(type))
        } finally {
            runWriteAction { manager.removeBreakpoint(breakpoint) }
        }
        assertFalse(breakpoint in manager.getBreakpoints(type))
    }

    fun testBrokenFilterDoesNotBlockOtherFiltersOrOrdinaryPlacement() {
        val file = myFixture.addFileToProject("control.lua", "local x = 1").virtualFile
        val type = LuaLineBreakpointType()
        val failure = IllegalStateException("broken filter")
        var claimed = false
        val filters = listOf(
            LuaLineBreakpointFilter { _, _ -> throw failure },
            LuaLineBreakpointFilter { _, _ -> claimed }
        )
        ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, filters, testRootDisposable)
        fun checkPlacement(expected: Boolean) {
            val logged = LoggedErrorProcessor.executeAndReturnLoggedError {
                assertEquals(expected, type.canPutAt(file, 0, project))
            }
            assertTrue(generateSequence(logged) { it.cause }.any { it === failure })
        }

        checkPlacement(true)
        claimed = true
        checkPlacement(false)
    }

    fun testFilterCancellationPropagates() {
        val file = myFixture.addFileToProject("control.lua", "local x = 1").virtualFile
        val filter = LuaLineBreakpointFilter { _, _ -> throw ProcessCanceledException() }
        ExtensionTestUtil.maskExtensions(LuaLineBreakpointFilter.EP_NAME, listOf(filter), testRootDisposable)
        assertJUnitThrows(ProcessCanceledException::class.java) {
            LuaLineBreakpointType().canPutAt(file, 0, project)
        }
    }
}
