package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.entity.Medicine;
import com.example.pharmacyservice.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @GetMapping("/{id}")
    public Medicine getMedicineById(@PathVariable Long id) {

        return medicineService.getMedicineById(id);
    }
    @PutMapping("/{id}")
    public Medicine updateMedicine(
            @PathVariable Long id,
            @RequestBody Medicine medicine) {

        medicine.setId(id);

        return medicineService.updateMedicine(medicine);
    }
    @PostMapping("/{id}/import")
    public Medicine importMedicine(
            @PathVariable Long id,
            @RequestParam Integer quantity) {

        return medicineService.importMedicine(id, quantity);
    }
}