package com.kevocodes.pnccontrollers.configurations;

import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.kevocodes.pnccontrollers.domain.dtos.ClinicDtos.SelectedAppointmentDTO;
import com.kevocodes.pnccontrollers.domain.dtos.ClinicDtos.UserAppointmentDTO;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;

@Configuration
public class MapperConfig {
    @Bean("defaultMapper")
    public ModelMapper modelMapper(){
        return new ModelMapper();
    }   

}