package com.example.paypulse.controller;

import com.example.paypulse.config.SecurityConfig;
import com.example.paypulse.dto.common.ErrorResponse;
import com.example.paypulse.dto.common.PageQuery;
import com.example.paypulse.dto.common.PageResponse;
import com.example.paypulse.dto.outlet.OutletDetailsResponse;
import com.example.paypulse.dto.outlet.OutletResponse;
import com.example.paypulse.dto.outlet.OutletSearchCriteria;
import com.example.paypulse.service.OutletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Outlets", description = "Outlets of merchants in the signed-in user's organisation")
@SecurityRequirement(name = SecurityConfig.BEARER_AUTH)
@ApiResponse(responseCode = "401", description = "UNAUTHORIZED: not signed in",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class OutletController {

    private static final String MERCHANT_NOT_FOUND =
            "NOT_FOUND: the merchant does not exist in the user's organisation";

    private final OutletService outletService;

    public OutletController(OutletService outletService) {
        this.outletService = outletService;
    }

    @GetMapping("/merchants/{merchantId}/outlets")
    @Operation(summary = "List a merchant's outlets", description = "Sorted by outlet name.")
    @ApiResponse(responseCode = "200", description = "One page of outlets")
    @ApiResponse(responseCode = "400", description = "VALIDATION_ERROR: status is unknown",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = MERCHANT_NOT_FOUND,
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PageResponse<OutletResponse> getOutlets(
            @Parameter(description = "Internal merchant ID (id in the merchant list)")
            @PathVariable Long merchantId,
            @Parameter(description = "Case-insensitive partial match on the outlet name, or the exact 7Pay outlet ID")
            @RequestParam(required = false) String search,
            @Parameter(description = "City name, ignoring case and surrounding spaces")
            @RequestParam(required = false) String city,
            @Parameter(description = "Case-insensitive status",
                    schema = @Schema(allowableValues = {"ACTIVE", "DEACTIVATED", "HOLD"}))
            @RequestParam(required = false) String status,
            @ParameterObject PageQuery pageQuery) {
        return outletService.getOutlets(merchantId, new OutletSearchCriteria(search, city, status), pageQuery);
    }

    @GetMapping("/merchants/{merchantId}/outlets/cities")
    @Operation(summary = "List the cities of a merchant's outlets",
            description = "Each city once, sorted by name, for the city filter. Outlets without a city are left out.")
    @ApiResponse(responseCode = "200", description = "City names")
    @ApiResponse(responseCode = "404", description = MERCHANT_NOT_FOUND,
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public List<String> getCities(
            @Parameter(description = "Internal merchant ID (id in the merchant list)")
            @PathVariable Long merchantId) {
        return outletService.getCities(merchantId);
    }

    @GetMapping("/outlets/{id}")
    @Operation(summary = "Get an outlet with its merchant and terminals",
            description = "Address and contact details, the parent merchant and all terminals assigned to the outlet.")
    @ApiResponse(responseCode = "200", description = "The outlet")
    @ApiResponse(responseCode = "404", description = "NOT_FOUND: the outlet does not exist in the user's organisation",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public OutletDetailsResponse getOutlet(
            @Parameter(description = "Internal outlet ID (id in the outlet list)")
            @PathVariable Long id) {
        return outletService.getOutlet(id);
    }
}
