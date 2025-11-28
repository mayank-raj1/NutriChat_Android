package week11.st991708434.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import week11.st991708434.finalproject.navigation.NutriChatNavHost
import week11.st991708434.finalproject.ui.theme.NutriChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriChatTheme {
                NutriChatNavHost()
            }
        }
    }
}
