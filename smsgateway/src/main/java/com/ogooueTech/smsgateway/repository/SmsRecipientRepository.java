package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.enums.SmsStatus;
import com.ogooueTech.smsgateway.model.SmsRecipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SmsRecipientRepository extends JpaRepository<SmsRecipient, Long> {
    List<SmsRecipient> findTopNBySms_RefAndStatutOrderByIdAsc(String ref, SmsStatus statut);
    long countBySms_RefAndStatut(String ref, SmsStatus statut);
}