package com.manish.webviewdemo.di

import com.manish.webviewdemo.data.repo.UrlHistoryRepo
import com.manish.webviewdemo.data.repo.impl.UrlHistoryRepoImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepoModule {

    @Binds
    @Singleton
    abstract fun provideUrlHistoryRepo(urlHistoryRepoImpl: UrlHistoryRepoImpl): UrlHistoryRepo

}