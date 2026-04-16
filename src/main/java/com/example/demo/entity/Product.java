package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String partNumber;
    private String serialNumber;
    private String description;
    
    private String eu;            
    private String warehouse;     
    private String shelfLocation; 
    private String contract;      
    
    private String action;        
    private String po;            
    private String partSN;        

    // --- THÊM MỚI BIẾN NOTE ---
    @Column(columnDefinition = "TEXT")
    private String note;          
    // ---------------------------

    // --- GETTER & SETTER ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getEu() { return eu; }
    public void setEu(String eu) { this.eu = eu; }
    public String getWarehouse() { return warehouse; }
    public void setWarehouse(String warehouse) { this.warehouse = warehouse; }
    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }
    public String getContract() { return contract; }
    public void setContract(String contract) { this.contract = contract; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getPo() { return po; }
    public void setPo(String po) { this.po = po; }
    public String getPartSN() { return partSN; }
    public void setPartSN(String partSN) { this.partSN = partSN; }

    // --- GETTER/SETTER CHO NOTE ---
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}