package com.procurement.system.service;

import com.procurement.system.dto.AuthResponseDTO;
import com.procurement.system.dto.LoginRequestDTO;
import com.procurement.system.dto.RegisterRequestDTO;

public interface AuthService {

    AuthResponseDTO register(RegisterRequestDTO requestDTO);

    AuthResponseDTO login(LoginRequestDTO requestDTO);
}
