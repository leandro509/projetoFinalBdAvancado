package com.leandro.projeto_petshop_web.database.mongo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Contador usado para gerar ids numéricos (1, 2, 3...) por coleção,
 * substituindo o GenerationType.IDENTITY do PostgreSQL.
 * Ex.: { _id: "pets", seq: 5 }
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "database_sequences")
public class DatabaseSequence {
    @Id
    private String id;
    private long seq;
}
