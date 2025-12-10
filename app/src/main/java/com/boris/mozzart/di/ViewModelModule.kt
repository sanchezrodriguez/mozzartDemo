package com.boris.mozzart.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import com.boris.mozzart.ui.main.mozzart.MozzartViewModel


val viewModelModule = module {
    viewModelOf(::MozzartViewModel)
}