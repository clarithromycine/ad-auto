package com.wisight.adauto.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.wisight.adauto.core.AdDetector
import com.wisight.adauto.core.SettingsManager

/**
 * 无障碍服务。
 * 监听界面变化 -> AdDetector 检测广告 -> 自动执行跳过操作。
 */
class AdSkipAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: AdSkipAccessibilityService? = null
            private set
    }

    private var detector: AdDetector? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        detector?.close()
        detector = AdDetector(this)
        // 不依赖无障碍事件的周期性检测：横屏静止广告可能一个事件都不发，
        // 没有这个看门狗服务就会彻底停摆（实测 logcat 静默 10 分钟以上）。
        detector?.startWatchdog()
        // 拉起悬浮球服务（悬浮球关闭时球体是透明的，但服务仍然要跑）：
        // 没有前台服务时 App 在后台会被 MIUI/HyperOS 挂起 → 收不到无障碍事件 → 不跳广告。
        // 调试浮层也挂在它上面，所以开着调试时同样要拉起。
        if (SettingsManager.ballEnabled || SettingsManager.adSkipEnabled ||
            SettingsManager.debugOverlayEnabled
        ) {
            try {
                FloatingBallService.start(this)
            } catch (_: Throwable) {
                // 后台启动被限制时忽略，用户可在设置页手动开启
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        // 下拉通知栏/控制中心时，触摸可能被系统（com.android.systemui）接管，导致悬浮球收不到
        // UP/CANCEL，其 500ms 长按定时器会误触发而自动打开设置页。检测到系统界面窗口切换时，
        // 主动取消悬浮球挂起的长按。
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.packageName?.toString() == "com.android.systemui"
        ) {
            FloatingBallService.instance?.cancelPendingLongPress()
        }
        detector?.onAccessibilityEvent(event.eventType)
    }

    override fun onInterrupt() {
        // 无需处理
    }

    override fun onDestroy() {
        detector?.close()
        detector = null
        instance = null
        super.onDestroy()
    }

    /** 供“立即检测”按钮调用 */
    fun scanOnce(callback: (String) -> Unit) {
        detector?.scanOnce(callback) ?: callback("无障碍服务尚未就绪")
    }
}
