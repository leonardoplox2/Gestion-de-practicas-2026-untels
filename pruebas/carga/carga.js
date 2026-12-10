// Escenario de rendimiento (Avance 3, Tabla 4): 100 usuarios concurrentes, p95 <= 2 s.
// Uso: docker run --rm -i --network host grafana/k6 run - < pruebas/carga/carga.js
// (en Windows con Docker Desktop: añade -e BASE=http://host.docker.internal:8080 -e KC=http://host.docker.internal:8180)
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE = __ENV.BASE || 'http://localhost:8080';
const KC = __ENV.KC || 'http://localhost:8180';

export const options = {
  scenarios: {
    usuarios: { executor: 'ramping-vus', startVUs: 0, stages: [
      { duration: '30s', target: 100 },
      { duration: '1m', target: 100 },
      { duration: '15s', target: 0 },
    ] },
  },
  thresholds: {
    http_req_duration: ['p(95)<2000'],
    http_req_failed: ['rate<0.01'],
  },
};

// Lecturas habituales de cada rol (las escrituras cambian el estado de la demo).
const PERFILES = [
  { usuario: 'estudiante.demo', rutas: ['/api/practicas/yo', '/api/practicas/yo/cierre', '/api/practicas/notificaciones'] },
  { usuario: 'estudiante4.demo', rutas: ['/api/practicas/yo/horas', '/api/practicas/yo/plaza', '/api/practicas/notificaciones'] },
  { usuario: 'docente.demo', rutas: ['/api/practicas/supervision', '/api/practicas/docente/expedientes', '/api/practicas/reuniones'] },
  { usuario: 'presidente.demo', rutas: ['/api/practicas/expedientes?estado=POR_ASIGNAR', '/api/practicas/formalizacion', '/api/practicas/cierres'] },
  { usuario: 'director.demo', rutas: ['/api/practicas/solicitudes', '/api/practicas/reportes?desde=2026-01-01&hasta=2026-12-31', '/api/practicas/incidencias'] },
];

export function setup() {
  return PERFILES.map((p) => {
    const r = http.post(`${KC}/realms/sgpp/protocol/openid-connect/token`,
      { grant_type: 'password', client_id: 'sgpp-frontend', username: p.usuario, password: 'demo' });
    return { ...p, token: r.json('access_token') };
  });
}

export default function (perfiles) {
  const p = perfiles[__VU % perfiles.length];
  for (const ruta of p.rutas) {
    const r = http.get(`${BASE}${ruta}`, { headers: { Authorization: `Bearer ${p.token}` }, tags: { ruta: ruta.split('?')[0] } });
    check(r, { 'respuesta 200': (x) => x.status === 200 });
    sleep(1);
  }
}
