package com.example.mylauncher

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.greg.R
import com.example.greg.databinding.ActivityAppDrawerBinding
import com.example.mylauncher.adapter.AppGridAdapter
import com.example.mylauncher.viewmodel.AppViewModel
import kotlin.math.abs

class AppDrawerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAppDrawerBinding
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding = ActivityAppDrawerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.drawerGrid.layoutManager = GridLayoutManager(this, 4)
        val adapter = AppGridAdapter { app ->
            launchApp(app.packageName)
            closeDrawer()
        }
        binding.drawerGrid.adapter = adapter

        viewModel.apps.observe(this) {
            adapter.updateApps(it)
        }
        viewModel.loadApps()

        binding.drawerSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                viewModel.search(s?.toString().orEmpty())
            }
        })

        binding.drawerRoot.setOnClickListener {
            closeDrawer()
        }
        binding.drawerContent.setOnClickListener {
            // Prevent outside-close when tapping inside drawer content.
        }

        val gestureDetector = GestureDetector(
            this,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    if (e1 == null) return false
                    val deltaY = e2.y - e1.y
                    val deltaX = e2.x - e1.x
                    if (deltaY > 200 && abs(deltaX) < 100) {
                        closeDrawer()
                        return true
                    }
                    return false
                }
            }
        )
        binding.drawerRoot.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }
    }

    private fun launchApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let {
            startActivity(it)
        }
    }

    private fun closeDrawer() {
        finish()
        overridePendingTransition(0, R.anim.slide_down)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        closeDrawer()
    }
}
