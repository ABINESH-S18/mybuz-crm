package com.mybuz.rbac.service;

import com.mybuz.rbac.dto.PermissionDTO;
import com.mybuz.rbac.dto.RoleDTO;
import com.mybuz.rbac.dto.UserRoleDTO;
import com.mybuz.rbac.model.Permission;
import com.mybuz.rbac.model.Role;
import com.mybuz.rbac.model.UserRole;
import com.mybuz.rbac.repository.PermissionRepository;
import com.mybuz.rbac.repository.RoleRepository;
import com.mybuz.rbac.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class RbacService {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Autowired
    private UserRoleRepository userRoleRepository;
    
    // Role Management
    public List<RoleDTO> findAllRoles() {
        return roleRepository.findByDeletedAtIsNull().stream()
                .map(this::convertRoleToDTO)
                .collect(Collectors.toList());
    }
    
    public List<RoleDTO> findActiveRoles() {
        return roleRepository.findActiveRoles().stream()
                .map(this::convertRoleToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<RoleDTO> findRoleById(UUID id) {
        return roleRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertRoleToDTO);
    }
    
    public Optional<RoleDTO> findRoleByName(String name) {
        return roleRepository.findByNameAndDeletedAtIsNull(name)
                .map(this::convertRoleToDTO);
    }
    
    public List<RoleDTO> searchRoles(String searchTerm) {
        return roleRepository.searchRoles(searchTerm).stream()
                .map(this::convertRoleToDTO)
                .collect(Collectors.toList());
    }
    
    public RoleDTO createRole(RoleDTO roleDTO) {
        // Check if role already exists
        Optional<Role> existing = roleRepository.findByNameAndDeletedAtIsNull(roleDTO.getName());
        if (existing.isPresent()) {
            throw new RuntimeException("Role already exists: " + roleDTO.getName());
        }
        
        Role role = convertRoleToEntity(roleDTO);
        role = roleRepository.save(role);
        
        // Assign permissions if provided
        if (roleDTO.getPermissions() != null && !roleDTO.getPermissions().isEmpty()) {
            List<Permission> permissions = roleDTO.getPermissions().stream()
                    .map(p -> permissionRepository.findById(UUID.fromString(p.getId()))
                            .orElseThrow(() -> new RuntimeException("Permission not found: " + p.getId())))
                    .collect(Collectors.toList());
            role.setPermissions(permissions);
            role = roleRepository.save(role);
        }
        
        return convertRoleToDTO(role);
    }
    
    public Optional<RoleDTO> updateRole(UUID id, RoleDTO roleDTO) {
        return roleRepository.findByIdAndDeletedAtIsNull(id).map(role -> {
            if (role.getIsSystem()) {
                throw new RuntimeException("System role cannot be updated");
            }
            
            updateRoleFromDTO(role, roleDTO);
            role = roleRepository.save(role);
            
            // Update permissions if provided
            if (roleDTO.getPermissions() != null) {
                List<Permission> permissions = roleDTO.getPermissions().stream()
                        .map(p -> permissionRepository.findById(UUID.fromString(p.getId()))
                                .orElseThrow(() -> new RuntimeException("Permission not found: " + p.getId())))
                        .collect(Collectors.toList());
                role.setPermissions(permissions);
                role = roleRepository.save(role);
            }
            
            return convertRoleToDTO(role);
        });
    }
    
    public boolean deleteRole(UUID id) {
        return roleRepository.findByIdAndDeletedAtIsNull(id).map(role -> {
            if (role.getIsSystem()) {
                throw new RuntimeException("System role cannot be deleted");
            }
            
            // Check if role is assigned to users
            Long userCount = userRoleRepository.countByRoleId(id);
            if (userCount > 0) {
                throw new RuntimeException("Cannot delete role assigned to " + userCount + " user(s)");
            }
            
            role.setDeletedAt(LocalDateTime.now());
            roleRepository.save(role);
            return true;
        }).orElse(false);
    }
    
    // Permission Management
    public List<PermissionDTO> findAllPermissions() {
        return permissionRepository.findByDeletedAtIsNull().stream()
                .map(this::convertPermissionToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PermissionDTO> findByResource(String resource) {
        return permissionRepository.findByResource(resource).stream()
                .map(this::convertPermissionToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> getResources() {
        return permissionRepository.findDistinctResources();
    }
    
    public Optional<PermissionDTO> findPermissionById(UUID id) {
        return permissionRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertPermissionToDTO);
    }
    
    public List<PermissionDTO> searchPermissions(String searchTerm) {
        return permissionRepository.searchPermissions(searchTerm).stream()
                .map(this::convertPermissionToDTO)
                .collect(Collectors.toList());
    }
    
    public PermissionDTO createPermission(PermissionDTO permissionDTO) {
        // Check if permission already exists
        Optional<Permission> existing = permissionRepository.findByResourceAndActionAndDeletedAtIsNull(
            permissionDTO.getResource(), 
            permissionDTO.getAction()
        );
        if (existing.isPresent()) {
            throw new RuntimeException("Permission already exists: " + 
                permissionDTO.getResource() + "." + permissionDTO.getAction());
        }
        
        Permission permission = convertPermissionToEntity(permissionDTO);
        permission = permissionRepository.save(permission);
        return convertPermissionToDTO(permission);
    }
    
    public Optional<PermissionDTO> updatePermission(UUID id, PermissionDTO permissionDTO) {
        return permissionRepository.findByIdAndDeletedAtIsNull(id).map(permission -> {
            if (permission.getIsSystem()) {
                throw new RuntimeException("System permission cannot be updated");
            }
            
            updatePermissionFromDTO(permission, permissionDTO);
            permission = permissionRepository.save(permission);
            return convertPermissionToDTO(permission);
        });
    }
    
    public boolean deletePermission(UUID id) {
        return permissionRepository.findByIdAndDeletedAtIsNull(id).map(permission -> {
            if (permission.getIsSystem()) {
                throw new RuntimeException("System permission cannot be deleted");
            }
            
            permission.setDeletedAt(LocalDateTime.now());
            permissionRepository.save(permission);
            return true;
        }).orElse(false);
    }
    
    // User Role Management
    public List<UserRoleDTO> getUserRoles(UUID userId) {
        return userRoleRepository.findByUserId(userId).stream()
                .map(this::convertUserRoleToDTO)
                .collect(Collectors.toList());
    }
    
    public List<UUID> getUserRoleIds(UUID userId) {
        return userRoleRepository.findRoleIdsByUserId(userId);
    }
    
    public UserRoleDTO assignRoleToUser(UUID userId, UUID roleId) {
        // Check if already assigned
        Optional<UserRole> existing = userRoleRepository.findByUserIdAndRoleId(userId, roleId);
        if (existing.isPresent()) {
            throw new RuntimeException("Role already assigned to user");
        }
        
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole = userRoleRepository.save(userRole);
        return convertUserRoleToDTO(userRole);
    }
    
    public void removeRoleFromUser(UUID userId, UUID roleId) {
        userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
    }
    
    public void removeAllRolesFromUser(UUID userId) {
        userRoleRepository.deleteByUserId(userId);
    }
    
    // Permission Check
    public boolean hasPermission(UUID userId, String resource, String action) {
        List<UUID> roleIds = userRoleRepository.findRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return false;
        }
        
        List<Role> roles = roleRepository.findAllById(roleIds);
        for (Role role : roles) {
            if (!role.getIsActive() || role.getDeletedAt() != null) {
                continue;
            }
            
            if (role.getPermissions() != null) {
                for (Permission permission : role.getPermissions()) {
                    if (permission.getResource().equals(resource) && 
                        permission.getAction().equals(action) &&
                        permission.getDeletedAt() == null) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    public Set<String> getUserPermissions(UUID userId) {
        List<UUID> roleIds = userRoleRepository.findRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return Set.of();
        }
        
        List<Role> roles = roleRepository.findAllById(roleIds);
        return roles.stream()
                .filter(role -> role.getIsActive() && role.getDeletedAt() == null)
                .flatMap(role -> role.getPermissions() != null ? role.getPermissions().stream() : java.util.stream.Stream.empty())
                .filter(permission -> permission.getDeletedAt() == null)
                .map(permission -> permission.getResource() + "." + permission.getAction())
                .collect(Collectors.toSet());
    }
    
    // Conversion methods
    private RoleDTO convertRoleToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId().toString());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        dto.setIsSystem(role.getIsSystem());
        dto.setIsActive(role.getIsActive());
        
        if (role.getPermissions() != null) {
            List<PermissionDTO> permissions = role.getPermissions().stream()
                    .map(this::convertPermissionToDTO)
                    .collect(Collectors.toList());
            dto.setPermissions(permissions);
        }
        
        dto.setCreatedAt(role.getCreatedAt());
        dto.setUpdatedAt(role.getUpdatedAt());
        return dto;
    }
    
    private Role convertRoleToEntity(RoleDTO dto) {
        Role role = new Role();
        updateRoleFromDTO(role, dto);
        return role;
    }
    
    private void updateRoleFromDTO(Role role, RoleDTO dto) {
        if (dto.getName() != null) role.setName(dto.getName());
        if (dto.getDescription() != null) role.setDescription(dto.getDescription());
        if (dto.getIsActive() != null) role.setIsActive(dto.getIsActive());
    }
    
    private PermissionDTO convertPermissionToDTO(Permission permission) {
        PermissionDTO dto = new PermissionDTO();
        dto.setId(permission.getId().toString());
        dto.setResource(permission.getResource());
        dto.setAction(permission.getAction());
        dto.setDescription(permission.getDescription());
        dto.setIsSystem(permission.getIsSystem());
        dto.setCreatedAt(permission.getCreatedAt());
        dto.setUpdatedAt(permission.getUpdatedAt());
        return dto;
    }
    
    private Permission convertPermissionToEntity(PermissionDTO dto) {
        Permission permission = new Permission();
        permission.setResource(dto.getResource());
        permission.setAction(dto.getAction());
        permission.setDescription(dto.getDescription());
        permission.setIsSystem(dto.getIsSystem() != null ? dto.getIsSystem() : false);
        return permission;
    }
    
    private void updatePermissionFromDTO(Permission permission, PermissionDTO dto) {
        if (dto.getDescription() != null) permission.setDescription(dto.getDescription());
    }
    
    private UserRoleDTO convertUserRoleToDTO(UserRole userRole) {
        UserRoleDTO dto = new UserRoleDTO();
        dto.setId(userRole.getId().toString());
        dto.setUserId(userRole.getUserId().toString());
        dto.setRoleId(userRole.getRoleId().toString());
        
        if (userRole.getRole() != null) {
            dto.setRole(convertRoleToDTO(userRole.getRole()));
        }
        
        dto.setCreatedAt(userRole.getCreatedAt());
        return dto;
    }
}

