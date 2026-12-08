package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.CreateBookingRequest;
import com.smarthomerentalplatform.model.request.RatingRequest;
import com.smarthomerentalplatform.model.response.BookingResponse;
import com.smarthomerentalplatform.model.response.HostReviewResponse;
import com.smarthomerentalplatform.model.response.IncomeMonthResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
import com.smarthomerentalplatform.rest.api.BookingApi;
import com.smarthomerentalplatform.service.BookingService;
import com.smarthomerentalplatform.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookingController implements BookingApi {
    private final BookingService bookingService;
    private final ReviewService reviewService;

    @Override
    public ResponseEntity<BookingResponse> createBooking(CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @Override
    public ResponseEntity<PageResponse<BookingResponse>> getMyBookings(int page, int size) {
        return ResponseEntity.ok(bookingService.getMyBookings(page, size));
    }

    @Override
    public ResponseEntity<PageResponse<BookingResponse>> getHostRequests(int page, int size) {
        return ResponseEntity.ok(bookingService.getHostRequests(page, size));
    }

    @Override
    public ResponseEntity<PageResponse<BookingResponse>> getHostBookings(RentalRequestStatus status, int page, int size) {
        return ResponseEntity.ok(bookingService.getHostBookings(status, page, size));
    }

    @Override
    public ResponseEntity<BookingResponse> approveBooking(Long bookingId) {
        return ResponseEntity.ok(bookingService.approveBooking(bookingId));
    }

    @Override
    public ResponseEntity<BookingResponse> rejectBooking(Long bookingId) {
        return ResponseEntity.ok(bookingService.rejectBooking(bookingId));
    }

    @Override
    public ResponseEntity<BookingResponse> cancelBooking(Long bookingId) {
        return ResponseEntity.ok(bookingService.cancelBooking(bookingId));
    }

    @Override
    public ResponseEntity<Void> checkin(Long bookingId) {
        bookingService.checkin(bookingId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> checkout(Long bookingId) {
        bookingService.checkout(bookingId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<IncomeMonthResponse>> getIncomeStatistics(int year) {
        return ResponseEntity.ok(bookingService.getIncomeStatistics(year));
    }

    @Override
    public ResponseEntity<PageResponse<HostReviewResponse>> getHostReviews(int page, int size) {
        return ResponseEntity.ok(reviewService.getHostReviews(page, size));
    }

    @Override
    public ResponseEntity<HostReviewResponse> hideReview(Long reviewId) {
        return ResponseEntity.ok(reviewService.hideReview(reviewId));
    }

    @Override
    public ResponseEntity<HostReviewResponse> unhideReview(Long reviewId) {
        return ResponseEntity.ok(reviewService.unhideReview(reviewId));
    }

    @Override
    public ResponseEntity<HostReviewResponse> rateBooking(Long bookingId, RatingRequest request) {
        return ResponseEntity.ok(reviewService.rateBooking(bookingId, request));
    }
}
