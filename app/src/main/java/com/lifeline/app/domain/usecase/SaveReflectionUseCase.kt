package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Reflection
import com.lifeline.app.domain.repository.ReflectionRepository
import javax.inject.Inject

class SaveReflectionUseCase @Inject constructor(
    private val repository: ReflectionRepository
) {
    suspend operator fun invoke(reflection: Reflection): Long = repository.upsert(reflection)
}
