package com.vitalis.model

import kotlinx.serialization.Serializable

@Serializable
enum class ClinicalEventType { DOSE, SYMPTOM, MARKER }

@Serializable
enum class AdministrationRoute { SUBLINGUAL, INHALED, TOPICAL }

@Serializable
data class Dose(
    val compound: String,
    val doseMg: Double,
    val route: AdministrationRoute,
)

@Serializable
data class SubjectiveAssessment(
    val painEva: Int,
    val anxiety: Int,
    val mood: String? = null,
    val notes: String? = null,
)

@Serializable
data class ClinicalEvent(
    val id: String,
    val sessionId: String,
    val patientId: String,
    val timestamp: String,
    val type: ClinicalEventType,
    val dose: Dose? = null,
    val assessment: SubjectiveAssessment? = null,
)
