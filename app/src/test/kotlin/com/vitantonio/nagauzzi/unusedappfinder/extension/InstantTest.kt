package com.vitantonio.nagauzzi.unusedappfinder.extension

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant

class InstantTest {
    @Test
    @DisplayName("5か月を引けば、年をまたいで5か月前の同じ日時になる")
    fun subtractsMonthsAcrossYears() {
        // Given
        val instant = Instant.parse("2023-05-12T09:49:20Z")

        // When
        val result = instant.minusMonths(5)

        // Then
        assertEquals(Instant.parse("2022-12-12T09:49:20Z"), result)
    }

    @Test
    @DisplayName("時刻を1日の始まりに戻せば、同じ日の0時ちょうどになる")
    fun resetsTimeToStartOfDay() {
        // Given
        val instant = Instant.parse("2023-05-12T09:49:20Z")

        // When
        val result = instant.resetTimeToStartOfDay()

        // Then
        assertEquals(Instant.parse("2023-05-12T00:00:00.000Z"), result)
    }

    @Test
    @DisplayName("時刻を1日の終わりに進めれば、同じ日の最後の1ミリ秒になる")
    fun resetsTimeToEndOfDay() {
        // Given
        val instant = Instant.parse("2023-05-12T09:49:20Z")

        // When
        val result = instant.resetTimeToEndOfDay()

        // Then
        assertEquals(Instant.parse("2023-05-12T23:59:59.999Z"), result)
    }

    @Test
    @DisplayName("日付を月の初日に戻せば、時刻はそのままで同じ月の1日になる")
    fun resetsDateToStartDayOfMonth() {
        // Given
        val instant = Instant.parse("2023-05-12T09:49:20Z")

        // When
        val result = instant.resetDateToStartDayOfMonth()

        // Then
        assertEquals(Instant.parse("2023-05-01T09:49:20Z"), result)
    }

    @Test
    @DisplayName("書式を渡せば、その書式の日付の文字列になる")
    fun formatsDateWithPattern() {
        // Given
        val instant = Instant.parse("2023-05-12T09:49:20Z")

        // When
        val result = instant.getString("yyyy/MM/dd")

        // Then
        assertEquals("2023/05/12", result)
    }
}
