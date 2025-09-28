package com.payment.manage.service;

import com.payment.manage.dtos.PaymentDTO;
import com.payment.manage.model.Payment;
import com.payment.manage.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repo;

    public PaymentDTO create(PaymentDTO dto){
        Payment p = new Payment();
        p.setOrderId(dto.getOrderId());
        p.setStatus(dto.getStatus());
        p = repo.save(p);
        dto.setId(p.getId());
        return dto;
    }

    public Optional<PaymentDTO> findByOrderId(Long orderId) {
        return repo.findByOrderId(orderId).map(p -> {
            PaymentDTO dto = new PaymentDTO();
            dto.setId(p.getId());
            dto.setOrderId(p.getOrderId());
            dto.setStatus(p.getStatus());
            return dto;
        });
    }
}
