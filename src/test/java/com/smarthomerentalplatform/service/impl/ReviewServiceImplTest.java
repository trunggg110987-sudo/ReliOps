package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.repository.ContractRepository;
import com.smarthomerentalplatform.repository.ReviewRepository;
import com.smarthomerentalplatform.repository.entity.Contract;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.Review;
import com.smarthomerentalplatform.repository.entity.RentalRequest;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.ContractStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.model.request.RatingRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {
    @Mock private ReviewRepository reviewRepository;
    @Mock private ContractRepository contractRepository;
    @Mock private CurrentUserService currentUserService;
    @InjectMocks private ReviewServiceImpl service;

    @Test
    void ratesCompletedBookingAndTrimsComment() {
        Contract contract = contract();
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        when(contractRepository.findByRentalRequestIdAndCustomerId(20L, 2L)).thenReturn(Optional.of(contract));
        contract.getRentalRequest().setId(20L);
        when(reviewRepository.findByContractId(30L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review review = invocation.getArgument(0);
            review.setId(40L);
            return review;
        });

        var response = service.rateBooking(20L, new RatingRequest(5, " Great home "));

        assertEquals(5, response.rating());
        assertEquals("Great home", response.comment());
        assertFalse(response.hidden());
    }

    @Test
    void preventsRatingActiveBookingsAndDuplicateReviews() {
        Contract contract = contract();
        contract.setStatus(ContractStatus.ACTIVE);
        when(currentUserService.getCurrentUserId()).thenReturn(2L);
        contract.getRentalRequest().setId(20L);
        when(contractRepository.findByRentalRequestIdAndCustomerId(20L, 2L)).thenReturn(Optional.of(contract));
        assertThrows(BadRequestException.class,
                () -> service.rateBooking(20L, new RatingRequest(4, "Comment")));

        contract.setStatus(ContractStatus.ENDED);
        when(reviewRepository.findByContractId(30L)).thenReturn(Optional.of(new Review()));
        assertThrows(BadRequestException.class,
                () -> service.rateBooking(20L, new RatingRequest(4, "Comment")));
        assertThrows(BadRequestException.class, () -> service.rateBooking(30L, new RatingRequest(0, "Comment")));
    }

    @Test
    void hidesAndUnhidesOnlyReviewsOwnedByCurrentHost() {
        Review review = new Review();
        review.setProperty(contract().getProperty());
        review.setCustomer(contract().getCustomer());
        review.setRating(4);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(reviewRepository.findByIdAndPropertyOwnerId(40L, 1L)).thenReturn(Optional.of(review));

        assertTrue(service.hideReview(40L).hidden());
        assertFalse(service.unhideReview(40L).hidden());
        assertThrows(BadRequestException.class, () -> service.hideReview(0L));
    }

    private Contract contract() {
        Property property = new Property();
        property.setId(10L);
        property.setTitle("Home");
        User owner = user(1L, "Host");
        property.setOwner(owner);
        Contract contract = new Contract();
        contract.setId(30L);
        RentalRequest request = new RentalRequest();
        request.setId(20L);
        contract.setRentalRequest(request);
        contract.setProperty(property);
        contract.setCustomer(user(2L, "Guest"));
        contract.setStatus(ContractStatus.ENDED);
        return contract;
    }

    private User user(Long id, String fullName) {
        User user = new User();
        user.setFullName(fullName);
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
        return user;
    }
}
