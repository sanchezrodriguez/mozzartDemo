package com.boris.mozzart.di

import com.boris.mozzart.data.repo.MozzartRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val repositoryModule = module {
    factoryOf(::MozzartRepository)
}