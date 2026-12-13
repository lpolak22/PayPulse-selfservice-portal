package com.example.paypulse.data.report

const val TWO_OUTLETS = """[{"id":1,"name":"Alpha"},{"id":2,"name":"Beta"}]"""

fun reportJson(total: Long, transactionIds: List<Long>, grossTotal: String = "30.00", page: Int = 0): String = """
    {"header":{"type":"WEEKLY","merchant":{"id":7,"name":"Report merchant"},
    "period":{"from":"2026-11-02","to":"2026-11-29"},"outlets":$TWO_OUTLETS,
    "currency":"EUR","generatedAt":"2026-12-01T08:00:00Z"},
    "rows":[{"periodStart":"2026-11-02","periodEnd":"2026-11-08","outlet":{"id":1,"name":"Alpha"},
    "transactionCount":3,"refundCount":1,"gross":30.00,"refunds":5.00}],
    "totals":{"transactionCount":3,"refundCount":1,"gross":$grossTotal,"refunds":5.00,"currency":"EUR"},
    "transactions":{"items":[${transactionIds.joinToString(",") { transactionJson(it) }}],
    "page":$page,"pageSize":100,"total":$total}}
"""

fun transactionJson(id: Long): String = """
    {"id":$id,"transactionAt":"2026-11-02T09:15:00Z","amount":10.00,"currency":"EUR","status":"APPROVED",
    "type":"SALE","cardBrand":"VISA","maskedPan":"411111******1111","salesChannel":"POS",
    "outletName":"Alpha","terminalId":"T-1","authCode":"A1","rrn":"R1"}
"""

fun transactionPageJson(transactionIds: List<Long>, nextAfterId: Long?): String = """
    {"items":[${transactionIds.joinToString(",") { transactionJson(it) }}],"nextAfterId":$nextAfterId}
"""

fun errorJson(code: String): String = """{"code":"$code","message":"x","fieldErrors":[]}"""
