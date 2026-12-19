package com.vendas.pedido_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ShippingAddress {

    @Column(name = "shipping_street", nullable = false, length = 150)
    private String street;

    @Column(name = "shipping_number", nullable = false, length = 10)
    private String number;

    @Column(name = "shipping_complement", length = 100)
    private String complement;

    @Column(name = "shipping_neighborhood", nullable = false, length = 100)
    private String neighborhood;

    @Column(name = "shipping_city", nullable = false, length = 100)
    private String city;

    @Column(name = "shipping_state", nullable = false, length = 2)
    private String state;

    @Column(name = "shipping_zip_code", nullable = false, length = 8)
    private String zipCode;

}
