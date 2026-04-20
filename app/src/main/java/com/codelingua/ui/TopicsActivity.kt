package com.codelingua.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codelingua.R
import com.codelingua.utils.animateEntranceFadeSlide
import com.google.android.material.card.MaterialCardView
import org.json.JSONObject

class TopicsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topics)

        val selectedLanguage = intent.getStringExtra(EXTRA_LANGUAGE).orEmpty()
        val subtitle = if (selectedLanguage.isBlank()) {
            getString(R.string.topics_subtitle_default)
        } else {
            getString(R.string.topics_subtitle_for_language, selectedLanguage)
        }

        findViewById<TextView>(R.id.tvTopicsSubtitle).text = subtitle
        findViewById<MaterialCardView>(R.id.topicsHeaderCard).animateEntranceFadeSlide(0)
        setupTopicsList(selectedLanguage)
    }

    private fun setupTopicsList(language: String) {
        val topics = loadTopicsForLanguage(language)
        val recyclerView = findViewById<RecyclerView>(R.id.rvTopics)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = TopicAdapter(topics) { topic ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_LANGUAGE, language)
                putExtra(DetailActivity.EXTRA_TITLE, topic.title)
                putExtra(DetailActivity.EXTRA_DESCRIPTION, topic.description)
                putExtra(DetailActivity.EXTRA_CODE, topic.code)
            }
            startActivity(intent)
        }
        recyclerView.scheduleLayoutAnimation()
    }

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

    companion object {
        const val EXTRA_LANGUAGE = "extra_language"
    }
}

private data class TopicItem(
    val title: String,
    val description: String,
    val code: String
)

private class TopicAdapter(
    private val topics: List<TopicItem>,
    private val onClick: (TopicItem) -> Unit
) : RecyclerView.Adapter<TopicAdapter.TopicViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopicViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_topic, parent, false)
        return TopicViewHolder(view)
    }

    override fun onBindViewHolder(holder: TopicViewHolder, position: Int) {
        holder.bind(topics[position], onClick)
    }

    override fun getItemCount(): Int = topics.size

    class TopicViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleView: TextView = itemView.findViewById(R.id.tvTopicTitle)
        private val descriptionView: TextView = itemView.findViewById(R.id.tvTopicDescription)

        fun bind(topic: TopicItem, onClick: (TopicItem) -> Unit) {
            titleView.text = topic.title
            descriptionView.text = topic.description
            itemView.setOnClickListener { onClick(topic) }
        }
    }
}
