package com.example.grabnumberscanner

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.CompoundButton
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var titleView: TextView
    private lateinit var langButton: TextView
    private lateinit var themeSwitch: SwitchCompat
    private lateinit var previewView: PreviewView
    private lateinit var rootView: LinearLayout
    private lateinit var moonView: ImageView
    private lateinit var cameraBox: FrameLayout
    private lateinit var frameView: View
    private lateinit var statusText: TextView
    private lateinit var numberText: TextView
    private lateinit var callButton: TextView
    private lateinit var scanButton: TextView
    private lateinit var flashButton: TextView
    private lateinit var noteText: TextView

    private lateinit var analyzerExecutor: ExecutorService
    private lateinit var detector: PhoneNumberDetector

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var scanning = true
    private var isFlashOn = false
    private var currentDetectedNumber: String? = null
    private var currentLanguage = AppLanguage.VI

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else statusText.text = getStringRes("permission_needed")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(Prefs.themeMode(this))
        super.onCreate(savedInstanceState)
        currentLanguage = Prefs.language(this)
        savedInstanceState?.let {
            currentDetectedNumber = it.getString(STATE_NUMBER)
            scanning = it.getBoolean(STATE_SCANNING, true)
            isFlashOn = it.getBoolean(STATE_FLASH, false)
        }
        analyzerExecutor = Executors.newSingleThreadExecutor()
        detector = PhoneNumberDetector(
            context = this,
            onNumberFound = { number ->
                runOnUiThread {
                    currentDetectedNumber = number
                    showNumber()
                    statusText.text = getStringRes("opening")
                }
            },
            onStatus = { message ->
                runOnUiThread { statusText.text = message }
            },
            getString = { key, args ->
                getStringRes(key, *args)
            }
        )
        buildUi()
        ensureCameraPermission()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_NUMBER, currentDetectedNumber)
        outState.putBoolean(STATE_SCANNING, scanning)
        outState.putBoolean(STATE_FLASH, isFlashOn)
    }

    private val themeListener = CompoundButton.OnCheckedChangeListener { _, dark ->
        Prefs.setDark(this, dark)
        AppCompatDelegate.setDefaultNightMode(Prefs.themeMode(this))
    }

    /** The activity is not recreated on a day/night change, so the camera keeps running. */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::rootView.isInitialized) applyTheme()
    }

    private fun applyTheme() {
        val night = isNightNow()
        window.statusBarColor = color(R.color.bg)
        window.navigationBarColor = color(R.color.bg)
        WindowCompat.getInsetsController(window, rootView).apply {
            isAppearanceLightStatusBars = !night
            isAppearanceLightNavigationBars = !night
        }
        rootView.setBackgroundColor(color(R.color.bg))
        titleView.setTextColor(color(R.color.text))
        moonView.setImageResource(if (night) R.drawable.ic_moon else R.drawable.ic_sun)
        themeSwitch.setOnCheckedChangeListener(null)
        themeSwitch.isChecked = night
        themeSwitch.setOnCheckedChangeListener(themeListener)
        val accent = color(R.color.accent)
        val off = color(R.color.muted)
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        themeSwitch.thumbTintList = ColorStateList(states, intArrayOf(accent, off))
        themeSwitch.trackTintList = ColorStateList(states, intArrayOf(color(R.color.outline), color(R.color.outline)))
        langButton.background = pill(color(R.color.surface), color(R.color.outline), 18)
        langButton.setTextColor(color(R.color.text))
        cameraBox.background = pill(color(R.color.surface), null, 20)
        frameView.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(14).toFloat()
            setStroke(dp(3), accent)
        }
        statusText.setTextColor(color(R.color.muted))
        noteText.setTextColor(color(R.color.muted))
        showNumber()
        updateScanButtonVisual()
        updateFlashButtonVisual()
    }

    private fun getStringRes(key: String, vararg args: Any): String {
        return LocaleStrings.get(currentLanguage, key, *args)
    }

    private fun color(id: Int) = ContextCompat.getColor(this, id)

    private fun pill(fill: Int, stroke: Int?, radiusDp: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radiusDp).toFloat()
        setColor(fill)
        if (stroke != null) setStroke(dp(1), stroke)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(color(R.color.bg))
            setPadding(dp(16), dp(44), dp(16), dp(16))
        }

        // Keep content clear of the status and navigation bars.
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(dp(16), bars.top + dp(8), dp(16), bars.bottom + dp(16))
            insets
        }

        // Top bar: title, dark switch, language.
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleView = TextView(this).apply {
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color(R.color.text))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        topBar.addView(titleView, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        moonView = ImageView(this)
        topBar.addView(moonView, LinearLayout.LayoutParams(dp(20), dp(20)))

        themeSwitch = SwitchCompat(this).apply {
            isChecked = isNightNow()
            contentDescription = getStringRes("theme_dark")
            setOnCheckedChangeListener(themeListener)
        }
        topBar.addView(themeSwitch, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = dp(6) })

        langButton = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color(R.color.text))
            gravity = Gravity.CENTER
            background = pill(color(R.color.surface), color(R.color.outline), 18)
            setPadding(dp(14), 0, dp(14), 0)
            isClickable = true
            isFocusable = true
            setOnClickListener { showLanguageDialog() }
        }
        topBar.addView(langButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(36)
        ).apply { marginStart = dp(12) })

        root.addView(topBar, LinearLayout.LayoutParams(-1, dp(48)))

        // Camera with a fixed aiming frame.
        cameraBox = FrameLayout(this).apply {
            background = pill(color(R.color.surface), null, 20)
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, dp(20).toFloat())
                }
            }
        }
        previewView = PreviewView(this).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        cameraBox.addView(previewView, FrameLayout.LayoutParams(-1, -1))

        frameView = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setStroke(dp(3), color(R.color.accent))
            }
        }
        cameraBox.addView(frameView, FrameLayout.LayoutParams(-1, dp(110), Gravity.CENTER).apply {
            marginStart = dp(28)
            marginEnd = dp(28)
        })

        root.addView(cameraBox, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(8)
        })

        // Detected number and status.
        numberText = TextView(this).apply {
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color(R.color.text))
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setOnClickListener { dialCurrent() }
        }
        root.addView(numberText, LinearLayout.LayoutParams(-1, dp(64)).apply {
            topMargin = dp(8)
        })

        statusText = TextView(this).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.muted))
            maxLines = 2
        }
        root.addView(statusText, LinearLayout.LayoutParams(-1, dp(44)))

        // Main action: call.
        callButton = TextView(this).apply {
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setOnClickListener { dialCurrent() }
        }
        root.addView(callButton, LinearLayout.LayoutParams(-1, dp(60)).apply {
            topMargin = dp(4)
        })

        // Secondary actions.
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        scanButton = TextView(this).apply {
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (camera == null) {
                    ensureCameraPermission()
                    return@setOnClickListener
                }
                scanning = !scanning
                updateScanButtonVisual()
                if (scanning) {
                    detector.resetHistory()
                    statusText.text = getStringRes("scan_cont")
                } else {
                    statusText.text = getStringRes("paused")
                }
            }
        }
        row.addView(scanButton, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(6) })

        flashButton = TextView(this).apply {
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setOnClickListener { toggleFlash() }
        }
        row.addView(flashButton, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginStart = dp(6) })

        root.addView(row, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(12) })

        noteText = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.muted))
        }
        root.addView(noteText, LinearLayout.LayoutParams(-1, dp(32)).apply { topMargin = dp(4) })

        setContentView(root)
        rootView = root

        showNumber()
        updateScanButtonVisual()
        updateFlashButtonVisual()
        applyTheme()
        applyLanguage()
    }

    private fun isNightNow(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private fun dialCurrent() {
        currentDetectedNumber?.let { detector.openDialer(it) }
    }

    /** Shows the number if there is one, and enables the call button only then. */
    private fun showNumber() {
        val number = currentDetectedNumber
        numberText.text = number ?: getStringRes("no_number")
        numberText.setTextColor(color(if (number != null) R.color.text else R.color.muted))
        val enabled = number != null
        callButton.isEnabled = enabled
        callButton.background = pill(
            color(if (enabled) R.color.accent else R.color.disabled), null, 16
        )
        callButton.setTextColor(color(if (enabled) R.color.on_accent else R.color.on_disabled))
    }

    private fun showLanguageDialog() {
        val languages = AppLanguage.values()
        val items = languages.map { it.displayName }.toTypedArray()
        val currentIndex = languages.indexOf(currentLanguage)

        AlertDialog.Builder(this)
            .setTitle(getStringRes("dialog_title"))
            .setSingleChoiceItems(items, currentIndex) { dialog, which ->
                currentLanguage = languages[which]
                Prefs.setLanguage(this, currentLanguage)
                applyLanguage()
                dialog.dismiss()
            }
            .setNegativeButton(getStringRes("dialog_cancel"), null)
            .show()
    }

    private fun applyLanguage() {
        titleView.text = getStringRes("app_title")
        langButton.text = currentLanguage.code.uppercase()
        themeSwitch.contentDescription = getStringRes("theme_dark")
        noteText.text = getStringRes("note")
        callButton.text = getStringRes("call")
        showNumber()
        updateScanButtonVisual()
        updateFlashButtonVisual()
        statusText.text = if (scanning) {
            if (currentDetectedNumber != null) {
                getStringRes("already_opened", currentDetectedNumber ?: "")
            } else {
                getStringRes("ready")
            }
        } else {
            getStringRes("paused")
        }
    }

    private fun styleSecondary(button: TextView, active: Boolean) {
        val accent = color(R.color.accent)
        button.background = pill(
            color(R.color.surface), if (active) accent else color(R.color.outline), 14
        )
        button.setTextColor(if (active) accent else color(R.color.text))
    }

    private fun updateScanButtonVisual() {
        if (!::scanButton.isInitialized) return
        styleSecondary(scanButton, !scanning)
        scanButton.text = getStringRes(if (scanning) "pause" else "resume")
    }

    private fun updateFlashButtonVisual() {
        if (!::flashButton.isInitialized) return
        styleSecondary(flashButton, isFlashOn)
        flashButton.text = getStringRes(if (isFlashOn) "flash_on" else "flash_off")
    }

    private fun toggleFlash() {
        isFlashOn = !isFlashOn
        if (camera == null) {
            ensureCameraPermission()
        } else {
            camera?.cameraControl?.enableTorch(isFlashOn)
        }
        updateFlashButtonVisual()
    }

    override fun onResume() {
        super.onResume()
        detector.resetHistory()
        if (scanning) {
            statusText.text = if (currentDetectedNumber != null) {
                getStringRes("already_opened", currentDetectedNumber ?: "")
            } else {
                getStringRes("ready")
            }
        }
    }

    private fun ensureCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            cameraProvider = provider
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(analyzerExecutor) { proxy ->
                if (scanning) {
                    detector.analyze(proxy)
                } else {
                    proxy.close()
                }
            }
            try {
                provider.unbindAll()
                camera = provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                if (isFlashOn) {
                    camera?.cameraControl?.enableTorch(true)
                }
                updateScanButtonVisual()
                statusText.text = if (scanning) getStringRes("scan_cont") else getStringRes("paused")
            } catch (e: Exception) {
                statusText.text = getStringRes("cannot_start_cam", e.localizedMessage ?: "")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        if (isFlashOn) {
            camera?.cameraControl?.enableTorch(false)
        }
        cameraProvider?.unbindAll()
        analyzerExecutor.shutdown()
        detector.close()
        super.onDestroy()
    }

    private companion object {
        const val STATE_NUMBER = "state_number"
        const val STATE_SCANNING = "state_scanning"
        const val STATE_FLASH = "state_flash"
    }
}
