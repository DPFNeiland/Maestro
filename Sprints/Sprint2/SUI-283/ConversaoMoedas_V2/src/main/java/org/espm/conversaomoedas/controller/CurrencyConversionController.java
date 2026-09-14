package org.espm.conversaomoedas.controller;

import jakarta.validation.Valid;
import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

        if ("PENDING_RATE".equals(result.status())) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
        }

        return ResponseEntity.ok(result);
    }
}