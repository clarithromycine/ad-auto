package com.wisight.adauto.service

import kotlin.math.roundToInt

/** 窗口偏移量以可用区域起点为零。触边后丢弃超出的位移，反向拖动立即生效。 */
internal class BallAxis {
    private var limit = 0
    private var position = 0f
    private var lastTouch = 0f

    fun resize(available: Int, size: Int, offset: Int): Int {
        val oldLimit = limit
        limit = (available - size).coerceAtLeast(0)
        return if (oldLimit == 0) offset.coerceIn(0, limit)
        else (offset.coerceIn(0, oldLimit).toFloat() / oldLimit * limit).roundToInt()
    }

    fun begin(available: Int, size: Int, actualOffset: Int, touch: Float) {
        limit = (available - size).coerceAtLeast(0)
        position = actualOffset.coerceIn(0, limit).toFloat()
        lastTouch = touch
    }

    fun move(touch: Float): Int {
        position = (position + (touch - lastTouch)).coerceIn(0f, limit.toFloat())
        lastTouch = touch
        return position.roundToInt()
    }
}
