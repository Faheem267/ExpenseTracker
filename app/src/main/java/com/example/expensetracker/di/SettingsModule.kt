package com.example.expensetracker.di

import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {

    @Binds
    @Singleton
    abstract fun bindCurrencyPreferenceRepository(
        impl: CurrencyPreferenceRepositoryImpl,
    ): CurrencyPreferenceRepository
}
