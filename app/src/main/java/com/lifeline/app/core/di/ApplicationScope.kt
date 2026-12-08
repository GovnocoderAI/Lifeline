package com.lifeline.app.core.di

import javax.inject.Qualifier

/**
 * Qualifier for an application-wide [kotlinx.coroutines.CoroutineScope].
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
