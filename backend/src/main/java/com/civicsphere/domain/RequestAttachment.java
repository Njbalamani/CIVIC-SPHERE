package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "request_attachments")
public class RequestAttachment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private MunicipalServiceRequest request;
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;
    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;
    @Column(name = "file_size", nullable = false)
    private Long fileSize;
    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;
    @Column(name = "uploaded_by", length = 100)
    private String uploadedBy;
}
