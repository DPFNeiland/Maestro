package org.espm.conversaomoedas.controller;

import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/currency")
public class CurrencyConversionController {

    private final CurrencyConversionService conversionService;

    public CurrencyConversionController(CurrencyConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @PostMapping("/convert")
    public ResponseEntity<TraceableCurrencyConversion> convert(@RequestBody ConversionRequest request) {
        TraceableCurrencyConversion result = conversionService.convert(
                request.originalValue(),
                request.originalCurrency(),
                request.exchangeRate(),
                request.referenceDate(),
                request.source()
        );
        return ResponseEntity.ok(result);
    }
}