package com.example.paypulse.service.impl;

import com.example.paypulse.dto.common.PageQuery;
import com.example.paypulse.dto.common.PageResponse;
import com.example.paypulse.dto.report.ReportCriteria;
import com.example.paypulse.dto.report.ReportHeaderResponse;
import com.example.paypulse.dto.report.ReportResponse;
import com.example.paypulse.dto.report.ReportRowResponse;
import com.example.paypulse.dto.report.ReportTransactionPageResponse;
import com.example.paypulse.dto.transaction.TransactionResponse;
import com.example.paypulse.exception.ApiException;
import com.example.paypulse.exception.ErrorCode;
import com.example.paypulse.exception.ResourceNotFoundException;
import com.example.paypulse.mapper.ReportMapper;
import com.example.paypulse.mapper.TransactionMapper;
import com.example.paypulse.model.Merchant;
import com.example.paypulse.model.Outlet;
import com.example.paypulse.repository.MerchantRepository;
import com.example.paypulse.repository.MerchantSpecifications;
import com.example.paypulse.repository.OutletRepository;
import com.example.paypulse.repository.OutletSpecifications;
import com.example.paypulse.repository.report.ReportQuery;
import com.example.paypulse.repository.report.ReportRepository;
import com.example.paypulse.repository.report.ReportRules;
import com.example.paypulse.security.CurrentOrganisationScope;
import com.example.paypulse.service.ReportPeriod;
import com.example.paypulse.service.ReportService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private static final Sort BY_NAME = Sort.by("name", "idOutlet");

    private final ReportPeriodResolver periodResolver;
    private final ReportRepository reportRepository;
    private final MerchantRepository merchantRepository;
    private final OutletRepository outletRepository;
    private final ReportMapper reportMapper;
    private final TransactionMapper transactionMapper;
    private final CurrentOrganisationScope organisationScope;
    private final Clock clock;

    public ReportServiceImpl(ReportPeriodResolver periodResolver,
                             ReportRepository reportRepository,
                             MerchantRepository merchantRepository,
                             OutletRepository outletRepository,
                             ReportMapper reportMapper,
                             TransactionMapper transactionMapper,
                             CurrentOrganisationScope organisationScope,
                             Clock clock) {
        this.periodResolver = periodResolver;
        this.reportRepository = reportRepository;
        this.merchantRepository = merchantRepository;
        this.outletRepository = outletRepository;
        this.reportMapper = reportMapper;
        this.transactionMapper = transactionMapper;
        this.organisationScope = organisationScope;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReport(ReportCriteria criteria, PageQuery pageQuery) {
        ReportPeriod period = periodResolver.resolve(criteria.type(), criteria.from(), criteria.to());
        Merchant merchant = visibleMerchant(criteria.merchantId());
        List<Outlet> outlets = selectedOutlets(criteria.merchantId(), criteria.outletIds());
        ReportQuery query = toQuery(criteria, period, pageQuery);
        long total = reportRepository.countTransactions(query);
        if (total == 0) {
            throw new ApiException(ErrorCode.NO_DATA);
        }
        ReportHeaderResponse header = reportMapper.toHeader(criteria.type(), merchant, period, outlets,
                clock.instant());
        List<ReportRowResponse> rows = reportRepository.findRows(query).stream()
                .map(data -> reportMapper.toRow(criteria.type(), data))
                .toList();
        return new ReportResponse(header, rows, reportMapper.toTotals(rows), transactionPage(query, total, pageQuery));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportTransactionPageResponse getTransactions(ReportCriteria criteria, Long afterId, int pageSize) {
        ReportPeriod period = periodResolver.resolve(criteria.type(), criteria.from(), criteria.to());
        visibleMerchant(criteria.merchantId());
        selectedOutlets(criteria.merchantId(), criteria.outletIds());
        ReportQuery query = toQuery(criteria, period, pageSize + 1, 0);
        List<TransactionResponse> items = reportRepository.findTransactionsAfter(query, afterId).stream()
                .map(transactionMapper::toResponse)
                .toList();
        if (items.size() <= pageSize) {
            return new ReportTransactionPageResponse(items, null);
        }
        List<TransactionResponse> page = items.subList(0, pageSize);
        return new ReportTransactionPageResponse(page, page.getLast().id());
    }

    private Merchant visibleMerchant(Long merchantId) {
        return merchantRepository.findOne(organisationScope.merchants().and(MerchantSpecifications.hasId(merchantId)))
                .orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));
    }

    private List<Outlet> selectedOutlets(Long merchantId, List<Long> outletIds) {
        List<Outlet> outlets = outletRepository.findAll(
                organisationScope.outlets().and(OutletSpecifications.belongsTo(merchantId)), BY_NAME);
        if (outletIds.isEmpty()) {
            return outlets;
        }
        Set<Long> merchantOutletIds = outlets.stream().map(Outlet::getIdOutlet).collect(Collectors.toSet());
        outletIds.stream().filter(id -> !merchantOutletIds.contains(id)).findFirst().ifPresent(id -> {
            throw new ResourceNotFoundException("Outlet", id);
        });
        return outlets.stream().filter(outlet -> outletIds.contains(outlet.getIdOutlet())).toList();
    }

    private PageResponse<TransactionResponse> transactionPage(ReportQuery query, long total, PageQuery pageQuery) {
        List<TransactionResponse> items = query.offset() >= total
                ? List.of()
                : reportRepository.findTransactionPage(query).stream().map(transactionMapper::toResponse).toList();
        return new PageResponse<>(items, pageQuery.page(), pageQuery.pageSize(), total);
    }

    private ReportQuery toQuery(ReportCriteria criteria, ReportPeriod period, PageQuery pageQuery) {
        return toQuery(criteria, period, pageQuery.pageSize(), (long) pageQuery.page() * pageQuery.pageSize());
    }

    private ReportQuery toQuery(ReportCriteria criteria, ReportPeriod period, int limit, long offset) {
        return new ReportQuery(
                organisationScope.organisationId(),
                criteria.merchantId(),
                criteria.outletIds(),
                criteria.type().unit(),
                ReportRules.ZONE,
                period.start(),
                period.end(),
                limit,
                offset
        );
    }
}
