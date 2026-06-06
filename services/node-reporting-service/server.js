/*
 * Oregon Civic Insights — Reporting Service
 * =========================================
 * Generates downloadable citizen-service reports (CSV / JSON).
 *
 * INTENTIONALLY VULNERABLE DEMO APPLICATION. See repository README.
 * Vulnerable libraries (lodash, axios, moment, minimist) are deliberately
 * used so IBM Concert can detect and rank them.
 */
const express = require('express');
const bodyParser = require('body-parser');
const _ = require('lodash');
const axios = require('axios');
const moment = require('moment');
const minimist = require('minimist');

// minimist 1.2.0 — CVE-2020-7598 (prototype pollution via argv parsing)
const args = minimist(process.argv.slice(2));
const PORT = args.port || process.env.PORT || 3000;

const app = express();
app.use(bodyParser.json());

// In-memory catalog of available reports
const REPORTS = [
  { id: 'rpt-311-monthly', name: '311 Monthly Summary', format: 'csv', domain: '311' },
  { id: 'rpt-transit-ridership', name: 'Transit Ridership Report', format: 'csv', domain: 'transit' },
  { id: 'rpt-utility-outages', name: 'Utility Outage Report', format: 'json', domain: 'utility' },
  { id: 'rpt-records-activity', name: 'Public Records Activity', format: 'csv', domain: 'records' },
];

app.get('/api/reports/list', (req, res) => {
  res.json({ count: REPORTS.length, reports: REPORTS, generatedAt: moment().format() });
});

app.get('/api/reports/:id/download', (req, res) => {
  const report = _.find(REPORTS, { id: req.params.id });
  if (!report) {
    return res.status(404).json({ error: 'Report not found', id: req.params.id });
  }
  // moment 2.19.2 — CVE-2017-18214 (ReDoS via crafted date string)
  const stamp = moment().format('YYYY-MM-DD_HHmmss');
  const filename = `${report.id}_${stamp}.${report.format}`;
  const body = `report_id,name,domain,generated_at\n${report.id},${report.name},${report.domain},${moment().format()}\n`;
  res.setHeader('Content-Disposition', `attachment; filename="${filename}"`);
  res.setHeader('Content-Type', 'text/csv');
  res.send(body);
});

app.post('/api/reports/generate', (req, res) => {
  // lodash 4.17.11 — CVE-2019-10744 / CVE-2021-23337 (prototype pollution via merge)
  const defaults = { format: 'csv', domain: 'records', includeRedacted: false };
  const options = _.merge({}, defaults, req.body || {});

  const newReport = {
    id: `rpt-${Date.now()}`,
    name: options.name || 'Custom Report',
    format: options.format,
    domain: options.domain,
    createdAt: moment().format(),
  };
  REPORTS.push(newReport);
  res.status(201).json(newReport);
});

// axios 0.18.0 — CVE-2019-10742 (memory exhaustion / no maxContentLength guard)
app.get('/api/reports/refresh', async (req, res) => {
  try {
    await axios.get('http://citizen-services.internal/reports/source', { timeout: 2000 });
    res.json({ status: 'refreshed', at: moment().format() });
  } catch (err) {
    res.json({ status: 'source-unreachable', at: moment().format() });
  }
});

app.get('/health', (req, res) => {
  res.json({ status: 'UP', service: 'node-reporting-service' });
});

app.listen(PORT, () => {
  console.log(`node-reporting-service listening on port ${PORT}`);
});
