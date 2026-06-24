package com.re.ss21.miniproject.models.services;

import com.re.ss21.miniproject.models.constants.RoleName;
import com.re.ss21.miniproject.models.entities.Role;

public interface IRoleService {
    Role findByRoleName(RoleName roleName);
}
