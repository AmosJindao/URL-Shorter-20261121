// k6 load test: redirect cache-hit latency + create throughput.
// Usage: BASE_URL=http://localhost:8080 API_KEY=... CODE=abc1234 k6 run apps/backend/load/k6-redirect.js
import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    redirect: {
      executor: 'constant-vus', vus: 20, duration: '30s',
      exec: 'redirect',
    },
    create: {
      executor: 'constant-arrival-rate', rate: 5, timeUnit: '1s',
      duration: '30s', preAllocatedVUs: 5, exec: 'create',
    },
  },
  thresholds: {
    'http_req_duration{scenario:redirect}': ['p(95)<50'],
    'http_req_failed{scenario:redirect}': ['rate<0.01'],
  },
};

const BASE = __ENV.BASE_URL || 'http://localhost:8080';
const KEY = __ENV.API_KEY || '';
const CODE = __ENV.CODE || '';

export function redirect() {
  const res = http.get(`${BASE}/${CODE}`, { redirects: 0 });
  check(res, { '302': (r) => r.status === 302 });
}

export function create() {
  const res = http.post(`${BASE}/api/v1/links`,
    JSON.stringify({ destinationUrl: 'https://example.com/load' }),
    { headers: { 'Content-Type': 'application/json', 'X-Api-Key': KEY } });
  check(res, { '201 or 429': (r) => r.status === 201 || r.status === 429 });
}
