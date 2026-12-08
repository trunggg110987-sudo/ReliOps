package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.mapper.PropertyMapper;
import com.smarthomerentalplatform.model.response.FavoriteResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.FavoriteRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Favorite;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.FavoriteService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final PropertyMapper propertyMapper;

    @Override
    @Transactional
    public FavoriteResponse addFavorite(Long propertyId) {
        validateId(propertyId);
        Long customerId = currentUserService.getCurrentUserId();
        if (favoriteRepository.existsByCustomerIdAndPropertyId(customerId, propertyId)) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Property property = propertyRepository.findByIdAndStatus(propertyId, PropertyStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND)));
        Favorite favorite = new Favorite();
        favorite.setCustomer(customer);
        favorite.setProperty(property);
        return toResponse(favoriteRepository.save(favorite));
    }

    @Override
    @Transactional
    public void removeFavorite(Long propertyId) {
        validateId(propertyId);
        Favorite favorite = favoriteRepository.findByCustomerIdAndPropertyId(
                        currentUserService.getCurrentUserId(), propertyId)
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.PROPERTY_NOT_FOUND)));
        favoriteRepository.delete(favorite);
    }

    @Override
    public PageResponse<FavoriteResponse> getFavorites(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Page<Favorite> favorites = favoriteRepository.findByCustomerIdOrderByCreatedAtDesc(
                currentUserService.getCurrentUserId(), PageRequest.of(page, size));
        List<FavoriteResponse> content = new ArrayList<>();
        for (Favorite favorite : favorites.getContent()) content.add(toResponse(favorite));
        return new PageResponse<>(content, favorites.getNumber(), favorites.getSize(), favorites.getTotalElements(),
                favorites.getTotalPages(), favorites.isLast());
    }

    private void validateId(Long propertyId) {
        if (propertyId == null || propertyId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(favorite.getId(), propertyMapper.toSummaryResponse(favorite.getProperty()),
                favorite.getCreatedAt());
    }
}
