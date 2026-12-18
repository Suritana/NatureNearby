package com.example.naturenearby.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.naturenearby.R
import com.example.naturenearby.domain.model.AppError
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Человекочитаемый текст ошибки для UI. */
@Composable
fun AppError.message(): String = when (this) {
    AppError.NoNetwork -> stringResource(R.string.error_no_network)
    AppError.RateLimited -> stringResource(R.string.error_rate_limited)
    is AppError.Http -> stringResource(R.string.error_http, code)
    AppError.Parsing -> stringResource(R.string.error_parsing)
    is AppError.Unknown -> stringResource(R.string.error_unknown)
}

private val displayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

/** "2024-05-12" -> "12.05.2024". Если формат неожиданный, возвращаем строку как есть. */
fun formatDate(iso: String?): String? = iso?.let {
    runCatching { LocalDate.parse(it).format(displayFormatter) }.getOrDefault(it)
}
