package org.espm.conversaomoedas.controller;

import jakarta.validation.Valid;
import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.ConversionStatus;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/currency")
public class CurrencyConversionController {

    private final CurrencyConversionService service;

    public CurrencyConversionController(CurrencyConversionService service) {
        this.service = service;
    }

    @PostMapping("/convert")
    public ResponseEntity<TraceableCurrencyConversion> convert(@Valid @RequestBody ConversionRequest request) {
        TraceableCurrencyConversion result = service.convert(request);

        if (result.status() == ConversionStatus.PENDING_RATE) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
        }

        return ResponseEntity.ok(result);
    }
}
