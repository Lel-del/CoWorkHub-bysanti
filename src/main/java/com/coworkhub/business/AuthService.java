package com.coworkhub.business;

import com.coworkhub.presentation.dto.AuthDtos.*;

public interface AuthService {
    LoginOutput login(LoginInput input);
}
