package com.duyundz.testlogic

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var historyInput: EditText
    private lateinit var resultText: TextView
    private lateinit var selfTestResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        historyInput = findViewById(R.id.historyInput)
        resultText = findViewById(R.id.resultText)
        selfTestResult = findViewById(R.id.selfTestResult)

        findViewById<Button>(R.id.addLowButton).setOnClickListener { appendToken("L") }
        findViewById<Button>(R.id.addHighButton).setOnClickListener { appendToken("H") }
        findViewById<Button>(R.id.clearButton).setOnClickListener {
            historyInput.setText("")
            resultText.setText(R.string.result_default)
        }
        findViewById<Button>(R.id.predictButton).setOnClickListener { predict() }
        findViewById<Button>(R.id.selfTestButton).setOnClickListener { runSelfTest() }
    }

    private fun appendToken(token: String) {
        val current = historyInput.text.toString().trim()
        historyInput.setText(if (current.isEmpty()) token else "$current,$token")
    }

    private fun predict() {
        val history = historyInput.text.toString()
            .split(Regex("[,\\s]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val prediction = PredictionEngine.predict(history)
        resultText.text = if (prediction == null) {
            getString(R.string.error_min_sessions, PredictionEngine.MIN_SESSIONS)
        } else {
            getString(R.string.prediction_result, prediction.firstText, prediction.secondText)
        }
    }

    private fun runSelfTest() {
        val summary = SelfTest.run()
        selfTestResult.text = summary.summaryText()
        val color = if (summary.ok) R.color.success else R.color.high
        selfTestResult.setTextColor(resources.getColor(color, theme))
    }
}
