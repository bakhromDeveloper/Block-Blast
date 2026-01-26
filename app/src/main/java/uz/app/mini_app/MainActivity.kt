package uz.app.mini_app

import android.content.ClipData
import android.os.Bundle
import android.view.DragEvent
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<FrameLayout>(R.id.root)
        val img = findViewById<ImageView>(R.id.img)

        // Drag start (long press)
        img.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {

                    val state = DragState(
                        view = v,
                        startX = v.x,
                        startY = v.y
                    )

                    v.visibility = View.INVISIBLE

                    v.startDragAndDrop(
                        ClipData.newPlainText("", ""),
                        View.DragShadowBuilder(v),
                        state,   // 👈 localState
                        0
                    )
                    true
                }
                else -> false
            }
        }



        // Drop target
        root.setOnDragListener { _, event ->
            when (event.action) {

                DragEvent.ACTION_DROP -> {
                    val state = event.localState as DragState
                    val view = state.view

                    val condition = isDropAllowed(event.x, event.y)
                    // 👆 sening sharting (true / false)

                    if (condition) {
                        // ✅ Yangi joyga qo‘yiladi
                        view.x = event.x - view.width / 2f
                        view.y = event.y - view.height / 2f
                    } else {
                        // ❌ Eski joyiga qaytadi
                        view.x = state.startX
                        view.y = state.startY
                    }

                    view.visibility = View.VISIBLE
                    true
                }

                DragEvent.ACTION_DRAG_ENDED -> {
                    val state = event.localState as? DragState
                    state?.view?.visibility = View.VISIBLE
                    true
                }

                else -> true
            }
        }

    }
    fun isDropAllowed(x: Float, y: Float): Boolean {
        // 1️⃣ Faqat ma’lum zona ichida bo‘lsa
        return x in 200f..600f && y in 300f..800f
    }

}

data class DragState(
    val view: View,
    val startX: Float,
    val startY: Float
)
