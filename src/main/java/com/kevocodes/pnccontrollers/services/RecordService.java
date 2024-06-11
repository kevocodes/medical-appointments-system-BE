package com.kevocodes.pnccontrollers.services;

import com.kevocodes.pnccontrollers.domain.entities.Record;
import com.kevocodes.pnccontrollers.domain.entities.User;

import java.util.List;
import java.util.UUID;

public interface RecordService {
    List<Record> getAll();
    void create(Record info) throws Exception;
    void update(Record record, String info) throws Exception;
    void delete(Record record) throws Exception;
    List<Record> getAllRecordByUserId(User user);

}
