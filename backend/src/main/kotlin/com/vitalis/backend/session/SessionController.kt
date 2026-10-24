package com.vitalis.backend.session

import com.vitalis.backend.auth.toPrincipal
import com.vitalis.model.BatchAck
import com.vitalis.model.ClinicalEvent
import com.vitalis.model.CreateSessionRequest
import com.vitalis.model.FinishSessionRequest
import com.vitalis.model.MeasurementBatch
import com.vitalis.model.Session
import com.vitalis.model.SessionDetail
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/sessions")
class SessionController(
    private val sessionService: SessionService,
) {

    @GetMapping
    fun list(@AuthenticationPrincipal jwt: Jwt): List<Session> =
        sessionService.list(jwt.toPrincipal())

    @GetMapping("/{id}")
    fun detail(@PathVariable("id") id: String, @AuthenticationPrincipal jwt: Jwt): SessionDetail =
        sessionService.detail(jwt.toPrincipal(), id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: CreateSessionRequest, @AuthenticationPrincipal jwt: Jwt): Session =
        sessionService.create(jwt.toPrincipal(), request)

    @PostMapping("/{id}/finish")
    fun finish(
        @PathVariable("id") id: String,
        @RequestBody request: FinishSessionRequest,
        @AuthenticationPrincipal jwt: Jwt,
    ): Session = sessionService.finish(jwt.toPrincipal(), id, request)

    @PostMapping("/{id}/measurements")
    fun measurements(
        @PathVariable("id") id: String,
        @RequestBody batch: MeasurementBatch,
        @AuthenticationPrincipal jwt: Jwt,
    ): BatchAck = sessionService.addMeasurements(jwt.toPrincipal(), id, batch)

    @PostMapping("/{id}/events")
    @ResponseStatus(HttpStatus.CREATED)
    fun events(
        @PathVariable("id") id: String,
        @RequestBody event: ClinicalEvent,
        @AuthenticationPrincipal jwt: Jwt,
    ): ClinicalEvent = sessionService.addEvent(jwt.toPrincipal(), id, event)
}
