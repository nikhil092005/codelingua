package com.codelingua.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.codelingua.R
import com.codelingua.data.TopicProgressRepository
import com.codelingua.utils.animateEntranceFadeSlide
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindLanguageCardNavigation()
        bindOutputQuizEntry()
        bindTopicQuizEntry()
        refreshTopicProgressForAllLanguages()
        playMainEntranceAnimations()
    }

    private fun playMainEntranceAnimations() {
        findViewById<TextView>(R.id.tvHeader).animateEntranceFadeSlide(0)
        findViewById<TextView>(R.id.tvSubHeader).animateEntranceFadeSlide(1)
        findViewById<MaterialButton>(R.id.btnQuickOutputQuiz).animateEntranceFadeSlide(2)
        findViewById<MaterialButton>(R.id.btnTopicQuiz).animateEntranceFadeSlide(3)
        val languageList = findViewById<LinearLayout>(R.id.languageCardContainer)
        for (i in 0 until languageList.childCount) {
            languageList.getChildAt(i).animateEntranceFadeSlide(4 + i)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshTopicProgressForAllLanguages()
    }

    private fun refreshTopicProgressForAllLanguages() {
        updateLanguageProgress("Java", R.id.progressTopicsJava, R.id.tvTopicsProgressJava)
        updateLanguageProgress("Python", R.id.progressTopicsPython, R.id.tvTopicsProgressPython)
        updateLanguageProgress("Kotlin", R.id.progressTopicsKotlin, R.id.tvTopicsProgressKotlin)
        updateLanguageProgress("C++", R.id.progressTopicsCpp, R.id.tvTopicsProgressCpp)
        updateLanguageProgress("C", R.id.progressTopicsC, R.id.tvTopicsProgressC)
    }

    private fun updateLanguageProgress(language: String, progressId: Int, labelId: Int) {
        val titles = TopicProgressRepository.loadTopicTitles(this, language)
        val progress = findViewById<LinearProgressIndicator>(progressId)
        val label = findViewById<TextView>(labelId)
        val total = titles.size
        if (total == 0) {
            progress.visibility = View.GONE
            label.visibility = View.GONE
            return
        }
        progress.visibility = View.VISIBLE
        label.visibility = View.VISIBLE
        val completed = TopicProgressRepository.getCompletedCount(this, language, titles.toSet())
        progress.isIndeterminate = false
        progress.max = total
        progress.progress = completed
        label.text = getString(R.string.main_topic_progress_format, completed, total)
    }

    private fun bindTopicQuizEntry() {
        findViewById<MaterialButton>(R.id.btnTopicQuiz).setOnClickListener {
            val languages = arrayOf("Java", "Python", "Kotlin", "C++", "C")
            AlertDialog.Builder(this)
                .setTitle(R.string.quiz_choose_language_title)
                .setItems(languages) { _, which ->
                    val language = languages[which]
                    startActivity(
                        Intent(this, QuizActivity::class.java).apply {
                            putExtra(QuizActivity.EXTRA_LANGUAGE, language)
                        }
                    )
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun bindOutputQuizEntry() {
        findViewById<MaterialButton>(R.id.btnQuickOutputQuiz).setOnClickListener {
            val languages = arrayOf("Java", "Python", "Kotlin", "C++", "C")
            AlertDialog.Builder(this)
                .setTitle(R.string.output_quiz_choose_language_title)
                .setItems(languages) { _, which ->
                    val language = languages[which]
                    startActivity(
                        Intent(this, OutputQuestionActivity::class.java).apply {
                            putExtra(OutputQuestionActivity.EXTRA_LANGUAGE, language)
                        }
                    )
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun bindLanguageCardNavigation() {
        val cardToLanguage = mapOf(
            R.id.cardJava to "Java",
            R.id.cardPython to "Python",
            R.id.cardKotlin to "Kotlin",
            R.id.cardCpp to "C++",
            R.id.cardC to "C"
        )

        cardToLanguage.forEach { (cardId, language) ->
            findViewById<View>(cardId).setOnClickListener {
                val intent = Intent(this, TopicsActivity::class.java).apply {
                    putExtra(TopicsActivity.EXTRA_LANGUAGE, language)
                }
                startActivity(intent)
            }
        }
    }
}
