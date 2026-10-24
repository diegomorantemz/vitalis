package com.vitalis.backend.user

import com.vitalis.model.Role
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class DemoUserSeeder(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jdbcClient: JdbcClient,
    @Value("\${vitalis.seed.enabled:true}") private val enabled: Boolean,
) : ApplicationRunner {

    @Transactional
    override fun run(args: ApplicationArguments) {
        if (!enabled) return
        createIfMissing("admin@vitalis.local", "Admin123!", "Administrador VITALIS", Role.ADMIN)
        createIfMissing("medico@vitalis.local", "Medico123!", "Dra. Ana Torres", Role.MEDICO)
        createIfMissing("paciente@vitalis.local", "Paciente123!", "Paciente Demo", Role.PACIENTE)
        assignDemoPatient()
    }

    private fun createIfMissing(email: String, rawPassword: String, fullName: String, role: Role) {
        if (userRepository.findByEmail(email) != null) return
        userRepository.save(
            User(
                email = email,
                passwordHash = passwordEncoder.encode(rawPassword)!!,
                fullName = fullName,
                role = role,
            ),
        )
    }

    private fun assignDemoPatient() {
        val doctor = userRepository.findByEmail("medico@vitalis.local") ?: return
        val patient = userRepository.findByEmail("paciente@vitalis.local") ?: return
        jdbcClient.sql("INSERT INTO doctor_patient (doctor_id, patient_id) VALUES (:doctorId, :patientId) ON CONFLICT DO NOTHING")
            .param("doctorId", doctor.id)
            .param("patientId", patient.id)
            .update()
    }
}
