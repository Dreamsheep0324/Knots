package com.tang.prm.data.repository

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.ThemeMode
import org.junit.jupiter.api.Test

class SettingsRepositoryImplTest {

    @Test
    fun keyThemeMode_hasCorrectName() {
        assertThat(SettingsRepositoryImpl.KEY_THEME_MODE.name).isEqualTo("theme_mode")
    }

    @Test
    fun keyAppearanceSkin_hasCorrectName() {
        assertThat(SettingsRepositoryImpl.KEY_APPEARANCE_SKIN.name).isEqualTo("appearance_skin")
    }

    @Test
    fun keyAiGender_hasCorrectName() {
        assertThat(SettingsRepositoryImpl.KEY_AI_GENDER.name).isEqualTo("ai_gender")
    }

    @Test
    fun keyAiBirthDate_hasCorrectName() {
        assertThat(SettingsRepositoryImpl.KEY_AI_BIRTH_DATE.name).isEqualTo("ai_birth_date")
    }

    @Test
    fun themeMode_enumHasExpectedValues() {
        assertThat(ThemeMode.entries).containsExactly(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM).inOrder()
    }

    @Test
    fun appearanceSkin_enumHasExpectedValues() {
        assertThat(AppearanceSkin.entries)
            .containsExactly(AppearanceSkin.CLASSIC, AppearanceSkin.GALLERY).inOrder()
    }

    @Test
    fun keySkinSettings_hasCorrectName() {
        assertThat(SettingsRepositoryImpl.KEY_SKIN_SETTINGS.name).isEqualTo("skin_settings")
    }

    @Test
    fun skinSettings_codecRoundtripPreservesAllPairs() {
        val map = mapOf("gallery.demo_screentone" to "true", "other.knob" to "VALUE")
        assertThat(decodeSkinSettings(encodeSkinSettings(map))).isEqualTo(map)
    }

    @Test
    fun skinSettings_decodeDirtyJsonFallsBackToEmpty() {
        assertThat(decodeSkinSettings("{not json")).isEmpty()
        assertThat(decodeSkinSettings("")).isEmpty()
    }
}
