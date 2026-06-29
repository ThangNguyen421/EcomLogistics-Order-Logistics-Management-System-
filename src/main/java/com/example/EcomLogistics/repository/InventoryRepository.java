package com.example.EcomLogistics.repository;

import com.example.EcomLogistics.model.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Kỹ thuật nâng cao: Khóa bi quan (Pessimistic Write)
    // Câu lệnh này tương đương với: SELECT * FROM inventory WHERE product_id = ? FOR UPDATE;
    // Nó sẽ khóa dòng này lại, bắt các luồng (thread) khác phải xếp hàng đợi cho đến khi luồng hiện tại xử lý xong đơn hàng.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findByProductIdForUpdate(@Param("productId") Long productId);

    Optional<Inventory> findByProductId(Long productId);
}