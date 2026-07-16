package com.biddy.productservice.infra.persistence;

import com.biddy.productservice.domain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import com.biddy.productservice.domain.model.SaleType;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface ProductJpaRepository extends JpaRepository<Product, Long> {
    List<Product> findBySellerId(Long sellerId);

    List<Product> findBySaleType(SaleType saleType);

    @Query("SELECT p FROM Product p WHERE p.status NOT IN ('SOLD_OUT', 'HIDDEN')")
    List<Product> findAllVisible();

    @Query("SELECT p FROM Product p WHERE p.saleType = :saleType AND p.status NOT IN ('SOLD_OUT', 'HIDDEN')")
    List<Product> findBySaleTypeVisible(@Param("saleType") SaleType saleType);

    @Modifying
    @Query(value = """
            UPDATE product
            SET embedding = CAST(:embedding AS vector),
                source_text = :embeddingText,
                embedding_updated_at = CURRENT_TIMESTAMP
            WHERE id = :productId
            """, nativeQuery = true)
    void upsertEmbedding(@Param("productId") Long productId,
                         @Param("embeddingText") String embeddingText,
                         @Param("embedding") String embedding);

    @Query(value = """
            SELECT p.*
            FROM "product" p
            WHERE p.status NOT IN ('SOLD_OUT', 'HIDDEN')
            AND p.embedding IS NOT NULL
            ORDER BY p.embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<Product> searchByEmbedding(@Param("embedding") String embedding,
                                    @Param("limit") int limit);

    @Query(value = """
            SELECT p.*
            FROM product p
            WHERE p.id NOT IN (:productIds)
            AND p.embedding IS NOT NULL
            ORDER BY p.embedding <=> (SELECT AVG(embedding) FROM product WHERE id IN (:productIds))
            LIMIT 5
""",nativeQuery = true)
    List<Product> getRecommendItemByEmbedding(
            @Param("productIds") List<Long> productIds
    );




}
