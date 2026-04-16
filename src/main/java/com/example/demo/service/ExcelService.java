package com.example.demo.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
import com.example.demo.entity.Product;

@Service
public class ExcelService {

    public List<Product> excelToProducts(InputStream is) {
        try {
            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheetAt(0); // Lấy sheet đầu tiên
            List<Product> products = new ArrayList<>();
            DataFormatter dataFormatter = new DataFormatter(); // Helper để đọc mọi loại dữ liệu thành String

            int rowIndex = 0;
            for (Row row : sheet) {
                // Bỏ qua dòng tiêu đề (Header)
                if (rowIndex == 0) {
                    rowIndex++;
                    continue;
                }

                Product product = new Product();
                // Quy ước cột trong Excel:
                // 0: PN | 1: SN | 2: Desc | 3: Status | 4: PO | 5: Shelf | 6: Kho | 7: Contract | 8: EU | 9: Note
                
                product.setPartNumber(dataFormatter.formatCellValue(row.getCell(0)));
                product.setSerialNumber(dataFormatter.formatCellValue(row.getCell(1)));
                product.setDescription(dataFormatter.formatCellValue(row.getCell(2)));
                
                String status = dataFormatter.formatCellValue(row.getCell(3));
                // Nếu file Excel để trống status, mặc định là Stock-in
                product.setAction((status == null || status.isEmpty()) ? "Stock-in" : status);
                
                product.setPo(dataFormatter.formatCellValue(row.getCell(4)));
                product.setShelfLocation(dataFormatter.formatCellValue(row.getCell(5)));
                product.setWarehouse(dataFormatter.formatCellValue(row.getCell(6)));
                product.setContract(dataFormatter.formatCellValue(row.getCell(7)));
                product.setEu(dataFormatter.formatCellValue(row.getCell(8)));
                product.setNote(dataFormatter.formatCellValue(row.getCell(9)));

                // Chỉ thêm nếu có Part Number (tránh dòng trống)
                if (product.getPartNumber() != null && !product.getPartNumber().isEmpty()) {
                    products.add(product);
                }
            }
            workbook.close();
            return products;
        } catch (IOException e) {
            throw new RuntimeException("Lỗi đọc file Excel: " + e.getMessage());
        }
    }
}