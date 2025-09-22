package com.inventory.auth.application.service;

import com.inventory.auth.infrastructure.dto.UpdatePasswordRequest;
import com.inventory.auth.infrastructure.dto.UpdateProfileRequest;
import com.inventory.auth.infrastructure.dto.UserResponse;

public interface ProfileService {
    
    UserResponse getCurrentUserProfile();
    
    UserResponse updateCurrentUserProfile(UpdateProfileRequest request);
    
    void updateCurrentUserPassword(UpdatePasswordRequest request);
}
