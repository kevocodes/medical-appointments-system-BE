package com.kevocodes.pnccontrollers.services;

import com.kevocodes.pnccontrollers.domain.dtos.CreateDoctorOrAssistantDTO;
import com.kevocodes.pnccontrollers.domain.dtos.UpdateUserInfoDTO;
import com.kevocodes.pnccontrollers.domain.dtos.UserRegisterDTO;
import com.kevocodes.pnccontrollers.domain.entities.Record;
import com.kevocodes.pnccontrollers.domain.entities.Token;
import com.kevocodes.pnccontrollers.domain.entities.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface UserService {
    User findByIdentifier(String identifier);
    User findByUsernameOrEmail(String username, String email);
    User findById(UUID id);
    List<User> findAll();
    void register(UserRegisterDTO info);
    void createDoctorOrAssistant(CreateDoctorOrAssistantDTO info);
    boolean checkPassword(User user, String password);
    void changePassword(User user, String newPassword);
    void deleteUser(User user);
    void updateUserInfo(User user, UpdateUserInfoDTO info);

    //Token management
    Token registerToken(User user) throws Exception;
    Boolean isTokenValid(User user, String token);
    void cleanTokens(User user) throws Exception;

    //Find User authenticated
    User findUserAuthenticated();

    //Roles methods
    void changeRoles(User user, List<String> roles);
    void setPatientRole(User user);
    List<User> getDoctorsAndAssistants();

    //Record methods
    void createRecord(User user, String reason);
    List<Record> findRecordsByDateRangeAndUser(User user, LocalDateTime start, LocalDateTime end);

}
