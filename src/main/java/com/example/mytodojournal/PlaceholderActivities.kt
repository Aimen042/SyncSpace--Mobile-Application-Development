package com.example.mytodojournal

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class JournalHomePlaceholderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Journal Home - Coming Soon"
            textSize = 20f
            setPadding(50, 50, 50, 50)
        }
        setContentView(tv)
    }
}
