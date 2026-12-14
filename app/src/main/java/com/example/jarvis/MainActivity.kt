
package com.example.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var tts: TextToSpeech
    private var languageCode = "mr-IN"
    private val requestAudio = 41
    private val requestSpeech = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFF071426.toInt())
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 30f
            setTextColor(0xFF55DFFF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 15f
            setTextColor(0xFF8FEAFF.toInt())
            gravity = Gravity.CENTER
        }
        val language = Spinner(this)
        language.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("मराठी", "हिंदी", "English"))
        language.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) {
                languageCode = listOf("mr-IN", "hi-IN", "en-IN")[pos]
            }
            override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
        }
        transcript = TextView(this).apply {
            text = "नमस्कार! मी JARVIS आहे. बोलण्यासाठी MIC दाबा."
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val mic = Button(this).apply {
            text = "🎙  TAP TO SPEAK"
            setOnClickListener { startListening() }
        }
        val browser = Button(this).apply {
            text = "OPEN BROWSER"
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")))
            }
        }
        val youtube = Button(this).apply {
            text = "OPEN YOUTUBE"
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com")))
            }
        }
        listOf(title, status, language, transcript, mic, browser, youtube).forEach {
            val lp = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 14, 0, 14) }
            layout.addView(it, lp)
        }
        setContentView(layout)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition is not available on this device"
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS is listening")
        }
        startActivityForResult(intent, requestSpeech)
    }
private fun startListening() {
    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
        != PackageManager.PERMISSION_GRANTED) {
        requestPermissions(
            arrayOf(Manifest.permission.RECORD_AUDIO),
            requestAudio
        )
        return
    }

    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS is listening")
    }

    try {
        startActivityForResult(intent, requestSpeech)
    } catch (e: Exception) {
        status.text = "Voice recognition सुरू होत नाही"
    }
}
    @Deprecated("Activity result API kept minimal for starter compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            transcript.text = "You said: $spoken"
            handleCommand(spoken)
        }
    }

    private fun handleCommand(text: String) {
        val q = text.lowercase(Locale.ROOT)
        val reply = when {
            q.contains("youtube") -> {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com")))
                "YouTube उघडत आहे."
            }
            q.contains("browser") || q.contains("google") -> {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")))
                "Browser उघडत आहे."
            }
            else -> "तुमचा संदेश मिळाला. AI उत्तरांसाठी सुरक्षित backend जोडणे बाकी आहे."
        }
        transcript.text = reply
        speak(reply)
    }

    private fun speak(text: String) {
        if (::tts.isInitialized) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale("mr", "IN")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
