package com.vitalis.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContractJsonTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun decodesTokenResponse() {
        val token = json.decodeFromString<TokenResponse>(
            """{"accessToken":"abc.def.ghi","role":"PACIENTE"}""",
        )
        assertEquals(Role.PACIENTE, token.role)
    }

    @Test
    fun decodesSessionDetailWithDoseAndAssessmentEvents() {
        val detail = json.decodeFromString<SessionDetail>(
            """
            {
              "session": {
                "id": "9511f04e-75d3-4339-9996-d68c893dc20a",
                "patientId": "80e6ca07-663b-46d7-a553-ee22773fbfd3",
                "startedAt": "2026-10-24T16:48:03.108562Z",
                "endedAt": "2026-10-24T16:58:03.108562Z",
                "status": "FINISHED",
                "source": "SIMULATED"
              },
              "measurements": [
                {"sessionId": "9511f04e-75d3-4339-9996-d68c893dc20a", "recordedAt": "2026-10-24T16:48:03.108562Z", "bpm": 75.5, "ibiMs": [806, 786]}
              ],
              "events": [
                {"id": "a", "sessionId": "9511f04e-75d3-4339-9996-d68c893dc20a", "patientId": "80e6ca07-663b-46d7-a553-ee22773fbfd3",
                 "timestamp": "2026-10-24T16:53:03Z", "type": "DOSE",
                 "dose": {"compound": "CBD:THC 10:1", "doseMg": 25.0, "route": "SUBLINGUAL"}},
                {"id": "b", "sessionId": "9511f04e-75d3-4339-9996-d68c893dc20a", "patientId": "80e6ca07-663b-46d7-a553-ee22773fbfd3",
                 "timestamp": "2026-10-24T16:48:03Z", "type": "SYMPTOM",
                 "assessment": {"painEva": 6, "anxiety": 4, "mood": "ANSIOSO", "notes": "Inicio de sesión"}}
              ]
            }
            """.trimIndent(),
        )

        assertEquals(SessionStatus.FINISHED, detail.session.status)
        assertEquals(DataSource.SIMULATED, detail.session.source)
        assertEquals(listOf(806, 786), detail.measurements.single().ibiMs)
        assertEquals(AdministrationRoute.SUBLINGUAL, detail.events[0].dose?.route)
        assertEquals(6, detail.events[1].assessment?.painEva)
        assertNull(detail.events[0].assessment)
    }

    @Test
    fun decodesBatchAckAndCurrentUser() {
        val ack = json.decodeFromString<BatchAck>(
            """{"sessionId":"s1","batchSequence":1,"received":2,"duplicate":false}""",
        )
        assertEquals(2, ack.received)

        val user = json.decodeFromString<CurrentUser>(
            """{"id":"u1","email":"paciente@vitalis.local","fullName":"Paciente Demo","role":"PACIENTE"}""",
        )
        assertEquals(Role.PACIENTE, user.role)
    }
}
