package com.example.paypulse.seed.generator;

import com.example.paypulse.model.Acquirer;
import com.example.paypulse.model.Terminal;
import com.example.paypulse.seed.util.DataGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
@Profile("seed")
public class TransactionFactory {

    public static final String SOURCE_ID_PREFIX = "SEED-TXN-";

    private static final ZoneId ZAGREB = ZoneId.of("Europe/Zagreb");

    private static final String[] CARD_BRANDS = {"VISA", "MASTERCARD", "AMEX", "DINERS", "MAESTRO"};
    private static final String[] TYPES = {"SALE", "SALE_WITH_INSTALLMENTS", "REFUND", "STORNO", "TECHNICAL_REVERSAL"};
    private static final int[] TYPE_PERCENTS = {80, 8, 6, 4, 2};
    private static final int APPROVED_SALE_PERCENT = 86;
    private static final String[] SALES_CHANNELS = {"POS", "ECOM", "MOTO", "CONTACTLESS"};

    private final DataGenerator dataGenerator = new DataGenerator(new Random(98765));

    public SeedTransaction create(Random random, long sequence, List<Terminal> terminals, List<Acquirer> acquirers,
                                  LocalDateTime startDate, LocalDateTime endDate) {
        Terminal terminal = terminals.get(random.nextInt(terminals.size()));
        Acquirer acquirer = acquirers.get(random.nextInt(acquirers.size()));

        long secondsBetween = Duration.between(startDate, endDate).getSeconds();
        long randomSeconds = (long) (random.nextDouble() * secondsBetween);
        LocalDateTime transactionTime = startDate.plusSeconds(randomSeconds);

        String brand = CARD_BRANDS[random.nextInt(CARD_BRANDS.length)];
        String type = typeFor(random.nextInt(100));
        String channel = SALES_CHANNELS[random.nextInt(SALES_CHANNELS.length)];

        Map<String, Object> rawData = new HashMap<>();
        rawData.put("transaction_at", transactionTime.atZone(ZAGREB).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        rawData.put("type", type);
        rawData.put("card_brand", brand);
        rawData.put("sales_channel", channel);
        rawData.put("auth_code", dataGenerator.randomAuthCode());
        rawData.put("rrn", dataGenerator.randomRrn());
        rawData.put("masked_pan", dataGenerator.randomMaskedPan(brand));

        return new SeedTransaction(
                terminal.getIdTerminal(),
                acquirer.getIdAcquirer(),
                SOURCE_ID_PREFIX + sequence,
                BigDecimal.valueOf(random.nextDouble() * 1000 + 1).setScale(2, RoundingMode.HALF_UP),
                "EUR",
                statusFor(type, random.nextInt(100)),
                rawData
        );
    }

    static String typeFor(int percentile) {
        int upperBound = 0;
        for (int i = 0; i < TYPES.length; i++) {
            upperBound += TYPE_PERCENTS[i];
            if (percentile < upperBound) {
                return TYPES[i];
            }
        }
        throw new IllegalArgumentException("Percentile must be between 0 and 99: " + percentile);
    }

    static String statusFor(String type, int percentile) {
        return switch (type) {
            case "REFUND" -> "REFUNDED";
            case "STORNO", "TECHNICAL_REVERSAL" -> "CANCELLED";
            default -> percentile < APPROVED_SALE_PERCENT ? "APPROVED" : "DECLINED";
        };
    }
}
