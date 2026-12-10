package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Reflection
import com.lifeline.app.domain.repository.ReflectionRepository
import java.time.LocalDate
import javax.inject.Inject

class GetReflectionUseCase @Inject constructor(
    private val repository: ReflectionRepository
) {
    suspend operator fun invoke(date: LocalDate): Reflection? = repository.getForDate(date)
}
