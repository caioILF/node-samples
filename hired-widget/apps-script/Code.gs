/**
 * Hired Cases 2026 - endpoint de totais para o widget Android.
 * Retorna SOMENTE agregados (sem nomes de clientes, POs ou linhas).
 * Implantar como Web App: Executar como "Eu"; Acesso "Qualquer pessoa".
 * O acesso é protegido por token (Propriedades do script: WIDGET_TOKEN).
 */
var SPREADSHEET_ID = '1JSVPKC899mXCChWFenBBsOZAgHtDHy5ki4rAA82iG9s';
var GOAL = 1000000;
var MONTHS = ['JAN','FEB','MAR','APR','MAY','JUN','JUL','AUG','SEP','OCT','NOV','DEC'];

function doGet(e) {
  var token = PropertiesService.getScriptProperties().getProperty('WIDGET_TOKEN');
  if (!token || !e || !e.parameter || e.parameter.token !== token) {
    return json_({ error: 'unauthorized' });
  }
  var ss = SpreadsheetApp.openById(SPREADSHEET_ID);
  var pos = {}, total = 0, cases = 0, byMonth = {};
  MONTHS.forEach(function (m) {
    var rows = readTab_(ss, m);
    byMonth[m] = { value: 0, cases: 0 };
    rows.forEach(function (r) {
      if (!r.po) return;
      pos[r.po] = true;
      total += r.value; cases += 1;
      byMonth[m].value += r.value; byMonth[m].cases += 1;
    });
  });
  // Cancelamentos: somente contratos de 2026 (cruzamento por PO), como no dashboard.
  var cancValue = 0, cancN = 0;
  readTab_(ss, 'CANCELEDS').forEach(function (r) {
    if (r.po && pos[r.po]) { cancValue += r.value; cancN += 1; }
  });
  var cur = MONTHS[new Date().getMonth()];
  return json_({
    goal: GOAL, totalValue: total, cases: cases,
    avgTicket: cases ? total / cases : 0,
    cancelledValue: cancValue, cancelledCount: cancN,
    netValue: total - cancValue,
    monthLabel: cur, monthValue: byMonth[cur].value, monthCases: byMonth[cur].cases,
    updated: new Date().toISOString()
  });
}

function readTab_(ss, name) {
  var sh = ss.getSheetByName(name);
  if (!sh || sh.getLastRow() < 2) return [];
  var v = sh.getDataRange().getValues();
  var h = v[0].map(function (c) { return String(c).replace(/\s+/g, ' ').trim().toLowerCase(); });
  var iPo = h.indexOf('po'), iVal = h.indexOf('total case value');
  if (iPo < 0 || iVal < 0) return [];
  return v.slice(1).map(function (r) {
    return { po: String(r[iPo]).trim(), value: money_(r[iVal]) };
  });
}

function money_(x) {
  if (typeof x === 'number') return x;
  var n = parseFloat(String(x).replace(/[^0-9.\-]/g, ''));
  return isNaN(n) ? 0 : n;
}

function json_(o) {
  return ContentService.createTextOutput(JSON.stringify(o)).setMimeType(ContentService.MimeType.JSON);
}
