# CodeLingua — project report code appendix

Use this file to copy sections into your report’s **Code** area. Each block is self-contained; remove section titles if your template only allows raw code.

---

## 1. Application entry and activities (`AndroidManifest.xml`)

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.CodeLingua">

        <activity
            android:name=".ui.QuizActivity"
            android:exported="false" />
        <activity
            android:name=".ui.OutputQuestionActivity"
            android:exported="false" />
        <activity
            android:name=".ui.DetailActivity"
            android:exported="false" />
        <activity
            android:name=".ui.TopicsActivity"
            android:exported="false" />
        <activity
            android:name=".ui.MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

    </application>

</manifest>
```

---

## 2. Home screen: navigation, quizzes, progress (`MainActivity.kt`)

```kotlin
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
                startActivity(
                    Intent(this, TopicsActivity::class.java).apply {
                        putExtra(TopicsActivity.EXTRA_LANGUAGE, language)
                    }
                )
            }
        }
    }
}
```

---

## 3. Topic list from JSON assets + RecyclerView (`TopicsActivity.kt`)

```kotlin
private fun loadTopicsForLanguage(language: String): List<TopicItem> {
    if (language.isBlank()) return emptyList()
    val fileName = when (language) {
        "Java" -> "java.json"
        "Python" -> "python.json"
        "Kotlin" -> "kotlin.json"
        "C++" -> "cpp.json"
        "C" -> "c.json"
        else -> return emptyList()
    }
    return try {
        val jsonText = assets.open(fileName).bufferedReader().use { it.readText() }
        val root = JSONObject(jsonText)
        val topicsArray = root.getJSONArray("topics")
        List(topicsArray.length()) { index ->
            val item = topicsArray.getJSONObject(index)
            TopicItem(
                title = item.optString("title"),
                description = item.optString("description"),
                code = item.optString("code")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun setupTopicsList(language: String) {
    val topics = loadTopicsForLanguage(language)
    val recyclerView = findViewById<RecyclerView>(R.id.rvTopics)
    recyclerView.layoutManager = LinearLayoutManager(this)
    recyclerView.adapter = TopicAdapter(topics) { topic ->
        startActivity(
            Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_LANGUAGE, language)
                putExtra(DetailActivity.EXTRA_TITLE, topic.title)
                putExtra(DetailActivity.EXTRA_DESCRIPTION, topic.description)
                putExtra(DetailActivity.EXTRA_CODE, topic.code)
            }
        )
    }
    recyclerView.scheduleLayoutAnimation()
}
```

---

## 4. Topic completion persistence (`TopicProgressRepository.kt`)

```kotlin
package com.codelingua.data

import android.content.Context
import org.json.JSONObject
import java.util.HashSet

object TopicProgressRepository {

    private const val PREFS_NAME = "topic_progress"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun completedKey(language: String) = "completed_topics_$language"

    fun loadTopicTitles(context: Context, language: String): List<String> {
        val fileName = assetFileForLanguage(language) ?: return emptyList()
        return try {
            val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val root = JSONObject(jsonText)
            val topicsArray = root.getJSONArray("topics")
            List(topicsArray.length()) { i ->
                topicsArray.getJSONObject(i).optString("title")
            }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun markTopicCompleted(context: Context, language: String, topicTitle: String) {
        if (language.isBlank() || topicTitle.isBlank()) return
        val key = completedKey(language)
        val existing = prefs(context).getStringSet(key, null)?.toMutableSet() ?: mutableSetOf()
        existing.add(topicTitle)
        prefs(context).edit().putStringSet(key, HashSet(existing)).apply()
    }

    fun getCompletedCount(context: Context, language: String, currentTitles: Set<String>): Int {
        val key = completedKey(language)
        val stored = prefs(context).getStringSet(key, emptySet()) ?: emptySet()
        return stored.count { it in currentTitles }
    }
}
```

---

## 5. Topic detail screen + marking read (`DetailActivity.kt`)

```kotlin
package com.codelingua.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.codelingua.R
import com.codelingua.data.TopicProgressRepository

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val language = intent.getStringExtra(EXTRA_LANGUAGE).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val description = intent.getStringExtra(EXTRA_DESCRIPTION).orEmpty()
        val code = intent.getStringExtra(EXTRA_CODE).orEmpty()

        if (language.isNotBlank() && title.isNotBlank()) {
            TopicProgressRepository.markTopicCompleted(this, language, title)
        }

        findViewById<TextView>(R.id.tvDetailTitle).text =
            title.ifBlank { getString(R.string.detail_title) }
        findViewById<TextView>(R.id.tvDetailDescription).text =
            description.ifBlank { getString(R.string.topic_not_found) }
        findViewById<TextView>(R.id.tvDetailCode).text =
            code.ifBlank { getString(R.string.topic_code_not_available) }
    }

    companion object {
        const val EXTRA_LANGUAGE = "extra_language"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_DESCRIPTION = "extra_description"
        const val EXTRA_CODE = "extra_code"
    }
}
```

---

## 6. Multiple-choice quiz from `quiz.json` (`QuizActivity.kt` — load + answer check)

```kotlin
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

private fun onOptionSelected(selected: String) {
    awaitingNext = true
    val q = questions[currentIndex]
    val correct = q.answer
    val isCorrect = selected == correct
    if (isCorrect) score++
    // UI: disable options, highlight correct/wrong, show feedback…
}

companion object {
    const val EXTRA_LANGUAGE = "extra_language"
    private const val ASSET_QUIZ = "quiz.json"
}
```

---

## 7. Output / trace quiz from `output_quiz.json` (`OutputQuestionActivity.kt`)

```kotlin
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

companion object {
    const val EXTRA_LANGUAGE = "extra_language"
    private const val ASSET_FILE = "output_quiz.json"
}
```

---

## 8. UI entrance animation helper (`Extensions.kt`)

```kotlin
package com.codelingua.utils

import android.view.View
import android.view.animation.DecelerateInterpolator

fun View.animateEntranceFadeSlide(index: Int, baseDelayMs: Long = 36L) {
    val dy = 10f * resources.displayMetrics.density
    alpha = 0f
    translationY = dy
    animate()
        .alpha(1f)
        .translationY(0f)
        .setDuration(260L)
        .setStartDelay(index * baseDelayMs)
        .setInterpolator(DecelerateInterpolator())
        .start()
}
```

---

## 9. Main layout excerpt — ConstraintLayout + CTAs (`activity_main.xml`)

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurface">

    <TextView
        android:id="@+id/tvHeader"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="@string/languages_title"
        android:textSize="24sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btnQuickOutputQuiz"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="@string/output_quiz_cta"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvSubHeader" />

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btnTopicQuiz"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="@string/quiz_mcq_cta"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/btnQuickOutputQuiz" />

    <LinearLayout
        android:id="@+id/languageCardContainer"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:orientation="vertical"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/btnTopicQuiz" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

*(Full `activity_main.xml` is under `app/src/main/res/layout/activity_main.xml` if your report needs the complete UI tree.)*
