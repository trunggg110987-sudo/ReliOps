package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.CreateBookingRequest;
import com.smarthomerentalplatform.model.response.BookingResponse;
import com.smarthomerentalplatform.model.response.IncomeMonthResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.status.RentalRequestStatus;
import java.util.List;

public interface BookingService {
    BookingResponse createBooking(CreateBookingRequest request);
    PageResponse<BookingResponse> getMyBookings(int page, int size);
    PageResponse<BookingResponse> getHostRequests(int page, int size);
    PageResponse<BookingResponse> getHostBookings(RentalRequestStatus status, int page, int size);
    BookingResponse approveBooking(Long bookingId);
    BookingResponse rejectBooking(Long bookingId);
    BookingResponse cancelBooking(Long bookingId);
    void checkin(Long bookingId);
    void checkout(Long bookingId);
    List<IncomeMonthResponse> getIncomeStatistics(int year);
}
