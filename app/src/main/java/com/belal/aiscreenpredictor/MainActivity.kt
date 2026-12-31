package com.belal.aiscreenpredictor

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private lateinit var resultText: TextView
    private lateinit var category: Spinner
    private lateinit var details: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            gravity = Gravity.TOP
        }

        val heading = TextView(this).apply {
            text = "AI Screen Predictor"
            textSize = 25f
            gravity = Gravity.CENTER
        }
        page.addView(heading)

        val intro = TextView(this).apply {
            text = "অ্যাপ বা গেমের তথ্য লিখে ডেমো বিশ্লেষণ দেখুন"
            textSize = 16f
            setPadding(0, 18, 0, 18)
        }
        page.addView(intro)

        category = Spinner(this)
        val choices = listOf("সাধারণ অ্যাপ", "গেম", "শিক্ষামূলক অ্যাপ", "সোশ্যাল মিডিয়া", "অন্যান্য")
        category.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, choices)
        page.addView(category)

        details = EditText(this).apply {
            hint = "অ্যাপ/গেম সম্পর্কে লিখুন..."
            minLines = 3
            gravity = Gravity.TOP
        }
        page.addView(details)

        val analyze = Button(this).apply {
            text = "বিশ্লেষণ দেখুন"
            setOnClickListener { showDemoAnalysis() }
        }
        page.addView(analyze)

        resultText = TextView(this).apply {
            text = "এখানে বিশ্লেষণের ফলাফল দেখানো হবে।"
            textSize = 16f
            setPadding(0, 22, 0, 18)
        }
        page.addView(resultText)

        val speak = Button(this).apply {
            text = "বাংলা কণ্ঠে শুনুন"
            setOnClickListener {
                val message = resultText.text.toString()
                tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "predictor_result")
            }
        }
        page.addView(speak)

        setContentView(page)
    }

    private fun showDemoAnalysis() {
        val kind = category.selectedItem.toString()
        val note = details.text.toString().trim()
        resultText.text = if (note.isBlank()) {
            "আপনি $kind নির্বাচন করেছেন। বিশ্লেষণের জন্য অ্যাপ বা গেমের কিছু তথ্য লিখুন। এটি বর্তমানে একটি ডেমো সংস্করণ; বাস্তব AI ভবিষ্যদ্বাণী করে না।"
        } else {
            "নির্বাচিত ধরন: $kind\nআপনার দেওয়া তথ্য: $note\n\nডেমো বিশ্লেষণ: আরও তথ্য সংগ্রহ করে যাচাই করুন। এটি প্রকৃত AI পূর্বাভাস নয়।"
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("bn", "BD")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
