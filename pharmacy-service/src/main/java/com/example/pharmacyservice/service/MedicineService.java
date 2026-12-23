package com.example.pharmacyservice.service;

import com.example.pharmacyservice.entity.Medicine;
import com.example.pharmacyservice.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final PharmacyAlertPublisher alertPublisher;

    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        log.info("CACHE MISS - Truy vấn PostgreSQL với ID: {}", id);

        return medicineRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy thuốc ID: " + id));
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    public Medicine updateMedicine(Medicine medicine) {
        log.info("Cập nhật thuốc ID: {}", medicine.getId());

        Medicine existing = medicineRepository.findById(medicine.getId())
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy thuốc ID: " + medicine.getId()));

        existing.setName(medicine.getName());
        existing.setDescription(medicine.getDescription());
        existing.setPrice(medicine.getPrice());
        existing.setQuantity(medicine.getQuantity());
        existing.setCategory(medicine.getCategory());

        return medicineRepository.save(existing);
    }

    @Transactional
    @CacheEvict(value = "medicines", key = "#id")
    public Medicine importMedicine(Long id, Integer importQuantity) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy thuốc ID: " + id));

        medicine.setQuantity(medicine.getQuantity() + importQuantity);

        Medicine savedMedicine = medicineRepository.save(medicine);

        // Gửi thông báo sau khi nhập hàng thành công
        alertPublisher.publishImportAlert(
                importQuantity,
                medicine.getName()
        );

        return savedMedicine;
    }
}
