package cl.puntito.simple_pip_mode

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache

class PipActivity : PipCallbackHelperActivityWrapper() {

    private lateinit var exitReceiver: BroadcastReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("PipActivity", "✅ PipActivity started")

        // Attach FlutterEngine của MainActivity để hiển thị cùng UI
        val engine: FlutterEngine? = FlutterEngineCache.getInstance().get("main_engine_id")
        if (engine != null) {
            Log.d("PipActivity", "🔗 Attached shared FlutterEngine")
            configureFlutterEngine(engine)
        }

        // Vào PiP ngay khi mở
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = SimplePipModePlugin.callbackHelper.buildPipParams()
            enterPictureInPictureMode(params)
        } else {
            enterPictureInPictureMode()
        }

        // Lắng nghe broadcast EXIT_PIP
        exitReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == "cl.puntito.simple_pip_mode.EXIT_PIP") {
                    Log.d("PipActivity", "⏹ Exit broadcast received, finishing PipActivity")
                    finish()
                }
            }
        }
        registerReceiver(exitReceiver, IntentFilter("cl.puntito.simple_pip_mode.EXIT_PIP"))
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)

        if (!isInPictureInPictureMode) {
            Log.d("PipActivity", "⏹ Exiting PiP, finishing PipActivity")
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(exitReceiver)
    }
}
