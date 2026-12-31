package com.belal.aiscreenpredictor

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.graphics.Typeface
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
            setPadding(28, 30, 28, 30)
        }

        val scroll = ScrollView(this)
        scroll.addView(page)

        val heading = TextView(this).apply {
            text = "AI Screen Predictor"
            textSize = 27f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
        }
        page.addView(heading)

        val intro = TextView(this).apply {
            text = "স্মার্ট অ্যাপ ও গেম বিশ্লেষণকারী"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 25)
        }
        page.addView(intro)

        val label = TextView(this).apply {
            text = "অ্যাপ বা গেমের ধরন নির্বাচন করুন"
            textSize = 16f
        }
        page.addView(label)

        category = Spinner(this)

        val choices = listOf(
            "সাধারণ অ্যাপ",
            "গেম",
            "শিক্ষামূলক অ্যাপ",
            "সোশ্যাল মিডিয়া",
            "ব্যবসায়িক অ্যাপ",
            "বিনোদন অ্যাপ",
            "ফিন্যান্স অ্যাপ",
            "প্রোডাক্টিভিটি অ্যাপ",
            "অন্যান্য"
        )

        category.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            choices
        )

        page.addView(category)

        details = EditText(this).apply {
            hint = "অ্যাপ বা গেমের নাম, কাজ, সমস্যা, সুবিধা ও অন্যান্য তথ্য লিখুন..."
            minLines = 4
            gravity = Gravity.TOP
            textSize = 16f
        }
        page.addView(details)

        val analyze = Button(this).apply {
            text = "বিশ্লেষণ দেখুন"
            textSize = 17f
            setOnClickListener {
                showAnalysis()
            }
        }
        page.addView(analyze)

        resultText = TextView(this).apply {
            text = "এখানে বিশ্লেষণের ফলাফল দেখানো হবে।"
            textSize = 16f
            setPadding(5, 25, 5, 20)
        }
        page.addView(resultText)

        val speak = Button(this).apply {
            text = "বাংলা কণ্ঠে শুনুন"
            setOnClickListener {
                val message = resultText.text.toString()
                if (tts != null) {
                    tts?.speak(
                        message,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "predictor_result"
                    )
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "বাংলা ভয়েস প্রস্তুত হচ্ছে",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        page.addView(speak)

        val stop = Button(this).apply {
            text = "ভয়েস বন্ধ করুন"
            setOnClickListener {
                tts?.stop()
            }
        }
        page.addView(stop)

        val footer = TextView(this).apply {
            text = "AI Screen Predictor | Offline Smart Analysis"
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 25, 0, 5)
        }
        page.addView(footer)

        setContentView(scroll)
    }

    private fun showAnalysis() {

        val kind = category.selectedItem.toString()
        val note = details.text.toString().trim()

        if (note.isBlank()) {
            resultText.text =
                "অনুগ্রহ করে অ্যাপ বা গেম সম্পর্কে কিছু তথ্য লিখুন।"
            return
        }

        val words = note.lowercase(Locale.ROOT)

        var score = 50
        val positives = mutableListOf<String>()
        val problems = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        val positiveWords = listOf(
            "ভালো", "দ্রুত", "সহজ", "নিরাপদ",
            "জনপ্রিয়", "সুন্দর", "সুবিধা",
            "good", "fast", "easy", "secure"
        )

        val negativeWords = listOf(
            "সমস্যা", "ধীর", "বাগ", "ত্রুটি",
            "ক্র্যাশ", "হ্যাং", "খারাপ",
            "slow", "bug", "error", "crash",
            "hang", "problem"
        )

        val foundPositive = positiveWords.filter {
            words.contains(it)
        }

        val foundNegative = negativeWords.filter {
            words.contains(it)
        }

        score += foundPositive.size * 5
        score -= foundNegative.size * 8

        if (foundPositive.isNotEmpty()) {
            positives.add(
                "আপনার তথ্যে কিছু ইতিবাচক দিক পাওয়া গেছে।"
            )
        }

        if (foundNegative.isNotEmpty()) {
            problems.add(
                "আপনার তথ্যে কিছু সম্ভাব্য সমস্যা পাওয়া গেছে।"
            )
        }

        if (note.length > 100) {
            score += 5
            positives.add(
                "আপনি তুলনামূলক বিস্তারিত তথ্য দিয়েছেন।"
            )
        } else {
            suggestions.add(
                "আরও বিস্তারিত তথ্য দিলে বিশ্লেষণ উন্নত হবে।"
            )
        }

        when (kind) {

            "গেম" -> {
                suggestions.add(
                    "গেমের গ্রাফিক্স, কন্ট্রোল ও পারফরম্যান্স পরীক্ষা করুন।"
                )
                suggestions.add(
                    "ব্যবহারকারীদের রিভিউ ও আপডেটের ইতিহাস যাচাই করুন।"
                )
            }

            "শিক্ষামূলক অ্যাপ" -> {
                suggestions.add(
                    "শিক্ষার বিষয়বস্তু, নির্ভুলতা ও শেখার সুবিধা যাচাই করুন।"
                )
            }

            "সোশ্যাল মিডিয়া" -> {
                suggestions.add(
                    "প্রাইভেসি, নিরাপত্তা ও ব্যবহারকারীর অভিজ্ঞতা পরীক্ষা করুন।"
                )
            }

            "ব্যবসায়িক অ্যাপ" -> {
                suggestions.add(
                    "লেনদেন, গ্রাহকসেবা ও তথ্যের নিরাপত্তা যাচাই করুন।"
                )
            }

            "বিনোদন অ্যাপ" -> {
                suggestions.add(
                    "কনটেন্টের মান, বিজ্ঞাপন ও ব্যবহারের সুবিধা পরীক্ষা করুন।"
                )
            }

            "ফিন্যান্স অ্যাপ" -> {
                suggestions.add(
                    "লাইসেন্স, নিরাপত্তা ও আর্থিক লেনদেনের নির্ভরযোগ্যতা যাচাই করুন।"
                )
            }

            "প্রোডাক্টিভিটি অ্যাপ" -> {
                suggestions.add(
                    "কাজের গতি, সময় সাশ্রয় ও ব্যবহারযোগ্যতা যাচাই করুন।"
                )
            }

            else -> {
                suggestions.add(
                    "অ্যাপের ফিচার, নিরাপত্তা ও কার্যকারিতা পরীক্ষা করুন।"
                )
            }
        }

        score = score.coerceIn(0, 100)

        val rating = when {
            score >= 75 -> "তথ্য অনুযায়ী ইতিবাচক ইঙ্গিত"
            score >= 50 -> "মিশ্র ইঙ্গিত"
            else -> "আরও সতর্কভাবে যাচাই প্রয়োজন"
        }

        val positiveResult = if (positives.isEmpty()) {
            "নির্দিষ্ট ইতিবাচক তথ্য পাওয়া যায়নি।"
        } else {
            positives.joinToString("\n")
        }

        val problemResult = if (problems.isEmpty()) {
            "লেখা তথ্যে নির্দিষ্ট কোনো সমস্যা চিহ্নিত হয়নি।"
        } else {
            problems.joinToString("\n")
        }

        val suggestionResult =
            suggestions.joinToString("\n• ", prefix = "• ")

        resultText.text = """
            🧠 SMART ANALYSIS REPORT

            নির্বাচিত ধরন: $kind

            আপনার দেওয়া তথ্য:
            $note

            ━━━━━━━━━━━━━━━

            বিশ্লেষণ স্কোর: $score/100

            সামগ্রিক মূল্যায়ন:
            $rating

            ━━━━━━━━━━━━━━━

            ভালো দিক:
            $positiveResult

            সম্ভাব্য সমস্যা:
            $problemResult

            উন্নতির পরামর্শ:
            $suggestionResult

            ━━━━━━━━━━━━━━━

            সতর্কতা:
            এই ফলাফল আপনার লেখা তথ্যের
            ভিত্তিতে নিয়মভিত্তিক বিশ্লেষণ।
            এটি প্রকৃত AI পূর্বাভাস নয়।
            চূড়ান্ত সিদ্ধান্তের আগে যাচাই করুন।
        """.trimIndent()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {

            val bangla = Locale("bn", "BD")
            var result = tts?.setLanguage(bangla)

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                result = tts?.setLanguage(Locale("bn", "IN"))
            }

            tts?.setSpeechRate(0.9f)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
