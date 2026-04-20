package com.codelingua.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.codelingua.R
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class OutputQuestionActivity : AppCompatActivity() {

    private var answered = false
    private lateinit var optionButtons: List<MaterialButton>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_output_question)

        val language = intent.getStringExtra(EXTRA_LANGUAGE).orEmpty()
        findViewById<TextView>(R.id.tvOutputQuizLanguage).text =
            getString(
                R.string.output_quiz_language_label,
                language.ifBlank { getString(R.string.output_quiz_unknown_language) }
            )

        optionButtons = listOf(
            findViewById(R.id.btnOption0),
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3)
        )

        val quiz = loadQuizForLanguage(language)
        if (quiz == null) {
            findViewById<TextView>(R.id.tvCodeSnippet).text = getString(R.string.output_quiz_load_error)
            findViewById<TextView>(R.id.tvOutputQuestion).text = getString(R.string.output_quiz_load_error)
            optionButtons.forEach { it.visibility = android.view.View.GONE }
            return
        }

        findViewById<TextView>(R.id.tvCodeSnippet).text = quiz.codeSnippet
        findViewById<TextView>(R.id.tvOutputQuestion).text =
            quiz.question.ifBlank { getString(R.string.output_quiz_default_question) }

        val options = quiz.options
        val strokePx = resources.getDimensionPixelSize(R.dimen.output_quiz_stroke_width)
        optionButtons.forEachIndexed { index, button ->
            if (index < options.size) {
                button.text = options[index]
                button.visibility = android.view.View.VISIBLE
                button.strokeWidth = strokePx
                button.setOnClickListener {
                    if (answered) return@setOnClickListener
                    answered = true
                    applyAnswerHighlight(options[index], quiz.correctAnswer)
                }
            } else {
                button.visibility = android.view.View.GONE
            }
        }
    }

    private fun applyAnswerHighlight(selected: String, correct: String) {
        val correctStroke = ContextCompat.getColor(this, R.color.quiz_answer_correct)
        val wrongStroke = ContextCompat.getColor(this, R.color.quiz_answer_wrong)
        val outline = ContextCompat.getColor(this, R.color.outline)
        val correctFill = ContextCompat.getColor(this, R.color.quiz_correct_fill)
        val wrongFill = ContextCompat.getColor(this, R.color.quiz_wrong_fill)
        val strokePx = resources.getDimensionPixelSize(R.dimen.output_quiz_stroke_width)

        optionButtons.forEach { button ->
            button.isEnabled = false
            val label = button.text.toString()
            when {
                label == correct -> {
                    button.strokeColor = ColorStateList.valueOf(correctStroke)
                    button.strokeWidth = strokePx
                    button.backgroundTintList = ColorStateList.valueOf(correctFill)
                }
                label == selected && selected != correct -> {
                    button.strokeColor = ColorStateList.valueOf(wrongStroke)
                    button.strokeWidth = strokePx
                    button.backgroundTintList = ColorStateList.valueOf(wrongFill)
                }
                else -> {
                    button.strokeColor = ColorStateList.valueOf(outline)
                }
            }
        }
    }

    private fun loadQuizForLanguage(language: String): OutputQuizItem? {
        if (language.isBlank()) return null
        return try {
            val jsonText = assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            val root = JSONObject(jsonText)
            val quizzes = root.getJSONArray("quizzes")
            for (i in 0 until quizzes.length()) {
                val obj = quizzes.getJSONObject(i)
                if (obj.optString("language") == language) {
                    val optionsJson = obj.getJSONArray("options")
                    val options = mutableListOf<String>()
                    for (j in 0 until optionsJson.length()) {
                        options.add(optionsJson.getString(j))
                    }
                    if (options.size != 4) return null
                    return OutputQuizItem(
                        codeSnippet = obj.optString("codeSnippet"),
                        question = obj.optString("question"),
                        options = options,
                        correctAnswer = obj.optString("correctAnswer")
                    )
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private data class OutputQuizItem(
        val codeSnippet: String,
        val question: String,
        val options: List<String>,
        val correctAnswer: String
    )

    companion object {
        const val EXTRA_LANGUAGE = "extra_language"
        private const val ASSET_FILE = "output_quiz.json"
    }
}
