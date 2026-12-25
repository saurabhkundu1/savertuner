/*
 * SPDX-FileCopyrightText: 2021-2022 tytydraco
 * SPDX-FileCopyrightText: 2023-2024 s1m
 * SPDX-License-Identifier: BSD-2-Clause
 */
package com.draco.buoy.models

import android.os.Build
import java.util.Locale
import com.draco.buoy.repositories.constants.BatterySaverConstants31
import com.draco.buoy.repositories.constants.BatterySaverConstants32
import com.draco.buoy.repositories.constants.PowerManagerLocationModes

data class BatterySaverConstantsConfig(
    var advertiseIsEnabled: Boolean =       true,
    var dataSaverDisabled: Boolean =        true,
    var enableNightMode: Boolean =          true,
    var launchBoostDisabled: Boolean =      true,
    var vibrationDisabled: Boolean =        true,
    var animationDisabled: Boolean =        false,
    var soundTriggerDisabled: Boolean =     true,
    var fullBackupDeferred: Boolean =       true,
    var keyValueBackupDeferred: Boolean =   true,
    var fireWallDisabled: Boolean =         true,
    var gpsMode: Int =                      PowerManagerLocationModes.ALL_DISABLED_SCREEN_OFF,
    var adjustBrightnessDisabled: Boolean = true,
    var adjustBrightnessFactor: Float =     0.5f,
    var forceAllAppsStandby: Boolean =      true,
    var forceBackgroundCheck: Boolean =     true,
    var optionalSensorsDisabled: Boolean =  true,
    var aodDisabled: Boolean =              true,
    var quickDozeEnabled: Boolean =         true
) {
    private val unknownExtras: MutableMap<String, String> = linkedMapOf()

    private fun String.parseBooleanOrNull(): Boolean? =
        lowercase(Locale.ROOT).toBooleanStrictOrNull()

    private fun String.parseBrightnessFactorOrNull(): Float? =
        toFloatOrNull()?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)

    override fun toString(): String {
        val base = if (Build.VERSION.SDK_INT < 32) { toString31() } else { toString32() }
        return if (unknownExtras.isEmpty()) {
            base
        } else {
            val extras = unknownExtras.entries.joinToString(",") { "${it.key}=${it.value}" }
            if (base.isEmpty()) extras else "$base,$extras"
        }
    }

    private fun toString31(): String {
        return  "${BatterySaverConstants31.ADVERTISE_IS_ENABLED}=$advertiseIsEnabled," +
                "${BatterySaverConstants31.DATASAVER_DISABLED}=$dataSaverDisabled," +
                "${BatterySaverConstants31.ENABLE_NIGHT_MODE}=$enableNightMode," +
                "${BatterySaverConstants31.LAUNCH_BOOST_DISABLED}=$launchBoostDisabled," +
                "${BatterySaverConstants31.VIBRATION_DISABLED}=$vibrationDisabled," +
                "${BatterySaverConstants31.ANIMATION_DISABLED}=$animationDisabled," +
                "${BatterySaverConstants31.SOUNDTRIGGER_DISABLED}=$soundTriggerDisabled," +
                "${BatterySaverConstants31.FULLBACKUP_DEFERRED}=$fullBackupDeferred," +
                "${BatterySaverConstants31.KEYVALUEBACKUP_DEFERRED}=$keyValueBackupDeferred," +
                "${BatterySaverConstants31.FIREWALL_DISABLED}=$fireWallDisabled," +
                "${BatterySaverConstants31.GPS_MODE}=$gpsMode," +
                "${BatterySaverConstants31.ADJUST_BRIGHTNESS_DISABLED}=$adjustBrightnessDisabled," +
                "${BatterySaverConstants31.ADJUST_BRIGHTNESS_FACTOR}=$adjustBrightnessFactor," +
                "${BatterySaverConstants31.FORCE_ALL_APPS_STANDBY}=$forceAllAppsStandby," +
                "${BatterySaverConstants31.FORCE_BACKGROUND_CHECK}=$forceBackgroundCheck," +
                "${BatterySaverConstants31.OPTIONAL_SENSORS_DISABLED}=$optionalSensorsDisabled," +
                "${BatterySaverConstants31.AOD_DISABLED}=$aodDisabled," +
                "${BatterySaverConstants31.QUICK_DOZE_ENABLED}=$quickDozeEnabled"
    }

    private fun toString32(): String {
        return  "${BatterySaverConstants32.ADVERTISE_IS_ENABLED}=$advertiseIsEnabled," +
                "${BatterySaverConstants32.ENABLE_DATASAVER}=${!dataSaverDisabled}," +
                "${BatterySaverConstants32.ENABLE_NIGHT_MODE}=$enableNightMode," +
                "${BatterySaverConstants32.DISABLE_LAUNCH_BOOST}=$launchBoostDisabled," +
                "${BatterySaverConstants32.DISABLE_VIBRATION}=$vibrationDisabled," +
                "${BatterySaverConstants32.DISABLE_ANIMATION}=$animationDisabled," +
                "${BatterySaverConstants32.DISABLE_SOUNDTRIGGER}=$soundTriggerDisabled," +
                "${BatterySaverConstants32.DEFER_FULL_BACKUP}=$fullBackupDeferred," +
                "${BatterySaverConstants32.DEFER_KEYVALUE_BACKUP}=$keyValueBackupDeferred," +
                "${BatterySaverConstants32.ENABLE_FIREWALL}=${!fireWallDisabled}," +
                "${BatterySaverConstants32.LOCATION_MODE}=$gpsMode," +
                "${BatterySaverConstants32.ENABLE_BRIGHTNESS_ADJUSTMENT}=${!adjustBrightnessDisabled}," +
                "${BatterySaverConstants32.ADJUST_BRIGHTNESS_FACTOR}=$adjustBrightnessFactor," +
                "${BatterySaverConstants32.FORCE_ALL_APPS_STANDBY}=$forceAllAppsStandby," +
                "${BatterySaverConstants32.FORCE_BACKGROUND_CHECK}=$forceBackgroundCheck," +
                "${BatterySaverConstants32.DISABLE_OPTIONAL_SENSORS}=$optionalSensorsDisabled," +
                "${BatterySaverConstants32.DISABLE_AOD}=$aodDisabled," +
                "${BatterySaverConstants32.ENABLE_QUICK_DOZE}=$quickDozeEnabled"
    }

    fun import(string: String) {
        unknownExtras.clear()
        val keyValueMap = string.split(",")
            .mapNotNull { entry ->
                val parts = entry.split("=", limit = 2)
                if (parts.size != 2) return@mapNotNull null
                val key = parts[0].trim()
                val value = parts[1].trim()
                if (key.isEmpty() || value.isEmpty()) return@mapNotNull null
                key to value
            }.toMap()

        for ((key, value) in keyValueMap) {
            when (key) {
                // Some constant are common pre 32 and post 32,
                // They do the same action
                BatterySaverConstants31.ADVERTISE_IS_ENABLED ->
                    value.parseBooleanOrNull()?.let { advertiseIsEnabled = it }
                BatterySaverConstants31.DATASAVER_DISABLED ->
                    value.parseBooleanOrNull()?.let { dataSaverDisabled = it }
                BatterySaverConstants31.ENABLE_NIGHT_MODE ->
                    value.parseBooleanOrNull()?.let { enableNightMode = it }
                BatterySaverConstants31.LAUNCH_BOOST_DISABLED ->
                    value.parseBooleanOrNull()?.let { launchBoostDisabled = it }
                BatterySaverConstants31.VIBRATION_DISABLED ->
                    value.parseBooleanOrNull()?.let { vibrationDisabled = it }
                BatterySaverConstants31.ANIMATION_DISABLED ->
                    value.parseBooleanOrNull()?.let { animationDisabled = it }
                BatterySaverConstants31.SOUNDTRIGGER_DISABLED ->
                    value.parseBooleanOrNull()?.let { soundTriggerDisabled = it }
                BatterySaverConstants31.FULLBACKUP_DEFERRED ->
                    value.parseBooleanOrNull()?.let { fullBackupDeferred = it }
                BatterySaverConstants31.KEYVALUEBACKUP_DEFERRED ->
                    value.parseBooleanOrNull()?.let { keyValueBackupDeferred = it }
                BatterySaverConstants31.FIREWALL_DISABLED ->
                    value.parseBooleanOrNull()?.let { fireWallDisabled = it }
                BatterySaverConstants31.GPS_MODE ->
                    value.toIntOrNull()?.takeIf { it >= 0 }?.let { gpsMode = it }
                BatterySaverConstants31.ADJUST_BRIGHTNESS_DISABLED ->
                    value.parseBooleanOrNull()?.let { adjustBrightnessDisabled = it }
                BatterySaverConstants31.ADJUST_BRIGHTNESS_FACTOR ->
                    value.parseBrightnessFactorOrNull()?.let { adjustBrightnessFactor = it }
                BatterySaverConstants31.FORCE_ALL_APPS_STANDBY ->
                    value.parseBooleanOrNull()?.let { forceAllAppsStandby = it }
                BatterySaverConstants31.FORCE_BACKGROUND_CHECK ->
                    value.parseBooleanOrNull()?.let { forceBackgroundCheck = it }
                BatterySaverConstants31.OPTIONAL_SENSORS_DISABLED ->
                    value.parseBooleanOrNull()?.let { optionalSensorsDisabled = it }
                BatterySaverConstants31.AOD_DISABLED ->
                    value.parseBooleanOrNull()?.let { aodDisabled = it }
                BatterySaverConstants31.QUICK_DOZE_ENABLED ->
                    value.parseBooleanOrNull()?.let { quickDozeEnabled = it }
                // BatterySaverConstants32.ADVERTISE_IS_ENABLED -> advertiseIsEnabled = value.toBoolean()
                BatterySaverConstants32.ENABLE_DATASAVER ->
                    value.parseBooleanOrNull()?.let { dataSaverDisabled = !it }
                // BatterySaverConstants32.ENABLE_NIGHT_MODE -> enableNightMode = value.toBoolean()
                BatterySaverConstants32.DISABLE_LAUNCH_BOOST ->
                    value.parseBooleanOrNull()?.let { launchBoostDisabled = it }
                BatterySaverConstants32.DISABLE_VIBRATION ->
                    value.parseBooleanOrNull()?.let { vibrationDisabled = it }
                BatterySaverConstants32.DISABLE_ANIMATION ->
                    value.parseBooleanOrNull()?.let { animationDisabled = it }
                BatterySaverConstants32.DISABLE_SOUNDTRIGGER ->
                    value.parseBooleanOrNull()?.let { soundTriggerDisabled = it }
                BatterySaverConstants32.DEFER_FULL_BACKUP ->
                    value.parseBooleanOrNull()?.let { fullBackupDeferred = it }
                BatterySaverConstants32.DEFER_KEYVALUE_BACKUP ->
                    value.parseBooleanOrNull()?.let { keyValueBackupDeferred = it }
                BatterySaverConstants32.ENABLE_FIREWALL ->
                    value.parseBooleanOrNull()?.let { fireWallDisabled = !it }
                BatterySaverConstants32.LOCATION_MODE ->
                    value.toIntOrNull()?.takeIf { it >= 0 }?.let { gpsMode = it }
                BatterySaverConstants32.ENABLE_BRIGHTNESS_ADJUSTMENT ->
                    value.parseBooleanOrNull()?.let { adjustBrightnessDisabled = !it }
                // BatterySaverConstants32.ADJUST_BRIGHTNESS_FACTOR -> adjustBrightnessFactor = value.toFloat()
                // BatterySaverConstants32.FORCE_ALL_APPS_STANDBY -> forceAllAppsStandby = value.toBoolean()
                // BatterySaverConstants32.FORCE_BACKGROUND_CHECK -> forceBackgroundCheck = value.toBoolean()
                BatterySaverConstants32.DISABLE_OPTIONAL_SENSORS ->
                    value.parseBooleanOrNull()?.let { optionalSensorsDisabled = it }
                BatterySaverConstants32.DISABLE_AOD ->
                    value.parseBooleanOrNull()?.let { aodDisabled = it }
                BatterySaverConstants32.ENABLE_QUICK_DOZE ->
                    value.parseBooleanOrNull()?.let { quickDozeEnabled = it }
                else -> unknownExtras[key] = value
            }
        }
    }
}