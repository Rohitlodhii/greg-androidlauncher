package com.example.mylauncher

import android.content.Intent
import android.os.Handler
import android.os.Bundle
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.greg.databinding.ActivityHomeBinding
import com.example.mylauncher.adapter.AppListAdapter
import com.example.mylauncher.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeActivity : ComponentActivity() {
    private lateinit var binding: ActivityHomeBinding
    private val viewModel: AppViewModel by viewModels()
    private lateinit var appListAdapter: AppListAdapter
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val clockHandler = Handler(Looper.getMainLooper())

    private val clockRunnable = object : Runnable {
        override fun run() {
            binding.clockText.text = timeFormatter.format(Date())
            clockHandler.postDelayed(this, 1_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            )

        appListAdapter = AppListAdapter { appInfo ->
            hideAppsDrawer()
            launchApp(appInfo.packageName)
        }

        binding.appList.layoutManager = LinearLayoutManager(this)
        binding.appList.adapter = appListAdapter
        binding.appsDrawer.post {
            binding.appsDrawer.translationY = binding.appsDrawer.height.toFloat()
        }

        viewModel.apps.observe(this) {
            appListAdapter.updateApps(it)
        }

        binding.allAppsButton.setOnClickListener {
            showAppsDrawer()
        }

        binding.drawerScrim.setOnClickListener {
            hideAppsDrawer()
        }

        viewModel.loadApps()
    }

    override fun onStart() {
        super.onStart()
        clockHandler.post(clockRunnable)
    }

    override fun onStop() {
        clockHandler.removeCallbacks(clockRunnable)
        super.onStop()
    }

    private fun launchApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "Unable to launch app", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppsDrawer() {
        binding.drawerScrim.visibility = android.view.View.VISIBLE
        binding.appsDrawer.animate()
            .translationY(0f)
            .setDuration(220)
            .start()
    }

    private fun hideAppsDrawer() {
        binding.appsDrawer.animate()
            .translationY(binding.appsDrawer.height.toFloat())
            .setDuration(220)
            .withEndAction {
                binding.drawerScrim.visibility = android.view.View.GONE
            }
            .start()
    }
}
