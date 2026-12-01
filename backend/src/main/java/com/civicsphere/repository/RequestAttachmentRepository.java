package com.civicsphere.repository;

import com.civicsphere.domain.RequestAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestAttachmentRepository extends JpaRepository<RequestAttachment, Long> {
    List<RequestAttachment> findByRequestId(Long requestId);
}
