package com.jarvis.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.jarvis.app.ai.GeminiClient
import com.jarvis.app.alert.TaskCallActivity
import com.jarvis.app.voice.VoiceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var voiceManager: VoiceManager
    private lateinit var statusText: TextView
    private lateinit var replyText: TextView
    private lateinit var inputBox: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        voiceManager = VoiceManager(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
        }

        val title = TextView(this).apply {
            text = "JARVIS — Amharic / English Assistant"
            textSize = 20f
        }

        statusText = TextView(this).apply {
            text = "ዝግጁ ነው (Ready)"
            setPadding(0, 16, 0, 16)
        }

        inputBox = EditText(this).apply {
            hint = "እዚህ ጻፍ (Amharic, Amharish, English)..."
        }

        val sendBtn = Button(this).apply {
            text = "ላክ (Send to Gemini)"
            setOnClickListener {
                val prompt = inputBox.text.toString().trim()
                if (prompt.isNotEmpty()) {
                    sendToGemini(prompt)
                }
            }
        }

        val voiceBtn = Button(this).apply {
            text = "ድምጽ / Speak"
            setOnClickListener {
                statusText.text = "እያዳመጠ ነው..."
                voiceManager.startListening { spoken ->
                    inputBox.setText(spoken)
                    sendToGemini(spoken)
                }
            }
        }

        val blockerBtn = Button(this).apply {
            text = "Blocker Service ክፈት (Accessibility)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val testCallBtn = Button(this).apply {
            text = "Test Task Call Alert"
            setOnClickListener {
                val intent = Intent(this@MainActivity, TaskCallActivity::class.java).apply {
                    putExtra("task_title", "New Micro-Task Alert")
                    putExtra("task_summary", "አዲስ የemail verification ስራ ተለጥፏል።")
                }
                startActivity(intent)
            }
        }

        replyText = TextView(this).apply {
            text = ""
            setPadding(0, 24, 0, 0)
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(inputBox)
        layout.addView(sendBtn)
        layout.addView(voiceBtn)
        layout.addView(blockerBtn)
        layout.addView(testCallBtn)
        layout.addView(replyText)

        setContentView(layout)
    }

    private fun sendToGemini(prompt: String) {
        statusText.text = "በመጠበቅ ላይ..."
        CoroutineScope(Dispatchers.IO).launch {
            val response = GeminiClient.ask(prompt)
            withContext(Dispatchers.Main) {
                replyText.text = response
                statusText.text = "ተጠናቋል"
                voiceManager.speak(response)
            }
        }
    }

    override fun onDestroy() {
        voiceManager.shutdown()
        super.onDestroy()
    }
}
