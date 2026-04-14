package com.example.mylauncher

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Bundle
import android.os.Looper
import android.os.Build
import android.provider.DocumentsContract
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.greg.databinding.ActivityHomeBinding
import com.example.mylauncher.adapter.AppListAdapter
import com.example.mylauncher.util.WallpaperManager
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

    private val pickImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // If persistable permissions aren't supported, we still try to load for this session.
            }
            WallpaperManager.saveWallpaperUri(this, it)
            applyWallpaper()
        }
    }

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

        requestWallpaperPermissionIfNeeded()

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

        binding.root.setOnLongClickListener {
            showWallpaperChooser()
            true
        }

        applyWallpaper()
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

    private fun applyWallpaper() {
        val savedUri = WallpaperManager.getSavedWallpaperUri(this)
        if (savedUri != null) {
            Glide.with(this)
                .load(savedUri)
                .centerCrop()
                .into(binding.wallpaperView)
            return
        }

        binding.wallpaperView.setImageDrawable(WallpaperManager.getSystemWallpaper(this))
    }

    private fun showWallpaperChooser() {
        val options = arrayOf("Choose from gallery", "Use system wallpaper")
        AlertDialog.Builder(this)
            .setTitle("Wallpaper")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> pickImage.launch(arrayOf("image/*"))
                    1 -> {
                        WallpaperManager.clearSavedWallpaper(this)
                        applyWallpaper()
                    }
                }
            }
            .show()
    }

    private fun requestWallpaperPermissionIfNeeded() {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            return
        }

        ActivityCompat.requestPermissions(this, arrayOf(permission), REQUEST_WALLPAPER_PERMISSION)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_WALLPAPER_PERMISSION &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            applyWallpaper()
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

    private companion object {
        private const val REQUEST_WALLPAPER_PERMISSION = 101
    }
}
