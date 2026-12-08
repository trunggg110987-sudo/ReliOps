package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.FavoriteResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.util.AppConstant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/api/v1/favorites")
public interface FavoriteApi {
    @GetMapping
    ResponseEntity<PageResponse<FavoriteResponse>> getFavorites(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @PostMapping("/{propertyId}")
    ResponseEntity<FavoriteResponse> addFavorite(@PathVariable Long propertyId);

    @DeleteMapping("/{propertyId}")
    ResponseEntity<Void> removeFavorite(@PathVariable Long propertyId);
}
