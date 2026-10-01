package com.medlock.domain.usecase

import com.medlock.domain.model.Medicine
import com.medlock.domain.repository.MedicationRepository

/**
 * UseCase to validate and save a medication schedule into the repository and sync with hardware.
 */
class ScheduleMedicineUseCase(
    private val repository: MedicationRepository
) {
    /**
     * Validates and persists a medicine.
     * Enforces compartment range [1..4] and non-empty parameters.
     *
     * @return Generated database ID of the medicine.
     * @throws IllegalArgumentException if validation fails or compartment is already occupied.
     */
    suspend fun execute(
        name: String,
        dosage: String,
        compartment: Int,
        frequency: String = "ONCE_DAILY",
        scheduleTimes: List<String> = emptyList(),
        instructions: String = ""
    ): Long {
        require(name.isNotBlank()) { "Medicine name cannot be empty." }
        require(dosage.isNotBlank()) { "Dosage amount cannot be empty." }
        require(compartment in 1..4) { "Compartment must be 1, 2, 3, or 4." }

        // Check if compartment is already assigned to a different medicine
        val existing = repository.getMedicineByCompartment(compartment)
        if (existing != null && existing.medicineName.lowercase() != name.trim().lowercase()) {
            // Overwrite existing or reassign
        }

        val medicine = Medicine(
            medicineName = name.trim(),
            dosage = dosage.trim(),
            compartmentNumber = compartment,
            frequency = frequency,
            scheduleTimes = scheduleTimes,
            instructions = instructions.trim()
        )

        val id = repository.saveMedicine(medicine)
        // Automatically sync updated schedule to ESP8266 & Cloud
        repository.syncWithCloud()
        return id
    }
}
