package com.kevocodes.pnccontrollers.services.implementations;

import com.kevocodes.pnccontrollers.domain.dtos.CreateDoctorOrAssistantDTO;
import com.kevocodes.pnccontrollers.domain.dtos.UpdateUserInfoDTO;
import com.kevocodes.pnccontrollers.domain.dtos.UserRegisterDTO;
import com.kevocodes.pnccontrollers.domain.entities.Record;
import com.kevocodes.pnccontrollers.domain.entities.Role;
import com.kevocodes.pnccontrollers.domain.entities.Token;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.repositories.RecordRepository;
import com.kevocodes.pnccontrollers.repositories.RoleRepository;
import com.kevocodes.pnccontrollers.repositories.TokenRepository;
import com.kevocodes.pnccontrollers.repositories.UserRepository;
import com.kevocodes.pnccontrollers.services.UserService;
import com.kevocodes.pnccontrollers.utils.JWTTools;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImp implements UserService {

    private final JWTTools jwtTools;
    private final TokenRepository tokenRepository;
    public final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    private final UserRepository userRepository;

    private final RecordRepository recordRepository;

    public UserServiceImp(UserRepository userRepository, PasswordEncoder passwordEncoder, JWTTools jwtTools, TokenRepository tokenRepository, RoleRepository roleRepository, RecordRepository recordRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTools = jwtTools;
        this.tokenRepository = tokenRepository;
        this.roleRepository = roleRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    public User findByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier.toLowerCase(), identifier.toLowerCase()).orElse(null);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void createRecord(User user, String reason) {
        Record record = new Record();

        record.setReason(reason);
        record.setPatient(user);
        record.setRecordDateTime(LocalDateTime.now());

        recordRepository.save(record);
    }

    @Override
    public List<Record> findRecordsByDateRangeAndUser(User user, LocalDateTime start, LocalDateTime end) {
        Sort sort = Sort.by(Sort.Direction.DESC, "recordDateTime"); // Ordena de más reciente a más antiguo
        if (start == null && end == null) {
            return recordRepository.findByPatient(user, sort);
        } else if (start == null) {
            return recordRepository.findByPatientAndRecordDateTimeLessThanEqual(user, end, sort);
        } else if (end == null) {
            return recordRepository.findByPatientAndRecordDateTimeGreaterThanEqual(user, start, sort);
        } else {
            return recordRepository.findByPatientAndRecordDateTimeBetween(user, start, end, sort);
        }
    }

    @Override
    public User findByUsernameOrEmail(String username, String email) {
        return userRepository.findByUsernameOrEmail(username.toLowerCase(), email.toLowerCase()).orElse(null);
    }

    @Override
    public User findById(UUID id) {
        return userRepository.findOneByIdUser(id);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void updateUserInfo(User user, UpdateUserInfoDTO info) {
        if (info.getEmail() != null) user.setEmail(info.getEmail());

        if (info.getUsername() != null) user.setUsername(info.getUsername());

        userRepository.save(user);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void register(UserRegisterDTO info) {
        User user = new User();

        List<Role> roles = getRoles(List.of("USER"));

        user.setUsername(info.getUsername().toLowerCase());
        user.setEmail(info.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(info.getPassword()));
        user.setRoles(roles);

        userRepository.save(user);
    }

    @Override
    public void createDoctorOrAssistant(CreateDoctorOrAssistantDTO info) {
        User user = new User();

        Role role = getRoleById(info.getRole());

        user.setUsername(info.getUsername().toLowerCase());
        user.setEmail(info.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(info.getPassword()));
        user.setRoles(List.of(role));

        userRepository.save(user);
    }

    @Override
    public boolean checkPassword(User user, String password) {
        return passwordEncoder.matches(password, user.getPassword());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void changePassword(User user, String newPassword) {
        user.setPassword(newPassword);
        userRepository.save(user);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void deleteUser(User user) {
        Role userRole = getRoleById("USER");

        user.getRoles().clear();
        user.getRoles().add(userRole);

        userRepository.save(user);
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public Token registerToken(User user) throws Exception {
        cleanTokens(user);

        String tokenString = jwtTools.generateToken(user);
        Token token = new Token(tokenString, user);

        tokenRepository.save(token);

        return token;
    }

    @Override
    public Boolean isTokenValid(User user, String token) {
        try {
            cleanTokens(user);
            List<Token> tokens = tokenRepository.findByUserAndActive(user, true);

            tokens.stream()
                    .filter(tk -> tk.getContent().equals(token))
                    .findAny()
                    .orElseThrow(() -> new Exception());

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public void cleanTokens(User user) throws Exception {
        List<Token> tokens = tokenRepository.findByUserAndActive(user, true);

        tokens.forEach(token -> {
            if(!jwtTools.verifyToken(token.getContent())) {
                token.setActive(false);
                tokenRepository.save(token);
            }
        });

    }

    @Override
    public User findUserAuthenticated() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return findByUsernameOrEmail(username, username);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void changeRoles(User user, List<String> roles) {
        List<Role> toAddRoles = getRoles(roles);

        // Validate if role exists if not create it
        for (Role role : toAddRoles) {
            boolean roleExists = user.getRoles().stream().anyMatch(r -> r.getId().equals(role.getId()));

            if (!roleExists) {
                user.getRoles().add(role);
            } else {
                user.getRoles().remove(role);
            }
        }

        userRepository.save(user);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void setPatientRole(User user) {
        Role patientRole = getRoleById("PATN");

        boolean roleExists = user.getRoles().stream().anyMatch(r -> r.getId().equals(patientRole.getId()));

        if (!roleExists) {
            user.getRoles().add(patientRole);
        }

        userRepository.save(user);
    }

    @Override
    public List<User> getDoctorsAndAssistants() {
        return userRepository.findByRoles(List.of("doctor", "assistant"));
    }


    private Role getRoleById(String roleId) {
        return roleRepository.findById(roleId).orElse(null);
    }

    private List<Role> getRoles(List<String> roleIds) {
        return roleRepository.findAllById(roleIds);
    }
}
