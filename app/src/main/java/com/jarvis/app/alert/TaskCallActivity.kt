package com.jarvis.app.alert

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.jarvis.app.voice.VoiceManager

class TaskCallActivity : AppCompatActivity() {

    private lateinit var voiceManager: VoiceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = intent.getStringExtra("task_title") ?: "JARVIS Task Alert"
        val summary = intent.getStringExtra("task_summary") ?: "አዲስ ስራ ተገኝቷል።"

        voiceManager = VoiceManager(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 120, 56, 56)
        }

        val titleView = TextView(this).apply {
            text = "📞 $title"
            textSize = 24f
        }

        val summaryView = TextView(this).apply {
            text = summary
            textSize = 18f
            setPadding(0, 24, 0, 48)
        }

        val speakBtn = Button(this).apply {
            text = "ድጋሚ አንብብ (Speak Again)"
            setOnClickListener { voiceManager.speak(summary) }
        }

        val dismissBtn = Button(this).apply {
            text = "ዝጋ (Dismiss)"
            setOnClickListener { finish() }
        }

        layout.addView(titleView)
        layout.addView(summaryView)
        layout.addView(speakBtn)
        layout.addView(dismissBtn)

        setContentView(layout)

        // Lock screen ላይ ሲከፈት ማጠቃለያውን በድምጽ እንዲያነብ
        window.decorView.postDelayed({
            voiceManager.speak("$title. $summary")
        }, 700)
    }

    override fun onDestroy() {
        voiceManager.shutdown()
        super.onDestroy()
    }
}
