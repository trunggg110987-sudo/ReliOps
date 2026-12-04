package com.smarthomerentalplatform.service;

import com.smarthomerentalplatform.model.response.FavoriteResponse;
import com.smarthomerentalplatform.model.response.PageResponse;

public interface FavoriteService {
    FavoriteResponse addFavorite(Long propertyId);
    void removeFavorite(Long propertyId);
    PageResponse<FavoriteResponse> getFavorites(int page, int size);
}
