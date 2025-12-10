package com.boris.mozzart.di

import com.boris.mozzart.data.FileCache
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val fileModule = module {
    single<FileCache> {

        FileCache(
            context = androidContext(),
            json = get()
        )
    }
}