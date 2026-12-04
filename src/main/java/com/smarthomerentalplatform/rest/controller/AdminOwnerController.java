package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.model.response.UserResponse;
import com.smarthomerentalplatform.model.request.RejectOwnerRequest;
import com.smarthomerentalplatform.rest.api.AdminOwnerApi;
import com.smarthomerentalplatform.service.AdminOwnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class AdminOwnerController implements AdminOwnerApi {
    private final AdminOwnerService adminOwnerService;

    @Override
    public ResponseEntity<PageResponse<UserResponse>> getPendingOwners(int page, int size) {
        log.info("Received request for pending owners, page={}, size={}", page, size);
        ResponseEntity<PageResponse<UserResponse>> response =
                ResponseEntity.ok(adminOwnerService.getPendingOwners(page, size));
        log.info("Completed request for pending owners, returnedCount={}", response.getBody().content().size());
        return response;
    }

    @Override
    public ResponseEntity<UserResponse> getOwnerDetails(Long ownerId) {
        log.info("Received request for owner details, ownerId={}", ownerId);
        UserResponse owner = adminOwnerService.getOwnerDetails(ownerId);
        log.info("Completed request for owner details, ownerId={}", ownerId);
        return ResponseEntity.ok(owner);
    }

    @Override
    public ResponseEntity<UserResponse> approveOwner(Long ownerId) {
        log.info("Received request to approve owner, ownerId={}", ownerId);
        UserResponse owner = adminOwnerService.approveOwner(ownerId);
        return ResponseEntity.ok(owner);
    }

    @Override
    public ResponseEntity<UserResponse> rejectOwner(Long ownerId, RejectOwnerRequest request) {
        log.info("Received request to reject owner, ownerId={}", ownerId);
        UserResponse owner = adminOwnerService.rejectOwner(ownerId, request);
        return ResponseEntity.ok(owner);
    }
}
