package com.biddy.productservice.infra.persistence;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEmbeddingSchemaInitializer {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void initialize() {
        try {
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS vector");
            jdbcTemplate.execute("ALTER TABLE product ADD COLUMN IF NOT EXISTS embedding VECTOR(1536)");
            jdbcTemplate.execute("ALTER TABLE product ADD COLUMN IF NOT EXISTS source_text TEXT");
            jdbcTemplate.execute("ALTER TABLE product ADD COLUMN IF NOT EXISTS embedding_updated_at TIMESTAMP");
            jdbcTemplate.execute("""
                    CREATE INDEX IF NOT EXISTS idx_product_embedding_vector
                    ON product
                    USING hnsw (embedding vector_cosine_ops)
                    """);
        } catch (Exception exception) {
            log.warn("pgvector 스키마 초기화 실패. message={}", exception.getMessage());
        }
    }
}
