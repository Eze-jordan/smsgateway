package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.enums.SmsStatus;
import com.ogooueTech.smsgateway.enums.SmsType;
import com.ogooueTech.smsgateway.model.SmsMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SmsMessageRepository extends JpaRepository<SmsMessage, String> {
    List<SmsMessage> findByTypeAndStatut(SmsType type, SmsStatus statut);
    List<SmsMessage> findByStatutIn(Collection<SmsStatus> statuts);

}
