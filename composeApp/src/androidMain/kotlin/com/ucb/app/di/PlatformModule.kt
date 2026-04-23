package com.ucb.app.di

import com.ucb.app.warehouse.data.AndroidFormRepository
import com.ucb.app.warehouse.domain.FormRepository
import org.koin.dsl.bind
import org.koin.dsl.module

val platformModule = module {
    single { AndroidFormRepository(get()) } bind FormRepository::class
}