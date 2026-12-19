
package com.opencart.models;

public record AddressData(
        String firstName,
        String lastName,
        String company,
        String address1,
        String address2,
        String city,
        String postcode,
        String country,
        String region
) {
}
