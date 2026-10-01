package com.medlock.model

/**
 * Live status of a physical pill box compartment / box slot.
 *
 * @param id Compartment number (1..4)
 * @param medicine Name of the medicine assigned or detected
 * @param hasPill True if the physical sensor / load-cell detects pills inside
 * @param isAlertActive True if the box's LED or buzzer is currently activated
 */
data class CompartmentInfo(
    val id: Int,
    val medicine: String? = null,
    val hasPill: Boolean = false,
    val isAlertActive: Boolean = false
)
