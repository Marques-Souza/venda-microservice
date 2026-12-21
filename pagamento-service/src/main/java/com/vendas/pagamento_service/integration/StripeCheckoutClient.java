package com.vendas.pagamento_service.integration;

import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.checkout.SessionCreateParams;
import com.vendas.pagamento_service.event.OrderCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Component
public class StripeCheckoutClient {

    private final StripeClient stripe;
    private final String successUrl;
    private final String cancelUrl;

    public StripeCheckoutClient(
            @Value("${stripe.secret-key}") String secretKey,
            @Value("${stripe.success-url}") String successUrl,
            @Value("${stripe.cancel-url}") String cancelUrl){
        this.stripe = new StripeClient(secretKey);
        this.successUrl = successUrl;
        this.cancelUrl = cancelUrl;
    }

    public Session createCheckoutSession(OrderCreatedEvent event) throws StripeException {
        SessionCreateParams.Builder params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .setClientReferenceId(event.orderId().toString())
                .putMetadata("orderId", event.orderId().toString());

        for (OrderCreatedEvent.Item item : event.items()){
            params.addLineItem(SessionCreateParams.LineItem.builder()
                    .setQuantity(item.quantity().longValue())
                    .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency(event.currency().toLowerCase(Locale.ROOT))
                            .setUnitAmount(toCents(item.unitPrice()))
                            .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName(item.productName())
                                    .build())
                            .build())
                    .build());
        }

        RequestOptions options = RequestOptions.builder()
                .setIdempotencyKey("checkout-" + event.orderId())
                .setConnectTimeout(5_000)
                .setReadTimeout(15_000)
                .setMaxNetworkRetries(2)
                .build();

        return stripe.v1().checkout().sessions().create(params.build(), options);

    }

    private long toCents(BigDecimal amount){
        return amount.movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
