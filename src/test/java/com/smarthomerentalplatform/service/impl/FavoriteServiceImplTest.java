package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.mapper.PropertyMapper;
import com.smarthomerentalplatform.repository.FavoriteRepository;
import com.smarthomerentalplatform.repository.PropertyRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.District;
import com.smarthomerentalplatform.repository.entity.Favorite;
import com.smarthomerentalplatform.repository.entity.Property;
import com.smarthomerentalplatform.repository.entity.Province;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.repository.status.PropertyStatus;
import com.smarthomerentalplatform.repository.status.PropertyType;
import com.smarthomerentalplatform.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {
    @Mock private FavoriteRepository favoriteRepository;
    @Mock private PropertyRepository propertyRepository;
    @Mock private UserRepository userRepository;
    @Mock private CurrentUserService currentUserService;
    @Spy private PropertyMapper propertyMapper = new PropertyMapper();
    @InjectMocks private FavoriteServiceImpl service;

    @Test
    void addsFavoriteForPublishedProperty() {
        Property property = property();
        User customer = new User();
        when(currentUserService.getCurrentUserId()).thenReturn(4L);
        when(favoriteRepository.existsByCustomerIdAndPropertyId(4L, 7L)).thenReturn(false);
        when(propertyRepository.findByIdAndStatus(7L, PropertyStatus.PUBLISHED)).thenReturn(Optional.of(property));
        when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
        when(favoriteRepository.save(any(Favorite.class))).thenAnswer(invocation -> {
            Favorite favorite = invocation.getArgument(0);
            favorite.setId(9L);
            return favorite;
        });

        var response = service.addFavorite(7L);

        assertEquals(9L, response.id());
        assertEquals("Rental home", response.property().title());
        assertSame(property, propertyRepository.findByIdAndStatus(7L, PropertyStatus.PUBLISHED).orElseThrow());
    }

    @Test
    void rejectsDuplicateAndInvalidFavorites() {
        when(currentUserService.getCurrentUserId()).thenReturn(4L);
        when(favoriteRepository.existsByCustomerIdAndPropertyId(4L, 7L)).thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.addFavorite(7L));
        assertThrows(BadRequestException.class, () -> service.addFavorite(0L));
        verify(propertyRepository, never()).findByIdAndStatus(anyLong(), any());
    }

    @Test
    void removesOnlyCurrentUsersFavorite() {
        Favorite favorite = new Favorite();
        when(currentUserService.getCurrentUserId()).thenReturn(4L);
        when(favoriteRepository.findByCustomerIdAndPropertyId(4L, 7L)).thenReturn(Optional.of(favorite));

        service.removeFavorite(7L);

        verify(favoriteRepository).delete(favorite);
    }

    private Property property() {
        Province province = new Province(); province.setName("Province");
        District district = new District(); district.setName("District"); district.setProvince(province);
        Property property = new Property();
        property.setId(7L); property.setTitle("Rental home"); property.setPropertyType(PropertyType.APARTMENT);
        property.setAddressDetail("10 Street"); property.setDistrict(district);
        property.setArea(new BigDecimal("45.00")); property.setMonthlyRent(new BigDecimal("900.00"));
        property.setStatus(PropertyStatus.PUBLISHED);
        return property;
    }
}
