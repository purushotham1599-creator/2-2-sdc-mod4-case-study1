package com.example.backgroundtask

import android.content.Context
import androidx.work.*
import kotlinx.coroutines.delay

class DataWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {

            for (i in 1..5) {
                delay(500)
                setProgress(workDataOf("progress" to i * 20))
            }

            val response = RetrofitInstance.api.getPosts()

            if (response.isSuccessful) {
                val posts = response.body()

                val output = workDataOf(
                    "result" to "Fetched ${posts?.size ?: 0} posts"
                )

                Result.success(output)
            } else {
                Result.failure()
            }

        } catch (e: Exception) {
            Result.failure()
        }
    }
}