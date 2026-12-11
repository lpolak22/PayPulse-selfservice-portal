package com.example.paypulse.dto.outlet;

import com.example.paypulse.dto.terminal.TerminalResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record OutletDetailsResponse(
        Long id,
        String outletId,
        String name,
        String address,
        String city,
        String postalCode,
        String country,
        String phone,
        String email,
        String status,
        TerminalResponse.MerchantRef merchant,
        @Schema(description = "All terminals assigned to the outlet, sorted by TID")
        List<TerminalItem> terminals
) {

    public OutletDetailsResponse {
        terminals = List.copyOf(terminals);
    }

    public record TerminalItem(Long id, String terminalId, String type, String status) {
    }
}
