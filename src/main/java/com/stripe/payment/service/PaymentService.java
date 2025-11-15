package com.stripe.payment.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.payment.dto.ProductRequest;
import com.stripe.payment.dto.StripeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Value("${stripe.secret.key}")
    private String secretKey;

    public StripeResponse checkoutProduct(ProductRequest productRequest) {

        // Need publication key, secret key from client
        // Stripe API need  productName, amount, quantity, currency and
        // returns sessionId and sessionUrl for payment
        // Also we can map success and cancel URLs
        // Payment amount would be in smallest currency unit e.g cents for USD and paisa for INR

       Stripe.apiKey = secretKey;

        SessionCreateParams.LineItem.PriceData.ProductData productData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(productRequest.getName()).build();

        SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency(productRequest.getCurrency() != null ? productRequest.getCurrency() : "usd")
                .setUnitAmount(productRequest.getAmount())
                .setProductData(productData)
                .build();

        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(productRequest.getQuantity())
                .setPriceData(priceData)
                .build();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:8080/success")
                .setCancelUrl("http://localhost:8080/cancel")
                .addLineItem(lineItem)
                .build();

        Session session = null;
        try {
            session = Session.create(params);
        } catch (StripeException e) {
            throw new RuntimeException("Stripe session creation failed: " + e.getMessage());
        }

        return StripeResponse.builder()
                .status("SUCCESS")
                .message("Payment Session Created Successfully and Split Payment Initiated")
                .sessionId(session.getId())
                .checkoutUrl(session.getUrl())
                .build();
    }

//        // SPLIT PAYMENT LOGIC (executed after payment confirmation)
//        // Example connected account IDs (replace with actual IDs)
//        String brokerAccountId = "acct_broker";
//        String insurerAccountId = "acct_insurer";
//        String platformAccountId = "acct_platform";
//        long splitAmount = productRequest.getAmount() / 3; // Split equally
//
//        // In real implementation, this should be triggered after payment confirmation (webhook)
//        try {
//            // Transfer to Broker
//            TransferCreateParams brokerTransferParams = TransferCreateParams.builder()
//                    .setAmount(splitAmount)
//                    .setCurrency(productRequest.getCurrency() != null ? productRequest.getCurrency() : "usd")
//                    .setDestination(brokerAccountId)
//                    .setSourceTransaction(session.getPaymentIntent())
//                    .build();
//            Transfer.create(brokerTransferParams);
//
//            // Transfer to Insurer
//            TransferCreateParams insurerTransferParams = TransferCreateParams.builder()
//                    .setAmount(splitAmount)
//                    .setCurrency(productRequest.getCurrency() != null ? productRequest.getCurrency() : "usd")
//                    .setDestination(insurerAccountId)
//                    .setSourceTransaction(session.getPaymentIntent())
//                    .build();
//            Transfer.create(insurerTransferParams);
//
//            // Transfer to Platform Provider
//            TransferCreateParams platformTransferParams = TransferCreateParams.builder()
//                    .setAmount(splitAmount)
//                    .setCurrency(productRequest.getCurrency() != null ? productRequest.getCurrency() : "usd")
//                    .setDestination(platformAccountId)
//                    .setSourceTransaction(session.getPaymentIntent())
//                    .build();
//            Transfer.create(platformTransferParams);
//        } catch (StripeException e) {
//            throw new RuntimeException("Split payment failed: " + e.getMessage());
//        }

}
