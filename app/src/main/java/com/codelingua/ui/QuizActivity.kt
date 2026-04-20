package com.codelingua.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.codelingua.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import org.json.JSONObject

class QuizActivity : AppCompatActivity() {

    private lateinit var optionButtons: List<MaterialButton>
    private lateinit var tvQuestion: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var btnNext: MaterialButton
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: LinearProgressIndicator
    private lateinit var cardHeader: com.google.android.material.card.MaterialCardView
    private lateinit var cardQuestion: com.google.android.material.card.MaterialCardView
    private lateinit var cardResult: com.google.android.material.card.MaterialCardView
    private lateinit var tvResultScore: TextView

    private var questions: List<Mcq> = emptyList()
    private var currentIndex = 0
    private var score = 0
    private var awaitingNext = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        val language = intent.getStringExtra(EXTRA_LANGUAGE).orEmpty()
        findViewById<TextView>(R.id.tvQuizLanguage).text = getString(
            R.string.quiz_language_label,
            language.ifBlank { getString(R.string.output_quiz_unknown_language) }
        )

        tvQuestion = findViewById(R.id.tvQuizQuestion)
        tvFeedback = findViewById(R.id.tvQuizFeedback)
        btnNext = findViewById(R.id.btnQuizNext)
        tvProgress = findViewById(R.id.tvQuizProgress)
        progressBar = findViewById(R.id.progressQuiz)
        cardHeader = findViewById(R.id.cardQuizHeader)
        cardQuestion = findViewById(R.id.cardQuizQuestion)
        cardResult = findViewById(R.id.cardQuizResult)
        tvResultScore = findViewById(R.id.tvQuizResultScore)

        optionButtons = listOf(
            findViewById(R.id.btnQuizOption0),
            findViewById(R.id.btnQuizOption1),
            findViewById(R.id.btnQuizOption2),
            findViewById(R.id.btnQuizOption3)
        )

        questions = loadMcqsForLanguage(language)
        if (questions.isEmpty()) {
            tvQuestion.text = getString(R.string.quiz_load_error)
            optionButtons.forEach { it.visibility = View.GONE }
            btnNext.visibility = View.GONE
            tvProgress.text = ""
            progressBar.visibility = View.GONE
            tvFeedback.visibility = View.GONE
            return
        }

        btnNext.setOnClickListener { onNextClicked() }
        findViewById<MaterialButton>(R.id.btnQuizRetry).setOnClickListener { restartQuiz() }
        findViewById<MaterialButton>(R.id.btnQuizDone).setOnClickListener { finish() }

        optionButtons.forEach { btn ->
            btn.setOnClickListener { v ->
                if (awaitingNext) return@setOnClickListener
                onOptionSelected((v as MaterialButton).text.toString())
            }
        }

