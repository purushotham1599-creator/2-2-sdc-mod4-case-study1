package com.example.backgroundtask

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.work.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var button: Button
    private lateinit var textView: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        button = findViewById(R.id.button)
        textView = findViewById(R.id.textView)
        progressBar = findViewById(R.id.progressBar)

        button.setOnClickListener {
            startWork()
        }
    }

    private fun startWork() {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest =
            PeriodicWorkRequestBuilder<DataWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "DataWork",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )

        WorkManager.getInstance(this)
            .getWorkInfoByIdLiveData(workRequest.id)
            .observe(this, Observer { workInfo ->

                if (workInfo != null) {

                    val progress = workInfo.progress.getInt("progress", 0)
                    progressBar.progress = progress

                    if (workInfo.state.isFinished) {
                        val result = workInfo.outputData.getString("result")
                        textView.text = result ?: "Completed"
                    }
                }
            })
    }
}