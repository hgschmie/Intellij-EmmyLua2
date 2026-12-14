package com.cppcxy.ide.lsp

import com.cppcxy.ide.setting.EmmyLuaSettings
import com.intellij.openapi.util.SystemInfoRt
import com.tang.intellij.lua.psi.LuaFileUtil
import java.io.File

object EmmyLuaAnalyzerAdaptor {
    private val exe: String
        get() {
            return if (SystemInfoRt.isWindows) {
                "win32-x64/emmylua_ls.exe"
            } else if (SystemInfoRt.isMac) {
                "darwin-${LuaFileUtil.bundledUnixArch(System.getProperty("os.arch"))}/emmylua_ls"
            } else {
                "linux-${LuaFileUtil.bundledUnixArch(System.getProperty("os.arch"))}/emmylua_ls"
            }
        }

    val emmyLuaLanguageServer: String
        get() {
            if (EmmyLuaSettings.getInstance().location.isNotEmpty()) {
                return EmmyLuaSettings.getInstance().location
            }
            return LuaFileUtil.getPluginVirtualFile("server/$exe").orEmpty()
        }

    val canExecute: Boolean
        get() {
            val file = File(emmyLuaLanguageServer)
            return file.exists() && file.canExecute()
        }

    fun addExecutePermission() {
        val file = File(emmyLuaLanguageServer)
        if (file.exists() && !file.canExecute()) {
            val runtime = Runtime.getRuntime()
            val process = runtime.exec(arrayOf("chmod", "u+x", file.absolutePath))
            process.waitFor()
        }
    }
}
