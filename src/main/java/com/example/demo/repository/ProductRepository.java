package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.example.demo.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Tìm kiếm chung (như cũ)
    @Query("SELECT p FROM Product p WHERE p.partNumber LIKE %:keyword% OR p.serialNumber LIKE %:keyword% OR p.description LIKE %:keyword%")
    List<Product> searchProducts(String keyword);

    // 1. Lấy danh sách TÊN CÁC HỢP ĐỒNG (Không trùng lặp, bỏ qua cái rỗng)
    @Query("SELECT DISTINCT p.contract FROM Product p WHERE p.contract IS NOT NULL AND p.contract <> ''")
    List<String> getAllContracts();

    // 2. Tìm sản phẩm theo đúng tên Hợp Đồng
    List<Product> findByContract(String contract);
}