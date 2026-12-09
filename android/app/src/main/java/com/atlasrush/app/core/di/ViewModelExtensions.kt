package com.atlasrush.app.core.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.atlasrush.app.AtlasRushApp

/** Atajo para que las factories de los ViewModel lleguen al [AppContainer]. */
val CreationExtras.appContainer: AppContainer
    get() = (this[APPLICATION_KEY] as AtlasRushApp).container
