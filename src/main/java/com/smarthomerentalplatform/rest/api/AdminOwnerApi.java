package com.smarthomerentalplatform.rest.api;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.model.request.RejectOwnerRequest;
import com.smarthomerentalplatform.util.AppConstant;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@RequestMapping("/api/v1/admin/owners")
public interface AdminOwnerApi {
    @GetMapping("/pending")
    ResponseEntity<PageResponse<UserResponse>> getPendingOwners(
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "" + AppConstant.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{ownerId}")
    ResponseEntity<UserResponse> getOwnerDetails(@PathVariable Long ownerId);

    @PostMapping("/{ownerId}/approve")
    ResponseEntity<UserResponse> approveOwner(@PathVariable Long ownerId);

    @PostMapping("/{ownerId}/reject")
    ResponseEntity<UserResponse> rejectOwner(
            @PathVariable Long ownerId, @Valid @RequestBody RejectOwnerRequest request);
}
