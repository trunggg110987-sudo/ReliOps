package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.request.CreateCommentRequest;
import com.smarthomerentalplatform.model.request.RatingRequest;
import com.smarthomerentalplatform.model.response.HostReviewResponse;
import com.smarthomerentalplatform.model.response.PageResponse;

public interface ReviewService {
    HostReviewResponse rateBooking(Long bookingId, RatingRequest request);
    HostReviewResponse commentOnProperty(Long propertyId, CreateCommentRequest request);
    PageResponse<HostReviewResponse> getHostReviews(int page, int size);
    HostReviewResponse hideReview(Long reviewId);
    HostReviewResponse unhideReview(Long reviewId);
}
