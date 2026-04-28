package com.gis.features.map.presentation

sealed class MapNavEvent {
    data object NavigateToLogin : MapNavEvent()
}
