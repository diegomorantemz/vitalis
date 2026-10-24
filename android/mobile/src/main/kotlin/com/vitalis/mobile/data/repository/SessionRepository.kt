package com.vitalis.mobile.data.repository

import com.vitalis.mobile.data.api.VitalisApi
import com.vitalis.model.Session
import com.vitalis.model.SessionDetail

class SessionRepository(
    private val api: VitalisApi,
) {

    suspend fun sessions(): List<Session> = api.sessions()

    suspend fun detail(sessionId: String): SessionDetail = api.sessionDetail(sessionId)
}
