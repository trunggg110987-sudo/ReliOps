package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.FavoriteResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.rest.api.FavoriteApi;
import com.smarthomerentalplatform.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class FavoriteController implements FavoriteApi {
    private final FavoriteService favoriteService;

    @Override
    public ResponseEntity<PageResponse<FavoriteResponse>> getFavorites(int page, int size) {
        return ResponseEntity.ok(favoriteService.getFavorites(page, size));
    }

    @Override
    public ResponseEntity<FavoriteResponse> addFavorite(Long propertyId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(favoriteService.addFavorite(propertyId));
    }

    @Override
    public ResponseEntity<Void> removeFavorite(Long propertyId) {
        favoriteService.removeFavorite(propertyId);
        return ResponseEntity.noContent().build();
    }
}
