package com.leandro.projeto_petshop_web.database.mongo;

import org.springframework.context.annotation.Lazy;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Antes de salvar um documento novo, preenche o campo @Id numérico (Long ou Integer)
 * com o próximo valor da sequência da coleção. Assim os services, controllers e DTOs
 * continuam trabalhando com ids Long como no PostgreSQL.
 */
@Component
public class SequenceIdListener extends AbstractMongoEventListener<Object> {

    private final SequenceGeneratorService sequenceGenerator;
    private final Map<Class<?>, Optional<Field>> idFields = new ConcurrentHashMap<>();

    public SequenceIdListener(@Lazy SequenceGeneratorService sequenceGenerator) {
        this.sequenceGenerator = sequenceGenerator;
    }

    @Override
    public void onBeforeConvert(BeforeConvertEvent<Object> event) {
        Object entity = event.getSource();
        Optional<Field> idField = idFields.computeIfAbsent(entity.getClass(), this::findNumericIdField);
        if (idField.isEmpty()) {
            return;
        }

        Field field = idField.get();
        if (ReflectionUtils.getField(field, entity) != null) {
            return; // já possui id: é uma atualização
        }

        long next = sequenceGenerator.next(event.getCollectionName());
        if (field.getType() == Integer.class) {
            ReflectionUtils.setField(field, entity, Math.toIntExact(next));
        } else {
            ReflectionUtils.setField(field, entity, next);
        }
    }

    private Optional<Field> findNumericIdField(Class<?> type) {
        Field[] found = new Field[1];
        ReflectionUtils.doWithFields(type, field -> {
            if (found[0] == null && field.isAnnotationPresent(Id.class)
                    && (field.getType() == Long.class || field.getType() == Integer.class)) {
                ReflectionUtils.makeAccessible(field);
                found[0] = field;
            }
        });
        return Optional.ofNullable(found[0]);
    }
}
