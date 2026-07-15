package global.app.globalintelligence

import android.app.ComponentCaller
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import global.app.globalintelligence.ui.GlobalApp
import global.app.globalintelligence.ui.theme.GlobalIntelligenceTheme

class MainActivity : ComponentActivity() {

    private var contentIdState = mutableStateOf<String?>(null)
    private var typeState = mutableStateOf<String?>(null)
    private var userIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK))

        contentIdState.value = intent.getStringExtra("contentId")
        typeState.value = intent.getStringExtra("type")
        userIdState.value = intent.getStringExtra("userId")
        setContent {
            GlobalIntelligenceTheme {
                GlobalApp(
                    contentId = contentIdState.value,
                    type = typeState.value,
                    userId = userIdState.value
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        contentIdState.value = intent.getStringExtra("contentId")
        typeState.value = intent.getStringExtra("type")
        userIdState.value = intent.getStringExtra("userId")
    }
}



//{
//    "project_info": {
//    "project_number": "929089334231",
//    "project_id": "global-intelligence-10a67",
//    "storage_bucket": "global-intelligence-10a67.firebasestorage.app"
//},
//    "client": [
//    {
//        "client_info": {
//        "mobilesdk_app_id": "1:929089334231:android:22c9d78e75ffd620933992",
//        "android_client_info": {
//        "package_name": "global.app.globalintelligence"
//    }
//    },
//        "oauth_client": [
//        {
//            "client_id": "929089334231-9ivbg3qa8g9f4dngnjiohhmcnkdch293.apps.googleusercontent.com",
//            "client_type": 1,
//            "android_info": {
//            "package_name": "global.app.globalintelligence",
//            "certificate_hash": "6ff9d7e96fa826412472f4ee141229cd0ae9f82f"
//        }
//        },
//        {
//            "client_id": "929089334231-3m0d9s99c9h4t31vebhph6oqe5r1ohhu.apps.googleusercontent.com",
//            "client_type": 3
//        }
//        ],
//        "api_key": [
//        {
//            "current_key": "AIzaSyBvQ0cUd5Ec-MJOz6oyv7xKCYc_e-quU8U"
//        }
//        ],
//        "services": {
//        "appinvite_service": {
//        "other_platform_oauth_client": [
//        {
//            "client_id": "929089334231-3m0d9s99c9h4t31vebhph6oqe5r1ohhu.apps.googleusercontent.com",
//            "client_type": 3
//        }
//        ]
//    }
//    }
//    }
//    ],
//    "configuration_version": "1"
//}

