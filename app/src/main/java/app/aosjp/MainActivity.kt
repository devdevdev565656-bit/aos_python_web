package app.aosjp

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import app.aosjp.ui.theme.Aosjp2025Theme
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.NavGraph
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.generated.destinations.ProfileScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.NavGraphSpec
import android.webkit.WebViewClient
import android.widget.Toast

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*

import androidx.compose.ui.viewinterop.AndroidView

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : ComponentActivity() {
    inner class WebAppInterface {
        @JavascriptInterface
        fun closeWebView() {
            runOnUiThread {
                finish()  // Close activity, thus closing WebView
            }
        }
    }
    private var serverThread: Thread? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Start Python + Flask
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(this))
        }

        val py = Python.getInstance()
        val module = py.getModule("app")

        startFlaskServer(baseContext)
        enableEdgeToEdge()
        setContent {
            Aosjp2025Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginWebView()

                }
            }
        }
    }
}

@Composable
fun LoginWebView() {
    val context = androidx.compose.ui.platform.LocalContext.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true

                webViewClient = WebViewClient()

                settings.javaScriptEnabled = true
                addJavascriptInterface(WebAppInterface(context as ComponentActivity), "Android")

                // Load Flask server URL (localhost)
                loadUrl("http://127.0.0.1:5000")
            }
        }
    )
}

private fun startFlaskServer(c: Context) {
    try {
        val py = Python.getInstance()
        val flaskModule = py.getModule("flask_server")

        // Start Flask in background thread
        flaskModule.callAttr("run_flask_server")

        // Give server time to start
        Thread.sleep(2000)

        Toast.makeText(c, "Flask server started", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(c, "Error starting Flask: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

class WebAppInterface(
    private val activity: ComponentActivity
) {
    @JavascriptInterface
    fun processCredentials(username: String, password: String) {
        activity.runOnUiThread {
            Log.d("testing123","username:${username}, password:${password}")
            // Call Python function with username and password via Chaquopy
           /* val py = Python.getInstance()
            val pyModule = py.getModule("auth") // Ensure you have auth.py in src/main/python
            val result = pyModule.callAttr("authenticate", username, password)*/
            // Handle result (parse JSON, show Toast, update UI, etc.)
        }
    }

    @JavascriptInterface
    fun closeWebView() {
        activity.runOnUiThread {
            activity.finish()  // Close activity, thus closing WebView
        }
    }
}
@Composable
fun LocalLoginWebView() {
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true


                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            isLoading = true
                        }
                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                        }
                    }

                    // Delay load until server is up
                    scope.launch {
                        withContext(Dispatchers.IO) {
                        //    Thread.sleep(800) // give Flask time to bind
                        }
                        loadUrl("http://127.0.0.1:5000")
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}


@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()

    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    color = Color(0xFFF3F3F3),
                    shape = RoundedCornerShape(4.dp)
                )
        )
    }
}

@Destination<RootGraph>(start = true)  // Start destination
@Composable
fun HomeScreen(
    navigator: DestinationsNavigator
) {
    // UI content...
    // Navigate to Profile with typed args


    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center , horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = "Hello HomeScreen",
            modifier = Modifier.clickable {
                navigator.navigate(
                    ProfileScreenDestination(
                        id = 123,  // 必要引數
                        groupName = "Compose 開發者群組"  // 選用引數
                    )
                )
            }
        )
    }

}
@Destination<RootGraph>
@Composable
fun ProfileScreen(
    navigator: DestinationsNavigator,
    id: Int,                // Required arg
    groupName: String?,     // Optional arg
    isOwnUser: Boolean = false  // Optional with default
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center , horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = "Hello ProfileScreen",
            modifier = Modifier.clickable {
                navigator.popBackStack()
            }

        )
    }

    // UI content using args...
}
/*@Composable
fun App() {
    val navController = rememberNavController()  // Optional for advanced use

    DestinationsNavHost(
        navGraph = NavGraphs.root,  // Your generated root graph
        navController = navController  // If needed
    ) {
        // Your app's UI starts here; destinations are handled automatically
    }
}*/


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Aosjp2025Theme {
        Greeting("Android")
    }
}