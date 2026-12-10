package com.example.appsalud.ui.records

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.appsalud.R

/** Deslizar a cualquier lado para eliminar, con fondo rojo e ícono de basura. */
class SwipeToDeleteCallback(
    context: Context,
    private val onItemSwiped: (Int) -> Unit
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    private val density = context.resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.danger)
    }
    private val icon = ContextCompat.getDrawable(context, R.drawable.ic_delete)?.mutate()?.apply {
        setTint(Color.WHITE)
    }

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ) = false

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        val position = viewHolder.bindingAdapterPosition
        if (position != RecyclerView.NO_POSITION) onItemSwiped(position)
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        val v = viewHolder.itemView
        if (dX != 0f) {
            val rect = if (dX > 0) {
                RectF(v.left.toFloat(), v.top.toFloat(), v.left + dX, v.bottom.toFloat())
            } else {
                RectF(v.right + dX, v.top.toFloat(), v.right.toFloat(), v.bottom.toFloat())
            }
            val radius = 16 * density
            c.drawRoundRect(rect, radius, radius, paint)

            icon?.let {
                val size = (28 * density).toInt()
                val margin = (24 * density).toInt()
                val top = v.top + (v.height - size) / 2
                val left = if (dX > 0) v.left + margin else v.right - margin - size
                it.setBounds(left, top, left + size, top + size)
                it.draw(c)
            }
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}
