package com.fexed.spacecadetpinball.di

import javax.inject.Qualifier

/** Scope that outlives any screen; used for work that must finish (e.g. score uploads). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
