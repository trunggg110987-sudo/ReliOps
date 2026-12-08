package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.request.CreateBookingRequest;
import com.smarthomerentalplatform.model.request.RatingRequest;
import com.smarthomerentalplatform.model.response.BookingResponse;
import com.smarthomerentalplatform.model.response.HostReviewResponse;
import com.smarthomerentalplatform.model.response.IncomeMonthResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RequestMapping("/api/v1/bookings")
public interface BookingApi {
    @PostMapping("/create")
    ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request);

    @GetMapping("/my-bookings")
    ResponseEntity<PageResponse<BookingResponse>> getMyBookings(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/host-requests")
    ResponseEntity<PageResponse<BookingResponse>> getHostRequests(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/host-bookings")
    ResponseEntity<PageResponse<BookingResponse>> getHostBookings(
            @RequestParam(required = false) RentalRequestStatus status,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/{bookingId}/approve")
    ResponseEntity<BookingResponse> approveBooking(@PathVariable Long bookingId);

    @PostMapping("/{bookingId}/reject")
    ResponseEntity<BookingResponse> rejectBooking(@PathVariable Long bookingId);

    @PostMapping("/{bookingId}/cancel")
    ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long bookingId);

    @PostMapping("/{bookingId}/checkin")
    ResponseEntity<Void> checkin(@PathVariable Long bookingId);

    @PostMapping("/{bookingId}/checkout")
    ResponseEntity<Void> checkout(@PathVariable Long bookingId);

    @GetMapping("/income-statistics")
    ResponseEntity<List<IncomeMonthResponse>> getIncomeStatistics(
            @RequestParam int year);

    @GetMapping("/host-reviews")
    ResponseEntity<PageResponse<HostReviewResponse>> getHostReviews(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/reviews/{reviewId}/hide")
    ResponseEntity<HostReviewResponse> hideReview(@PathVariable Long reviewId);

    @PostMapping("/reviews/{reviewId}/unhide")
    ResponseEntity<HostReviewResponse> unhideReview(@PathVariable Long reviewId);

    @PostMapping("/{bookingId}/rate")
    ResponseEntity<HostReviewResponse> rateBooking(
            @PathVariable Long bookingId, @Valid @RequestBody RatingRequest request);
}
