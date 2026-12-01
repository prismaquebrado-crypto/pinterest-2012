package me.pin2012
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    private val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
    private var ok by mutableStateOf(false)
    private val ask = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok = it }
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        ok = checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED
        setContent { App(ok) { ask.launch(perm) } }
    }
}
