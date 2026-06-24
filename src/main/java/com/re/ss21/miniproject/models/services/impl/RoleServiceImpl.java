package com.re.ss21.miniproject.models.services.impl;

import com.re.ss21.miniproject.exceptions.HttpNotFoundException;
import com.re.ss21.miniproject.models.constants.RoleName;
import com.re.ss21.miniproject.models.entities.Role;
import com.re.ss21.miniproject.models.repositories.IRoleRepository;
import com.re.ss21.miniproject.models.services.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {
    private final IRoleRepository roleRepository;

    @Override
    public Role findByRoleName(RoleName roleName) {
        return roleRepository.findByRoleName(roleName).orElseThrow(() -> new HttpNotFoundException("role: " + roleName + " not found"));
    }
}