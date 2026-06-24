package com.re.btth.service;

import com.re.btth.dto.request.MedicineRequest;
import com.re.btth.dto.response.MedicineResponse;
import com.re.btth.entity.Medicine;
import com.re.btth.exception.BadRequestException;
import com.re.btth.exception.ResourceNotFoundException;
import com.re.btth.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

    private final MedicineRepository medicineRepository;

    public List<MedicineResponse> getAllMedicines() {
        return medicineRepository.findAll().stream()
                .map(MedicineResponse::fromMedicine)
                .collect(Collectors.toList());
    }

    public MedicineResponse getMedicineById(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        return MedicineResponse.fromMedicine(medicine);
    }

    @Transactional
    public MedicineResponse createMedicine(MedicineRequest request) {
        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .description(request.getDescription())
                .manufacturer(request.getManufacturer())
                .price(request.getPrice())
                .quantityInStock(request.getQuantityInStock())
                .build();
        medicine = medicineRepository.save(medicine);
        log.info("Medicine created: {}", medicine.getName());
        return MedicineResponse.fromMedicine(medicine);
    }

    @Transactional
    public MedicineResponse updateMedicine(Long id, MedicineRequest request) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        medicine.setName(request.getName());
        medicine.setDescription(request.getDescription());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setPrice(request.getPrice());
        medicine.setQuantityInStock(request.getQuantityInStock());
        medicine = medicineRepository.save(medicine);
        log.info("Medicine updated: {}", medicine.getName());
        return MedicineResponse.fromMedicine(medicine);
    }

    @Transactional
    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        medicineRepository.delete(medicine);
        log.info("Medicine deleted: {}", medicine.getName());
    }
}
