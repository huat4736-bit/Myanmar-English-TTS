package com.example.myanmarenglish_tts

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.speech.tts.UtteranceProgressListener
import android.widget.*
import android.graphics.Color
import android.view.ViewGroup
import java.io.File
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var currentLocale = Locale("my", "MM")
    private var selectedGender = "ယောကျ်ားသံ"
    private var availableVoices: List<Voice> = emptyList()

    private lateinit var input: EditText
    private lateinit var language: Spinner
    private lateinit var gender: Spinner
    private lateinit var voiceInfo: TextView
    private lateinit var speed: SeekBar
    private lateinit var pitch: SeekBar
    private lateinit var status: TextView
    private lateinit var speakButton: Button
    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        tts = TextToSpeech(this, this)
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(248, 249, 252))
        }
        fun label(text: String, size: Float = 16f) = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(Color.rgb(35, 45, 65))
            setPadding(0, 12, 0, 6)
        }
        fun addFull(view: android.view.View, height: Int = ViewGroup.LayoutParams.WRAP_CONTENT) {
            page.addView(view, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, height
            ))
        }

        addFull(label("စာသားမှ အသံ", 25f))
        addFull(label("မြန်မာ + English Text-to-Speech"))
        input = EditText(this).apply {
            hint = "အသံပြောင်းလိုသော စာသားကို ဒီမှာ ရေးပါ..."
            minLines = 5
            gravity = android.view.Gravity.TOP
            setPadding(14, 14, 14, 14)
            setBackgroundColor(Color.WHITE)
        }
        addFull(input, 150)

        addFull(label("ဘာသာစကား"))
        language = Spinner(this)
        language.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("မြန်မာ", "English"))
        language.onItemSelectedListener = simpleListener { position ->
            currentLocale = if (position == 0) Locale("my", "MM") else Locale.US
            refreshVoice()
        }
        addFull(language)

        addFull(label("အသံအမျိုးအစား"))
        gender = Spinner(this)
        gender.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("ယောကျ်ားသံ", "မိန်းကလေးသံ"))
        gender.onItemSelectedListener = simpleListener { position ->
            selectedGender = if (position == 0) "ယောကျ်ားသံ" else "မိန်းကလေးသံ"
            chooseVoice()
        }
        addFull(gender)

        voiceInfo = label("အသံအင်ဂျင်ကို စစ်ဆေးနေသည်...")
        addFull(voiceInfo)

        addFull(label("အသံအမြန်နှုန်း"))
        speed = SeekBar(this).apply { max = 150; progress = 75 }
        addFull(speed)
        addFull(label("အသံအနိမ့်အမြင့်"))
        pitch = SeekBar(this).apply { max = 150; progress = 75 }
        addFull(pitch)

        speakButton = Button(this).apply {
            text = "▶ အသံဖွင့်မယ်"
            isEnabled = false
            setOnClickListener { speak() }
        }
        addFull(speakButton)
        val stopButton = Button(this).apply {
            text = "■ ရပ်မယ်"
            setOnClickListener { tts?.stop(); status.text = "အသံရပ်ထားသည်" }
        }
        addFull(stopButton)
        saveButton = Button(this).apply {
            text = "အသံဖိုင် သိမ်းမယ် (WAV)"
            isEnabled = false
            setOnClickListener { saveAudio() }
        }
        addFull(saveButton)
        status = label("စတင်ရန် အသင့်ပြင်နေသည်...")
        addFull(status)

        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun simpleListener(action: (Int) -> Unit) =
        object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?, view: android.view.View?,
                position: Int, id: Long
            ) = action(position)
        }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            ready = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) { runOnUiThread { status.text = "အသံဖွင့်နေသည်..." } }
                override fun onDone(id: String?) { runOnUiThread { status.text = "ပြီးပါပြီ" } }
                override fun onError(id: String?) { runOnUiThread { status.text = "အသံထုတ်ရာတွင် အမှားရှိသည်" } }
            })
            refreshVoice()
            speakButton.isEnabled = true
            saveButton.isEnabled = true
            status.text = "အသင့်ဖြစ်ပါပြီ"
        } else {
            status.text = "ဖုန်း၏ Text-to-Speech engine ကို စတင်မရပါ"
        }
    }

    private fun refreshVoice() {
        if (!ready) return
        val availability = tts?.isLanguageAvailable(currentLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (availability < TextToSpeech.LANG_AVAILABLE) {
            voiceInfo.text = "ဒီဘာသာစကားကို လက်ရှိ TTS engine က မပံ့ပိုးသေးပါ။ TTS voice ကို install လုပ်ပါ။"
            availableVoices = emptyList()
        } else {
            tts?.language = currentLocale
            availableVoices = tts?.voices?.filter { it.locale.language == currentLocale.language }
                ?.sortedBy { it.name } ?: emptyList()
            chooseVoice()
        }
    }

    private fun chooseVoice() {
        if (!ready || availableVoices.isEmpty()) return
        val tokens = if (selectedGender == "ယောကျ်ားသံ")
            listOf("male", "man", "masculine") else listOf("female", "woman", "feminine")
        val match = availableVoices.firstOrNull { voice ->
            tokens.any { voice.name.lowercase().contains(it) }
        }
        if (match != null) {
            tts?.voice = match
            voiceInfo.text = "ရွေးထားသောအသံ: ${match.name}"
        } else {
            val fallback = availableVoices.first()
            tts?.voice = fallback
            voiceInfo.text = "$selectedGender သီးသန့်အသံ မတွေ့ပါ။ ရရှိနိုင်သောအသံ (${fallback.name}) ကို အသုံးပြုနေသည်။"
        }
    }

    private fun applySettings() {
        val rate = 0.5f + (speed.progress / 100f)
        val pitchValue = 0.5f + (pitch.progress / 100f)
        tts?.setSpeechRate(rate)
        tts?.setPitch(pitchValue)
    }

    private fun speak() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "စာသားအရင်ထည့်ပါ", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ready) return
        refreshVoice()
        applySettings()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "preview-${System.currentTimeMillis()}")
    }

    private fun saveAudio() {
        val text = input.text.toString().trim()
        if (text.isEmpty() || !ready) {
            Toast.makeText(this, "စာသားအရင်ထည့်ပါ", Toast.LENGTH_SHORT).show()
            return
        }
        refreshVoice()
        applySettings()
        val out = File(getExternalFilesDir(null), "tts-${System.currentTimeMillis()}.wav")
        val params = Bundle()
        val result = tts?.synthesizeToFile(text, params, out, "save-${System.currentTimeMillis()}")
        if (result == TextToSpeech.SUCCESS) {
            Toast.makeText(this, "ဖိုင်သိမ်းရန် စတင်လိုက်ပါပြီ။ App folder ထဲတွင် WAV ဖိုင်ကို ရှာနိုင်ပါသည်။", Toast.LENGTH_LONG).show()
            status.text = "WAV ဖိုင်: ${out.absolutePath}"
        } else {
            status.text = "ဖိုင်သိမ်းမရပါ။ TTS engine ကို စစ်ဆေးပါ။"
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
