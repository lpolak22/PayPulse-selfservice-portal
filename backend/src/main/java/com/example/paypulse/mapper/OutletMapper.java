package com.example.paypulse.mapper;

import com.example.paypulse.dto.merchant.MerchantDetailsResponse;
import com.example.paypulse.dto.outlet.OutletDetailsResponse;
import com.example.paypulse.dto.outlet.OutletResponse;
import com.example.paypulse.dto.terminal.TerminalResponse;
import com.example.paypulse.model.Merchant;
import com.example.paypulse.model.Outlet;
import com.example.paypulse.model.Terminal;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutletMapper {

    public OutletResponse toResponse(Outlet outlet, long terminalCount) {
        return new OutletResponse(
                outlet.getIdOutlet(),
                outlet.getSourceId(),
                outlet.getName(),
                outlet.getAddress(),
                outlet.getCity(),
                outlet.getPostalCode(),
                outlet.getStatus(),
                terminalCount
        );
    }

    public MerchantDetailsResponse.OutletItem toItem(Outlet outlet, long terminalCount) {
        return new MerchantDetailsResponse.OutletItem(
                outlet.getIdOutlet(),
                outlet.getSourceId(),
                outlet.getName(),
                outlet.getAddress(),
                outlet.getCity(),
                outlet.getPostalCode(),
                outlet.getStatus(),
                terminalCount
        );
    }

    public OutletDetailsResponse toDetailsResponse(Outlet outlet, List<Terminal> terminals) {
        Merchant merchant = outlet.getMerchant();
        return new OutletDetailsResponse(
                outlet.getIdOutlet(),
                outlet.getSourceId(),
                outlet.getName(),
                outlet.getAddress(),
                outlet.getCity(),
                outlet.getPostalCode(),
                outlet.getCountry(),
                outlet.getPhone(),
                outlet.getEmail(),
                outlet.getStatus(),
                new TerminalResponse.MerchantRef(merchant.getIdMerchant(), merchant.getName()),
                terminals.stream().map(OutletMapper::toTerminalItem).toList()
        );
    }

    private static OutletDetailsResponse.TerminalItem toTerminalItem(Terminal terminal) {
        return new OutletDetailsResponse.TerminalItem(
                terminal.getIdTerminal(),
                terminal.getTerminalId(),
                terminal.getType(),
                terminal.getStatus()
        );
    }
}
