package ru.bmstu.rsoi.gateway.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ru.bmstu.rsoi.gateway.dto.*;
import ru.bmstu.rsoi.gateway.service.GatewayService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

    // قائمة الفنادق (لا تحتاج إلى مستخدم)
    @GetMapping("/hotels")
    public ResponseEntity<List<HotelResponse>> getAllHotels() {
        return ResponseEntity.ok(gatewayService.getAllHotels());
    }

    // حجوزات المستخدم (نستخرج اسم المستخدم من الـ Token)
    @GetMapping("/reservations")
    public ResponseEntity<List<FullReservationResponse>> getUserReservations(@AuthenticationPrincipal Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        return ResponseEntity.ok(gatewayService.getUserReservations(username));
    }

    // حجز محدد
    @GetMapping("/reservations/{reservationUid}")
    public ResponseEntity<FullReservationResponse> getReservation(@PathVariable UUID reservationUid) {
        return ResponseEntity.ok(gatewayService.getReservation(reservationUid));
    }

    // حجز فندق (السيناريو الكامل - نستخرج اسم المستخدم من الـ Token)
    @PostMapping("/reservations")
    public ResponseEntity<CreateReservationResponse> bookHotel(
            @RequestBody CreateReservationRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        // نأخذ اسم المستخدم من الـ Token ونتجاهل أي اسم مرسل في الـ Body
        String username = jwt.getClaimAsString("preferred_username");
        request.setUsername(username);

        return ResponseEntity.ok(gatewayService.bookHotel(request));
    }

    // إلغاء حجز
    @DeleteMapping("/reservations/{reservationUid}")
    public ResponseEntity<Void> cancelReservation(@PathVariable UUID reservationUid) {
        gatewayService.cancelReservation(reservationUid);
        return ResponseEntity.noContent().build();
    }

    // معلومات المستخدم (نستخرج اسم المستخدم من الـ Token)
    @GetMapping("/me")
    public ResponseEntity<?> getMe(@AuthenticationPrincipal Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        return ResponseEntity.ok(gatewayService.getMe(username));
    }
}