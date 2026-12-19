package com.duyundz.testlogic

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.duyundz.testlogic.databinding.ActivityMainBinding
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.addLowButton.setOnClickListener { appendToken("L") }
        binding.addHighButton.setOnClickListener { appendToken("H") }
        binding.clearButton.setOnClickListener {
            binding.historyInput.setText("")
            binding.resultText.setText(R.string.result_default)
        }
        binding.predictButton.setOnClickListener { predict() }
        binding.selfTestButton.setOnClickListener { runSelfTest() }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun appendToken(token: String) {
        val current = binding.historyInput.text.toString().trim()
        binding.historyInput.setText(if (current.isEmpty()) token else "$current,$token")
    }

    private fun predict() {
        val history = binding.historyInput.text.toString()
            .split(Regex("[,\\s]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val prediction = PredictionEngine.predict(history)
        binding.resultText.text = if (prediction == null) {
            resources.getQuantityString(
                R.plurals.error_min_sessions,
                PredictionEngine.MIN_SESSIONS,
                PredictionEngine.MIN_SESSIONS
            )
        } else {
            getString(R.string.prediction_result, prediction.firstText, prediction.secondText)
        }
    }

    private fun runSelfTest() {
        binding.selfTestButton.isEnabled = false
        binding.selfTestResult.setText(R.string.self_test_running)
        executor.execute {
            val summary = SelfTest.run()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                binding.selfTestButton.isEnabled = true
                binding.selfTestResult.text = summary.summaryText()
                val color = if (summary.ok) R.color.success else R.color.high
                binding.selfTestResult.setTextColor(getColor(color))
            }
        }
    }
}
