package com.example.demo.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort; 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // Import để xử lý file
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.ExcelService; // Import Service xử lý Excel

@Controller
public class MainController {

    @Autowired
    private ProductRepository productRepository;

    // TIÊM SERVICE EXCEL VÀO ĐỂ DÙNG
    @Autowired
    private ExcelService excelService;

    // --- 1. TRANG CHỦ (Hiển thị, Tìm kiếm, Sắp xếp, Thống kê) ---
    @GetMapping("/")
    public String viewHomePage(Model model, 
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "contract", required = false) String contract,
                               @RequestParam(value = "editId", required = false) Long editId,
                               @RequestParam(value = "sort", required = false) String sort) {
        List<Product> listProducts;

        // Logic Tìm kiếm & Sắp xếp
        if (keyword != null && !keyword.isEmpty()) {
            listProducts = productRepository.searchProducts(keyword);
        } else if ("asc".equals(sort)) {
            listProducts = productRepository.findAll(Sort.by(Sort.Direction.ASC, "action"));
        } else if ("desc".equals(sort)) {
            listProducts = productRepository.findAll(Sort.by(Sort.Direction.DESC, "action"));
        } else {
            listProducts = productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        }

        // Lọc theo contract nếu có
        if (contract != null && !contract.isEmpty()) {
            listProducts = listProducts.stream()
                .filter(p -> contract.equals(p.getContract()))
                .toList();
        }

        model.addAttribute("listProducts", listProducts);
        model.addAttribute("keyword", keyword);
        model.addAttribute("contract", contract);
        model.addAttribute("sort", sort); 

        // Tính tổng Stock-in / Stock-out
        long totalIn = listProducts.stream().filter(p -> "Stock-in".equals(p.getAction())).count();
        long totalOut = listProducts.stream().filter(p -> "Stock-out".equals(p.getAction())).count();
        model.addAttribute("totalIn", totalIn);
        model.addAttribute("totalOut", totalOut);

        // Lấy danh sách contracts cho dropdown
        List<String> allContracts = productRepository.getAllContracts();
        model.addAttribute("allContracts", allContracts);

        // Logic Form Sửa/Thêm mới
        if (editId != null) {
            Product editProduct = productRepository.findById(editId).orElse(new Product());
            model.addAttribute("newProduct", editProduct);
        } else {
            Product p = new Product();
            p.setAction("Stock-in"); // Mặc định là Stock-in
            model.addAttribute("newProduct", p);
        }

        return "index";
    }

    // --- 2. LƯU SẢN PHẨM ---
    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute("newProduct") Product product,
                              @RequestParam(value = "filterKeyword", required = false) String keyword,
                              @RequestParam(value = "filterContract", required = false) String contract,
                              @RequestParam(value = "filterSort", required = false) String sort,
                              RedirectAttributes redirectAttributes) {
        productRepository.save(product);
        
        // Giữ lại các tham số tìm kiếm khi redirect
        if (keyword != null && !keyword.isEmpty()) {
            redirectAttributes.addAttribute("keyword", keyword);
        }
        if (contract != null && !contract.isEmpty()) {
            redirectAttributes.addAttribute("contract", contract);
        }
        if (sort != null && !sort.isEmpty()) {
            redirectAttributes.addAttribute("sort", sort);
        }
        
        return "redirect:/";
    }

    // --- 3. XÓA SẢN PHẨM ---
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable(value = "id") Long id,
                                @RequestParam(value = "keyword", required = false) String keyword,
                                @RequestParam(value = "contract", required = false) String contract,
                                @RequestParam(value = "sort", required = false) String sort,
                                RedirectAttributes redirectAttributes) {
        productRepository.deleteById(id);
        
        // Giữ lại các tham số tìm kiếm khi redirect
        if (keyword != null && !keyword.isEmpty()) {
            redirectAttributes.addAttribute("keyword", keyword);
        }
        if (contract != null && !contract.isEmpty()) {
            redirectAttributes.addAttribute("contract", contract);
        }
        if (sort != null && !sort.isEmpty()) {
            redirectAttributes.addAttribute("sort", sort);
        }
        
        return "redirect:/";
    }

    // --- 4. TRANG HỢP ĐỒNG ---
    @GetMapping("/contracts")
    public String viewContracts(Model model, @RequestParam(value = "contractName", required = false) String contractName) {
        List<String> allContracts = productRepository.getAllContracts();
        model.addAttribute("allContracts", allContracts);

        if (contractName != null && !contractName.isEmpty()) {
            List<Product> products = productRepository.findByContract(contractName);
            model.addAttribute("listProducts", products);
            model.addAttribute("selectedContract", contractName);
        }
        return "contracts";
    }

    // --- 5. [MỚI] IMPORT FILE EXCEL ---
    @PostMapping("/import")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return "redirect:/"; 
        }
        try {
            // Gọi Service để đọc file và chuyển thành List Product
            List<Product> products = excelService.excelToProducts(file.getInputStream());
            
            // Lưu toàn bộ vào Database
            productRepository.saveAll(products);
            
        } catch (Exception e) {
            e.printStackTrace(); // In lỗi ra Console nếu có
        }
        return "redirect:/";
    }
}