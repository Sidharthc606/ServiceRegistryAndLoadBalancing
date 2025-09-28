package com.order.management.service;

import com.order.management.dtos.OrderResponse;
import com.order.management.dtos.PaymentResponse;
import com.order.management.feignClient.PaymentClient;
import com.order.management.model.Orders;
import com.order.management.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final WebClient.Builder webClientBuilder;
    private final PaymentClient paymentClient;

    public Orders createOrder(Orders order) {
        return orderRepository.save(order);
    }

    public OrderResponse getOrder(Long id) {
        Optional<Orders> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return null;
        }

        Orders order = orderOpt.get();

        //REST TEMPLATE
//        String url = "http://localhost:8085/payments/" + id;
//        ResponseEntity<PaymentResponse> response = restTemplate.getForEntity(url, PaymentResponse.class);


        //WEB CLIENT
        WebClient webClient = webClientBuilder.baseUrl("http://localhost:8085").build();

        PaymentResponse response = webClient.get()
                .uri("/payments/{orderId}", id)
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .onErrorReturn(new PaymentResponse(id, "NOT_FOUND"))
                .block();

        //Feign Client
//        PaymentResponse paymentResponse;
//        try {
//            paymentResponse = paymentClient.getPaymentByOrderId(id);
//        } catch (Exception e) {
//            paymentResponse = new PaymentResponse(id, "NOT_FOUND");
//        }

//        String paymentStatus = response.getBody() != null ? response.getBody().getStatus() : "NOT_FOUND";
        String paymentStatus = response != null ? response.getStatus() : "NOT_FOUND";

        return OrderResponse.builder()
                .id(order.getId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .paymentStatus(paymentStatus)
                .build();
    }
}
