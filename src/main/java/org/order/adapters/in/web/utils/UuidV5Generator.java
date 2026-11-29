package org.order.adapters.in.web.utils;

import com.fasterxml.uuid.Generators;
import java.util.UUID;

public class UuidV5Generator {
    private static final UUID NAMESPACE = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
    public static UUID generate(UUID customerId, String transactionId) {
        return Generators.nameBasedGenerator(NAMESPACE).generate(customerId + ":" + transactionId);
    }
}
