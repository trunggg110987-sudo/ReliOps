package com.smarthomerentalplatform.rest.controller;

import com.smarthomerentalplatform.model.request.CreatePropertyRequest;
import com.smarthomerentalplatform.model.request.PropertySearchRequest;
import com.smarthomerentalplatform.model.request.LoginRequest;
import com.smarthomerentalplatform.model.request.RegisterRequest;
import com.smarthomerentalplatform.model.response.*;
import com.smarthomerentalplatform.model.request.RejectOwnerRequest;
import com.smarthomerentalplatform.service.AdminOwnerService;
import com.smarthomerentalplatform.service.AuthService;
import com.smarthomerentalplatform.service.PropertyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControllerApiDelegationTest {
    @Mock private AuthService authService;
    @Mock private AdminOwnerService adminOwnerService;
    @Mock private PropertyService propertyService;
    @InjectMocks private AuthController authController;
    @InjectMocks private AdminOwnerController adminOwnerController;
    @InjectMocks private PropertyController propertyController;
    @InjectMocks private OwnerPropertyController ownerPropertyController;

    @Test
    void authEndpointsDelegateAndReturnOk() {
        RegisterRequest registration = new RegisterRequest();
        LoginRequest login = new LoginRequest();
        when(authService.register(registration)).thenReturn(null);
        when(authService.login(login)).thenReturn(null);
        when(authService.getCurrentUser()).thenReturn(null);

        assertEquals(200, authController.register(registration).getStatusCode().value());
        assertEquals(200, authController.login(login).getStatusCode().value());
        assertEquals(200, authController.getCurrentUser().getStatusCode().value());
        verify(authService).register(registration);
        verify(authService).login(login);
        verify(authService).getCurrentUser();
    }

    @Test
    void adminOwnerEndpointsDelegate() {
        PageResponse<UserResponse> page = new PageResponse<>(List.of(), 0, 10, 0, 0, true);
        when(adminOwnerService.getPendingOwners(0, 10)).thenReturn(page);
        when(adminOwnerService.getOwnerDetails(7L)).thenReturn(null);
        when(adminOwnerService.approveOwner(7L)).thenReturn(null);
        when(adminOwnerService.rejectOwner(eq(7L), any(RejectOwnerRequest.class))).thenReturn(null);

        assertEquals(page, adminOwnerController.getPendingOwners(0, 10).getBody());
        assertEquals(200, adminOwnerController.getOwnerDetails(7L).getStatusCode().value());
        assertEquals(200, adminOwnerController.approveOwner(7L).getStatusCode().value());
        assertEquals(200, adminOwnerController.rejectOwner(7L, new RejectOwnerRequest("reason"))
                .getStatusCode().value());
        verify(adminOwnerService).getPendingOwners(0, 10);
        verify(adminOwnerService).getOwnerDetails(7L);
        verify(adminOwnerService).approveOwner(7L);
        verify(adminOwnerService).rejectOwner(eq(7L), any(RejectOwnerRequest.class));
    }

    @Test
    void publicPropertyEndpointsDelegateAndReturnOk() {
        PropertySearchRequest searchRequest = new PropertySearchRequest();
        searchRequest.setDistrictId(3L);
        when(propertyService.searchPublishedProperties(searchRequest))
                .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0, true));
        when(propertyService.getPublishedPropertyDetails(7L)).thenReturn(null);

        assertEquals(200, propertyController.getPublishedProperties(searchRequest).getStatusCode().value());
        assertEquals(200, propertyController.getPublishedPropertyDetails(7L).getStatusCode().value());
        verify(propertyService).searchPublishedProperties(searchRequest);
        verify(propertyService).getPublishedPropertyDetails(7L);
    }

    @Test
    void ownerPropertyEndpointsUseExpectedHttpStatuses() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        when(propertyService.getCurrentOwnerProperties(0, 10))
                .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0, true));
        when(propertyService.createProperty(request)).thenReturn(null);

        assertEquals(200, ownerPropertyController.getCurrentOwnerProperties(0, 10).getStatusCode().value());
        assertEquals(201, ownerPropertyController.createProperty(request).getStatusCode().value());
        assertEquals(204, ownerPropertyController.deletePropertyImage(7L, 8L).getStatusCode().value());
        verify(propertyService).getCurrentOwnerProperties(0, 10);
        verify(propertyService).createProperty(request);
        verify(propertyService).deletePropertyImage(7L, 8L);
    }
}
