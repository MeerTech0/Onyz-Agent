package com.onyz.agent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.onyz.agent.data.Store
import com.onyz.agent.ui.App
import com.onyz.agent.ui.OnyzAgentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Store.init(applicationContext)
        setContent { OnyzAgentTheme { App() } }
    }
}
