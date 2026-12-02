import http from 'k6/http';
import { check, fail, sleep } from 'k6';
import { textSummary } from 'https://jslib.k6.io/k6-summary/0.1.0/index.js';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const EMAIL = __ENV.PP_EMAIL || 'user1.zagreb-retail-group@paypulse.test';
const PASSWORD = __ENV.PP_PASSWORD || 'Password123!';
const RESULTS_DIR = __ENV.RESULTS_DIR || 'load-test/results';
const TO = __ENV.TO || new Date().toISOString().slice(0, 10);
const PAGE_SIZE = 100;
const DAY_MS = 24 * 60 * 60 * 1000;

const TYPES = [
    { type: 'DAILY', months: 3 },
    { type: 'WEEKLY', months: 13 },
    { type: 'MONTHLY', months: 13 },
];
const PAGES = ['first', 'last'];

export const options = {
    vus: Number(__ENV.VUS || 10),
    duration: __ENV.DURATION || '5m',
    thresholds: Object.assign({
        http_req_duration: ['p(95)<3000'],
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
    }, perTagThresholds()),
};

export function setup() {
    const login = http.post(`${BASE_URL}/api/auth/login`, JSON.stringify({ email: EMAIL, password: PASSWORD }),
        { headers: { 'Content-Type': 'application/json' }, tags: { page: 'setup' } });
    if (login.status !== 200) {
        fail(`Login failed with status ${login.status}`);
    }
    const token = login.json('accessToken');
    const merchants = http.get(`${BASE_URL}/api/merchants?pageSize=100`,
        { headers: authHeaders(token), tags: { page: 'setup' } });
    if (merchants.status !== 200) {
        fail(`Merchant list failed with status ${merchants.status}`);
    }
    const reports = [];
    merchants.json('items').forEach((merchant) => {
        TYPES.forEach((type) => reports.push(...sampleReport(token, merchant.id, type)));
    });
    if (reports.length === 0) {
        fail('No merchant has report data in the chosen range');
    }
    return { token, reports };
}

export default function (data) {
    const report = data.reports[Math.floor(Math.random() * data.reports.length)];
    const pageName = PAGES[Math.floor(Math.random() * PAGES.length)];
    const page = pageName === 'first' ? 0 : report.lastPage;
    const params = reportParams(report).concat([['page', page], ['pageSize', PAGE_SIZE]]);
    const response = http.get(`${BASE_URL}/api/reports?${toQueryString(params)}`, {
        headers: authHeaders(data.token),
        tags: { name: `report_${report.type}_${pageName}`, type: report.type, page: pageName },
    });
    check(response, {
        'status is 200': (r) => r.status === 200,
        'has rows and transactions': (r) => r.status === 200
            && Array.isArray(r.json('rows')) && r.json('transactions.items').length > 0,
    });
    sleep(1 + Math.random() * 2);
}

export function handleSummary(data) {
    const stamp = new Date().toISOString().replace(/[:.]/g, '-');
    const result = { stdout: textSummary(data, { indent: ' ', enableColors: true }) };
    result[`${RESULTS_DIR}/report-${stamp}.json`] = JSON.stringify(data, null, 2);
    result[`${RESULTS_DIR}/report-${stamp}.txt`] = textSummary(data, { indent: ' ', enableColors: false });
    return result;
}

function sampleReport(token, merchantId, type) {
    const report = { merchantId, type: type.type, from: fromDate(type.months), to: TO };
    const params = reportParams(report).concat([['page', 0], ['pageSize', PAGE_SIZE]]);
    const response = http.get(`${BASE_URL}/api/reports?${toQueryString(params)}`,
        { headers: authHeaders(token), tags: { page: 'setup' } });
    if (response.status === 404) {
        return [];
    }
    if (response.status !== 200) {
        fail(`Sample report failed with status ${response.status}`);
    }
    const total = response.json('transactions.total');
    return [Object.assign(report, { lastPage: Math.ceil(total / PAGE_SIZE) - 1 })];
}

function perTagThresholds() {
    const thresholds = {};
    PAGES.forEach((page) => {
        thresholds[`http_req_duration{page:${page}}`] = ['p(95)<3000'];
    });
    TYPES.forEach((type) => {
        thresholds[`http_req_duration{type:${type.type}}`] = ['p(95)<3000'];
    });
    return thresholds;
}

function fromDate(months) {
    const from = new Date(`${TO}T00:00:00Z`);
    from.setUTCMonth(from.getUTCMonth() - months);
    return new Date(from.getTime() + DAY_MS).toISOString().slice(0, 10);
}

function reportParams(report) {
    return [['merchantId', report.merchantId], ['type', report.type], ['from', report.from], ['to', report.to]];
}

function toQueryString(params) {
    return params.map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(value)}`).join('&');
}

function authHeaders(token) {
    return { Authorization: `Bearer ${token}` };
}
