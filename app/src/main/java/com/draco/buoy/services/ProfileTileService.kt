/*
 * SPDX-FileCopyrightText: 2021-2022 tytydraco
 * SPDX-FileCopyrightText: 2023-2024 s1m
 * SPDX-License-Identifier: BSD-2-Clause
 */
package com.draco.buoy.services

import android.Manifest
import android.content.SharedPreferences
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.preference.PreferenceManager
import com.draco.buoy.repositories.profiles.Profile
import com.draco.buoy.repositories.profiles.ProfileManager
import com.draco.buoy.utils.BatterySaverManager
import com.draco.buoy.utils.PermissionUtils

open class ProfileTileService : TileService() {
    open val profile = Profile.DEFAULT

    private lateinit var batterySaverManager: BatterySaverManager

    override fun onCreate() {
        super.onCreate()
        batterySaverManager = BatterySaverManager(this)
    }

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == ProfileManager.CURRENT_PROFILE) {
            updateTile()
        }
    }

    override fun onStartListening() {
        updateTile()
        PreferenceManager.getDefaultSharedPreferences(this)
            .registerOnSharedPreferenceChangeListener(listener)
    }

    override fun onStopListening() {
        PreferenceManager.getDefaultSharedPreferences(this)
            .unregisterOnSharedPreferenceChangeListener(listener)
    }

    override fun onClick() {
        super.onClick()
        try {
            ProfileManager(this).current = profile
        } catch (_: SecurityException) {
            // WRITE_SECURE_SETTINGS not granted or revoked
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = when {
            !PermissionUtils.isPermissionsGranted(this, Manifest.permission.WRITE_SECURE_SETTINGS) ->
                Tile.STATE_UNAVAILABLE
            ProfileManager(this).current == profile ->
                Tile.STATE_ACTIVE
            else ->
                Tile.STATE_INACTIVE
        }
        tile.updateTile()
    }
}