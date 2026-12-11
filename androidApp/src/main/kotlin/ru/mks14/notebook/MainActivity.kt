package ru.mks14.notebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.koin.core.context.GlobalContext
import ru.mks14.notebook.platform.ExportManagerImpl
import ru.mks14.notebook.ui.App

class MainActivity : ComponentActivity() {



    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val exportManager = GlobalContext.get().get<ExportManagerImpl>()
        exportManager.attachLauncher(
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                exportManager.onActivityResult(result.resultCode, result.data)
            }
        )
        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}