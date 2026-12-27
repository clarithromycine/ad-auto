package com.wisight.adauto.core

/** 扫描期间最多再排一轮，内容变化不能覆盖待处理的窗口切换。 */
internal class PendingScan {
    private var queued = false
    private var windowChanged = false

    @Synchronized fun offer(changed: Boolean): Boolean {
        windowChanged = windowChanged || changed
        if (queued) return false
        queued = true
        return true
    }

    @Synchronized fun take(): Boolean {
        val result = windowChanged
        queued = false
        windowChanged = false
        return result
    }
}
