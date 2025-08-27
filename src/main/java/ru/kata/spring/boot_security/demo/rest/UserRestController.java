package ru.kata.spring.boot_security.demo.rest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.kata.spring.boot_security.demo.dto.UserUpsertDto;
import ru.kata.spring.boot_security.demo.dto.UserViewDto;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    public UserRestController(UserService userService,
                              RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    // ---------- READ ----------
    @GetMapping
    public List<UserViewDto> getAll() {
        return userService.getAllUsers().stream()
                .map(this::toViewDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public UserViewDto getOne(@PathVariable long id) {
        User u = userService.getUserById(id);
        if (u == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        return toViewDto(u);
    }

    // ---------- CREATE ----------
    @PostMapping
    public ResponseEntity<UserViewDto> create(@RequestBody UserUpsertDto dto) {
        try {
            User user = new User();
            user.setUsername(dto.getUsername());
            user.setPassword(dto.getPassword()); // сервис зашифрует

            if (dto.getRoleIds() != null) {
                Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));
                user.setRoles(roles);
            } else {
                user.setRoles(Collections.emptySet());
            }

            userService.addUser(user);


            User reloaded = userService.getUserById(user.getId());

            UserViewDto view = toViewDto(reloaded);
            return ResponseEntity
                    .created(URI.create("/api/users/" + reloaded.getId()))
                    .body(view);

        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
    }

    // ---------- UPDATE ----------
    @PutMapping("/{id}")
    public UserViewDto update(@PathVariable long id, @RequestBody UserUpsertDto dto) {
        User existing = userService.getUserById(id);
        if (existing == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");

        if (dto.getUsername() != null && !dto.getUsername().isBlank()) {
            existing.setUsername(dto.getUsername());
        }

        existing.setPassword(dto.getPassword());

        if (dto.getRoleIds() != null) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));
            existing.setRoles(roles);
        }

        userService.updateUser(existing);


        User reloaded = userService.getUserById(id);
        return toViewDto(reloaded);
    }

    // ---------- DELETE ----------
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        User u = userService.getUserById(id);
        if (u == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        userService.deleteUser(id);
    }

    // ---------- Маппинг в DTO ----------
    private UserViewDto toViewDto(User u) {
        List<String> roles = (u.getRoles() == null) ? List.of() :
                u.getRoles().stream()
                        .map(Role::getName)
                        .sorted()
                        .collect(Collectors.toList());
        return new UserViewDto(u.getId(), u.getUsername(), roles);
    }
}