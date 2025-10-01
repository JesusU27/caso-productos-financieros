package com.reto.backend.financialproductsservice.infrastructure.adapter.in.web;

import com.reto.backend.commonstarter.util.TrackingIdUtil;
import com.reto.backend.financialproductsservice.application.port.out.FinancialProductRepository;
import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto.FinancialProductWebMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reto.backend.financialproductsservice.application.port.in.CreateFinancialProductUseCase;
import com.reto.backend.financialproductsservice.application.port.in.GetFinancialProductsUseCase;

import com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto.CreateFinancialProductRequest;
import com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto.FinancialProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/financial-products")
@RequiredArgsConstructor
@Slf4j
public class FinancialProductController {

    private final GetFinancialProductsUseCase getUseCase;
    private final CreateFinancialProductUseCase createUseCase;
    private final FinancialProductWebMapper webMapper;

    private final FinancialProductRepository repository; // directamente inyectado

    @GetMapping("/{clientUniqueCode}")
    public Flux<FinancialProductResponse> getProductsByClient(
            @PathVariable("clientUniqueCode") String clientUniqueCode,
            @RequestHeader(value = "X-Tracking-ID", required = false) String trackingIdHeader) {

        // Tracking ID: usar header o generar uno nuevo
        return Mono.justOrEmpty(trackingIdHeader)
                .defaultIfEmpty(TrackingIdUtil.generateTrackingId())
                .flatMapMany(trackingId -> {
                    TrackingIdUtil.logWithTrackingId(trackingId, "Getting financial products for client: {}", clientUniqueCode);

                    return getUseCase.getProductsByClient(clientUniqueCode)
                            .map(webMapper::toResponse)
                            .doOnNext(p -> TrackingIdUtil.logWithTrackingId(trackingId, "Found product: {}", p.getName()))
                            .doOnError(error -> TrackingIdUtil.logErrorWithTrackingId(trackingId, "Error fetching products", error));
                });
    }

    @PostMapping
    public Mono<ResponseEntity<FinancialProductResponse>> createProduct(
            @Valid @RequestBody CreateFinancialProductRequest request,
            @RequestHeader(value = "X-Tracking-ID", required = false) String trackingIdHeader) {

        return Mono.justOrEmpty(trackingIdHeader)
                .defaultIfEmpty(TrackingIdUtil.generateTrackingId())
                .flatMap(trackingId -> {
                    TrackingIdUtil.logWithTrackingId(trackingId, "Request received: {}", request);

                    FinancialProduct product = new FinancialProduct();
                    product.setClientUniqueCode(request.getClientUniqueCode());
                    product.setTypeProductId(request.getTypeProductId());
                    product.setName(request.getName());
                    product.setBalance(request.getBalance());
                    product.setCurrency(request.getCurrency());
                    product.setOpeningDate(request.getOpeningDate());

                    return createUseCase.createProduct(product)
                            .doOnNext(p -> TrackingIdUtil.logWithTrackingId(trackingId, "Product created: {}", p.getName()))
                            .map(webMapper::toResponse)
                            .map(ResponseEntity::ok)
                            .doOnSuccess(resp -> TrackingIdUtil.logWithTrackingId(trackingId, "Financial product created successfully"))
                            .doOnError(error -> TrackingIdUtil.logErrorWithTrackingId(trackingId, "Error creating financial product", error));
                });
    }

    @GetMapping("/all")
    public Flux<FinancialProductResponse> getAllProducts(
            @RequestHeader(value = "X-Tracking-ID", required = false) String trackingIdHeader) {

        String trackingId = trackingIdHeader != null ? trackingIdHeader : TrackingIdUtil.generateTrackingId();
        TrackingIdUtil.logWithTrackingId(trackingId, "Getting all financial products");

        return repository.findAll()
                .map(webMapper::toResponse)
                .doOnNext(p -> TrackingIdUtil.logWithTrackingId(trackingId, "Found product: {}", p.getName()))
                .doOnError(error -> TrackingIdUtil.logErrorWithTrackingId(trackingId, "Error fetching all products", error));
    }


}
