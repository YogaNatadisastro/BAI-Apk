package com.project.bai_app.ui.result

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.bai_app.di.injection.Injection
import com.project.bai_app.di.model.repo.MainRepository

class ResultViewModelFactory(private val repo: MainRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ResultViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ResultViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

    companion object {
        @Volatile
        private var instance: ResultViewModelFactory? = null

        fun getInstance(context: Context): ResultViewModelFactory {
            return instance ?: synchronized(this) {
                val repo = Injection.provideRepo(context)
                instance ?: ResultViewModelFactory(repo).also { instance = it }
            }
        }
    }
}