        showQuestionState()
    }

    private fun restartQuiz() {
        currentIndex = 0
        score = 0
        awaitingNext = false
        cardResult.visibility = View.GONE
        cardQuestion.visibility = View.VISIBLE
        cardHeader.visibility = View.VISIBLE
        progressBar.visibility = View.VISIBLE
        optionButtons.forEach { it.visibility = View.VISIBLE }
        showQuestionState()
    }

    private fun showQuestionState() {
        awaitingNext = false
        tvFeedback.visibility = View.GONE
        btnNext.visibility = View.GONE
        resetOptionButtons()

        val q = questions[currentIndex]
        tvQuestion.text = q.question
        tvProgress.text = getString(
            R.string.quiz_progress,
            currentIndex + 1,
            questions.size
        )
        progressBar.isIndeterminate = false
        progressBar.max = questions.size
        progressBar.progress = currentIndex + 1

        q.options.forEachIndexed { index, text ->
            if (index < optionButtons.size) {
                optionButtons[index].text = text
                optionButtons[index].visibility = View.VISIBLE
            }
        }
    }

    private fun resetOptionButtons() {
        val outline = ContextCompat.getColor(this, R.color.outline)
        val strokePx = resources.getDimensionPixelSize(R.dimen.output_quiz_stroke_width)
        optionButtons.forEach { btn ->
            btn.isEnabled = true
            btn.strokeColor = ColorStateList.valueOf(outline)
            btn.strokeWidth = strokePx
            btn.backgroundTintList = ColorStateList.valueOf(0x00000000)
        }
    }

    private fun onOptionSelected(selected: String) {
        awaitingNext = true
        val q = questions[currentIndex]
        val correct = q.answer
        val isCorrect = selected == correct
        if (isCorrect) score++

        val correctStroke = ContextCompat.getColor(this, R.color.quiz_answer_correct)
        val wrongStroke = ContextCompat.getColor(this, R.color.quiz_answer_wrong)
        val outline = ContextCompat.getColor(this, R.color.outline)
        val correctFill = ContextCompat.getColor(this, R.color.quiz_correct_fill)
        val wrongFill = ContextCompat.getColor(this, R.color.quiz_wrong_fill)
        val strokePx = resources.getDimensionPixelSize(R.dimen.output_quiz_stroke_width)

        optionButtons.forEach { btn ->
            btn.isEnabled = false
            val label = btn.text.toString()
            when {
                label == correct -> {
                    btn.strokeColor = ColorStateList.valueOf(correctStroke)
                    btn.strokeWidth = strokePx
                    btn.backgroundTintList = ColorStateList.valueOf(correctFill)
                }
                label == selected && !isCorrect -> {
                    btn.strokeColor = ColorStateList.valueOf(wrongStroke)
                    btn.strokeWidth = strokePx
                    btn.backgroundTintList = ColorStateList.valueOf(wrongFill)
                }
                else -> btn.strokeColor = ColorStateList.valueOf(outline)
            }
        }

        tvFeedback.text = if (isCorrect) {
            getString(R.string.quiz_feedback_correct)
        } else {
            getString(R.string.quiz_feedback_wrong, correct)
        }
        tvFeedback.visibility = View.VISIBLE
        btnNext.visibility = View.VISIBLE
        if (currentIndex == questions.lastIndex) {
            btnNext.text = getString(R.string.quiz_see_results)
        } else {
            btnNext.text = getString(R.string.quiz_next)
        }
    }

    private fun onNextClicked() {
        if (currentIndex >= questions.lastIndex) {
            showResultState()
        } else {
            currentIndex++
            showQuestionState()
        }
    }

    private fun showResultState() {
        cardQuestion.visibility = View.GONE
        progressBar.visibility = View.GONE
        tvProgress.text = getString(R.string.quiz_finished)
        cardResult.visibility = View.VISIBLE
        tvResultScore.text = getString(R.string.quiz_result_score, score, questions.size)
    }

    private fun loadMcqsForLanguage(language: String): List<Mcq> {
        if (language.isBlank()) return emptyList()
        return try {
            val jsonText = assets.open(ASSET_QUIZ).bufferedReader().use { it.readText() }
            val root = JSONObject(jsonText)
            val quizzes = root.getJSONArray("quizzes")
            for (i in 0 until quizzes.length()) {
                val group = quizzes.getJSONObject(i)
                if (group.optString("language") != language) continue
                val mcqs = group.getJSONArray("mcqs")
                val list = mutableListOf<Mcq>()
                for (j in 0 until mcqs.length()) {
                    val o = mcqs.getJSONObject(j)
                    val opts = o.getJSONArray("options")
                    val options = List(opts.length()) { idx -> opts.getString(idx) }
                    if (options.size != 4) continue
                    list.add(
                        Mcq(
                            question = o.optString("question"),
                            options = options,
                            answer = o.optString("answer")
                        )
                    )
                }
                return list
            }
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private data class Mcq(
        val question: String,
        val options: List<String>,
        val answer: String
    )

    companion object {
        const val EXTRA_LANGUAGE = "extra_language"
        private const val ASSET_QUIZ = "quiz.json"
    }
}
