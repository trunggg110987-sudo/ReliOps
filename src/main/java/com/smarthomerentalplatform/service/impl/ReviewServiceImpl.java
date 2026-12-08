package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.request.CreateCommentRequest;
import com.smarthomerentalplatform.model.request.RatingRequest;
import com.smarthomerentalplatform.model.response.HostReviewResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.ContractRepository;
import com.smarthomerentalplatform.repository.ReviewRepository;
import com.smarthomerentalplatform.repository.entity.Contract;
import com.smarthomerentalplatform.repository.entity.Review;
import com.smarthomerentalplatform.repository.status.ContractStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.ReviewService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final ContractRepository contractRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public HostReviewResponse rateBooking(Long bookingId, RatingRequest request) {
        validateRequest(bookingId, request == null ? null : request.getRating(), request == null ? null : request.getComment());
        Contract contract = contractRepository.findByRentalRequestIdAndCustomerId(
                        bookingId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
        return createReview(contract, request.getRating(), request.getComment());
    }

    @Override
    @Transactional
    public HostReviewResponse commentOnProperty(Long propertyId, CreateCommentRequest request) {
        if (propertyId == null || propertyId < 1) throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        validateRequest(request == null ? null : request.getBookingId(), request == null ? null : request.getRating(),
                request == null ? null : request.getComment());
        Contract contract = contractRepository.findByRentalRequestIdAndCustomerId(
                        request.getBookingId(), currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
        if (!contract.getProperty().getId().equals(propertyId)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        return createReview(contract, request.getRating(), request.getComment());
    }

    @Override
    public PageResponse<HostReviewResponse> getHostReviews(int page, int size) {
        validatePage(page, size);
        Page<Review> reviews = reviewRepository.findByPropertyOwnerIdOrderByCreatedAtDesc(
                currentUserService.getCurrentUserId(), PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<HostReviewResponse> content = new ArrayList<>();
        for (Review review : reviews.getContent()) content.add(toResponse(review));
        return new PageResponse<>(content, reviews.getNumber(), reviews.getSize(), reviews.getTotalElements(),
                reviews.getTotalPages(), reviews.isLast());
    }

    @Override
    @Transactional
    public HostReviewResponse hideReview(Long reviewId) {
        Review review = findOwnedReview(reviewId);
        review.setHidden(true);
        return toResponse(review);
    }

    @Override
    @Transactional
    public HostReviewResponse unhideReview(Long reviewId) {
        Review review = findOwnedReview(reviewId);
        review.setHidden(false);
        return toResponse(review);
    }

    private HostReviewResponse createReview(Contract contract, int rating, String comment) {
        if (contract.getStatus() != ContractStatus.ENDED) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        if (reviewRepository.findByContractId(contract.getId()).isPresent()) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Review review = new Review();
        review.setContract(contract);
        review.setCustomer(contract.getCustomer());
        review.setProperty(contract.getProperty());
        review.setRating(rating);
        review.setComment(comment == null ? null : comment.trim());
        return toResponse(reviewRepository.save(review));
    }

    private Review findOwnedReview(Long reviewId) {
        if (reviewId == null || reviewId < 1) throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        return reviewRepository.findByIdAndPropertyOwnerId(reviewId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
    }

    private void validateRequest(Long bookingId, Integer rating, String comment) {
        if (bookingId == null || bookingId < 1 || rating == null || rating < 1 || rating > 5
                || (comment != null && comment.length() > 2000)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private HostReviewResponse toResponse(Review review) {
        return new HostReviewResponse(review.getId(), review.getProperty().getId(), review.getProperty().getTitle(),
                review.getCustomer().getId(), review.getCustomer().getFullName(), review.getRating(),
                review.getComment(), review.getCreatedAt(), review.isHidden());
    }
}
