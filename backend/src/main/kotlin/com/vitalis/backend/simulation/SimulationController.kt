package com.vitalis.backend.simulation

import com.vitalis.model.Session
import com.vitalis.model.SimulationRequest
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/simulation")
class SimulationController(
    private val simulationService: SimulationService,
) {

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    fun generate(@RequestBody(required = false) request: SimulationRequest?): Session =
        simulationService.generate(request ?: SimulationRequest())
}
