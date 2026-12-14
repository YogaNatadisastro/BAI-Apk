package com.project.bai_app.ui.adminPage.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.bai_app.di.injection.Injection
import com.project.bai_app.di.model.repo.MainRepository

class HomeViewModelFactory(private val repo: MainRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

    companion object {
        @Volatile
        private var instance: HomeViewModelFactory? = null

        fun getInstance(context: Context): HomeViewModelFactory {
            return instance ?: synchronized(this) {
                val repo = Injection.provideRepo(context)
                instance ?: HomeViewModelFactory(repo).also { instance = it }
            }
        }
    }
}
