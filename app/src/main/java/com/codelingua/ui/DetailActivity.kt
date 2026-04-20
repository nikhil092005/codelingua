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
