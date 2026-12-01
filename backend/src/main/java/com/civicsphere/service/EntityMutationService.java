package com.civicsphere.service;

import com.civicsphere.common.BaseEntity;
import com.civicsphere.common.exception.ApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EntityMutationService {
    private final EntityManager entityManager;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;

    private static final Set<String> BLOCKED = Set.of("id", "createdAt", "updatedAt", "createdBy", "updatedBy", "version", "passwordHash", "secretHash");

    @Transactional(readOnly = true)
    public <T> Page<T> findAll(Class<T> type, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(type);
        Root<T> root = query.from(type);
        query.select(root).orderBy(cb.desc(root.get("id")));
        TypedQuery<T> tq = entityManager.createQuery(query);
        tq.setFirstResult((int) pageable.getOffset());
        tq.setMaxResults(pageable.getPageSize());
        List<T> content = tq.getResultList();
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        countQuery.select(cb.count(countQuery.from(type)));
        long total = entityManager.createQuery(countQuery).getSingleResult();
        return new PageImpl<>(content, pageable, total);
    }

    @Transactional(readOnly = true)
    public <T> T findById(Class<T> type, Long id) {
        T entity = entityManager.find(type, id);
        if (entity == null) throw ApiException.notFound(type.getSimpleName() + " not found");
        return entity;
    }

    @Transactional
    public <T> T create(Class<T> type, Map<String, Object> body, String actor) {
        T entity;
        try {
            entity = type.getDeclaredConstructor().newInstance();
        } catch (Exception ex) {
            throw ApiException.badRequest("Cannot instantiate " + type.getSimpleName());
        }
        apply(entity, body, true);
        entityManager.persist(entity);
        auditService.log(actor, "CREATE", type.getSimpleName(), idOf(entity));
        return entity;
    }

    @Transactional
    public <T> T update(Class<T> type, Long id, Map<String, Object> body, String actor) {
        T entity = findById(type, id);
        apply(entity, body, false);
        T saved = entityManager.merge(entity);
        auditService.log(actor, "UPDATE", type.getSimpleName(), id.toString());
        return saved;
    }

    @Transactional
    public <T> void delete(Class<T> type, Long id, String actor) {
        T entity = findById(type, id);
        entityManager.remove(entity);
        auditService.log(actor, "DELETE", type.getSimpleName(), id.toString());
    }

    private <T> void apply(T entity, Map<String, Object> body, boolean creating) {
        Map<String, PropertyDescriptor> props = properties(entity.getClass());
        for (Map.Entry<String, Object> entry : body.entrySet()) {
            String key = entry.getKey();
            if (key == null || BLOCKED.contains(key)) continue;
            PropertyDescriptor pd = props.get(key);
            if (pd == null || pd.getWriteMethod() == null) continue;
            Object value = convert(pd.getPropertyType(), entry.getValue());
            try {
                pd.getWriteMethod().invoke(entity, value);
            } catch (Exception ex) {
                throw ApiException.badRequest("Invalid value for " + key);
            }
        }
        if (creating) generateCodes(entity, props);
        if (entity instanceof BaseEntity base && base.getVersion() == null) base.setVersion(0L);
    }

    private void generateCodes(Object entity, Map<String, PropertyDescriptor> props) {
        String code = null;
        String prefix = null;
        String field = null;
        switch (entity.getClass().getSimpleName()) {
            case "RoadAsset" -> { prefix = "RD-"; field = "roadCode"; }
            case "InfrastructureAsset" -> { prefix = "INF-"; field = "assetCode"; }
            case "MaintenanceTask" -> { prefix = "MT-"; field = "taskNumber"; }
            case "WasteCollectionSchedule" -> { prefix = "WR-"; field = "routeCode"; }
            case "WaterAsset" -> { prefix = "WA-"; field = "assetCode"; }
            case "StreetlightAsset" -> { prefix = "SL-"; field = "assetCode"; }
            case "IoTDevice" -> { prefix = "DEV-"; field = "deviceKey"; }
            case "ResponseTeam" -> { prefix = "RT-"; field = "teamCode"; }
            case "Contractor" -> { prefix = "CON-"; field = "contractorCode"; }
            case "MunicipalProject" -> { prefix = "PRJ-"; field = "projectCode"; }
            case "Contract" -> { prefix = "CTR-"; field = "contractNumber"; }
            case "PurchaseRequest" -> { prefix = "PR-"; field = "requestNumber"; }
            case "EmergencyIncident" -> { prefix = "INC-"; field = "incidentNumber"; }
            default -> { }
        }
        if (field == null) return;
        PropertyDescriptor pd = props.get(field);
        if (pd == null) return;
        try {
            Object current = pd.getReadMethod().invoke(entity);
            if (current != null && !current.toString().isBlank()) return;
        } catch (Exception ignored) { }
        long seq = count(entity.getClass()) + 1;
        code = prefix + String.format(Locale.ROOT, "%03d", seq);
        try {
            pd.getWriteMethod().invoke(entity, code);
        } catch (Exception ignored) { }
    }

    private long count(Class<?> type) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> q = cb.createQuery(Long.class);
        q.select(cb.count(q.from(type)));
        return entityManager.createQuery(q).getSingleResult();
    }

    private String idOf(Object entity) {
        if (entity instanceof BaseEntity base) return base.getId() == null ? "new" : base.getId().toString();
        return "new";
    }

    private Object convert(Class<?> target, Object value) {
        if (value == null) return null;
        if (target.isInstance(value)) return value;
        if (target.isEnum()) {
            return Enum.valueOf((Class<Enum>) target, value.toString().toUpperCase(Locale.ROOT).replace('-', '_'));
        }
        if (target == Long.class || target == long.class) return Long.valueOf(value.toString());
        if (target == Integer.class || target == int.class) return Integer.valueOf(value.toString());
        if (target == Double.class || target == double.class) return Double.valueOf(value.toString());
        if (target == Boolean.class || target == boolean.class) return Boolean.valueOf(value.toString());
        if (target == BigDecimal.class) return new BigDecimal(value.toString());
        if (target == Instant.class) return Instant.parse(value.toString());
        if (target == LocalDateTime.class) return LocalDateTime.parse(value.toString());
        if (target == LocalDate.class) return LocalDate.parse(value.toString());
        if (target == LocalTime.class) return LocalTime.parse(value.toString());
        if (target.getName().startsWith("com.civicsphere.domain.")) {
            if (value instanceof Map<?, ?> map) {
                Object id = map.get("id");
                if (id == null) return null;
                return entityManager.find(target, Long.valueOf(id.toString()));
            }
            return entityManager.find(target, Long.valueOf(value.toString()));
        }
        return objectMapper.convertValue(value, target);
    }

    private Map<String, PropertyDescriptor> properties(Class<?> type) {
        Map<String, PropertyDescriptor> result = new HashMap<>();
        try {
            for (PropertyDescriptor pd : Introspector.getBeanInfo(type).getPropertyDescriptors()) {
                result.put(pd.getName(), pd);
            }
        } catch (Exception ex) {
            throw ApiException.badRequest("Cannot inspect entity");
        }
        return result;
    }
}
