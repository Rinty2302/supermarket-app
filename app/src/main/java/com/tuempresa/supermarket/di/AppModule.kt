package com.tuempresa.supermarket.di

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import com.tuempresa.supermarket.data.repository.AccountingRepositoryImpl
import com.tuempresa.supermarket.data.repository.ProductRepositoryImpl
import com.tuempresa.supermarket.domain.repository.AccountingRepository
import com.tuempresa.supermarket.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindAccountingRepository(
        accountingRepositoryImpl: AccountingRepositoryImpl
    ): AccountingRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        productRepositoryImpl: ProductRepositoryImpl
    ): ProductRepository

    companion object {
        @Provides
        @Singleton
        fun provideFirestore(): FirebaseFirestore {
            return Firebase.firestore
        }

        @Provides
        @Singleton
        fun provideStorage(): FirebaseStorage {
            return Firebase.storage
        }
    }
}
