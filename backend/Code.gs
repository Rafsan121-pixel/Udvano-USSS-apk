// ============================================================
// USSS — Udvabon Sahitya Sangskritik Sangsad (Joypurhat)
// Serverless Google Sheets + Apps Script Backend (Code.gs)
// Deploy as Web App -> Execute as: Me -> Who has access: Anyone
// ============================================================

const TABS = {
  USERS: 'Users',
  MEDIA: 'Content_Media',
  LYRICS: 'Lyrics',
  NOTICES: 'Notices',
  CHATS: 'Chats',
  APPLICATIONS: 'Applications',
  COMPLAINTS: 'Complaints',
  SETTINGS: 'Org_Settings',
  POPUPS: 'Popups',
  LINKS: 'Links',
  OFFICIAL_POSTS: 'Official_Posts',
  ABOUT: 'About_Content'
};

function doGet(e) {
  const action = (e && e.parameter && e.parameter.action) || 'syncAll';
  if (action === 'syncAll') {
    const ss = SpreadsheetApp.getActiveSpreadsheet();
    ensureTabs_(ss);
    const payload = {
      ok: true,
      users: readRows_(ss.getSheetByName(TABS.USERS)),
      contentMedia: readRows_(ss.getSheetByName(TABS.MEDIA)),
      lyrics: readRows_(ss.getSheetByName(TABS.LYRICS)),
      notices: readRows_(ss.getSheetByName(TABS.NOTICES)),
      chats: readRows_(ss.getSheetByName(TABS.CHATS)),
      applications: readRows_(ss.getSheetByName(TABS.APPLICATIONS)),
      complaints: readRows_(ss.getSheetByName(TABS.COMPLAINTS)),
      orgSettings: readSettings_(ss.getSheetByName(TABS.SETTINGS)),
      popups: readRows_(ss.getSheetByName(TABS.POPUPS)),
      links: readRows_(ss.getSheetByName(TABS.LINKS)),
      officialPosts: readRows_(ss.getSheetByName(TABS.OFFICIAL_POSTS)),
      aboutContent: readSettings_(ss.getSheetByName(TABS.ABOUT))
    };
    return jsonResponse_(payload);
  }
  return jsonResponse_({ ok: false, error: 'Unknown action' });
}

function doPost(e) {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  ensureTabs_(ss);
  const body = JSON.parse(e.postData.contents || '{}');
  const action = body.action;
  const data = JSON.parse(body.dataJson || '{}');

  switch (action) {
    case 'upsertUser':
      upsertById_(ss.getSheetByName(TABS.USERS), data);
      break;
    case 'deleteUser':
      deleteById_(ss.getSheetByName(TABS.USERS), data.id);
      break;
    case 'upsertMedia':
      upsertById_(ss.getSheetByName(TABS.MEDIA), data);
      break;
    case 'upsertLyric':
      upsertById_(ss.getSheetByName(TABS.LYRICS), data);
      break;
    case 'addNotice':
      upsertById_(ss.getSheetByName(TABS.NOTICES), data);
      break;
    case 'addChat':
      upsertById_(ss.getSheetByName(TABS.CHATS), data);
      break;
    case 'upsertApplication':
      upsertById_(ss.getSheetByName(TABS.APPLICATIONS), data);
      break;
    case 'upsertComplaint':
      upsertById_(ss.getSheetByName(TABS.COMPLAINTS), data);
      break;
    case 'upsertPopup':
      upsertById_(ss.getSheetByName(TABS.POPUPS), data);
      break;
    case 'upsertLink':
      upsertById_(ss.getSheetByName(TABS.LINKS), data);
      break;
    case 'deleteLink':
      deleteById_(ss.getSheetByName(TABS.LINKS), data.id);
      break;
    case 'upsertOfficialPost':
      upsertById_(ss.getSheetByName(TABS.OFFICIAL_POSTS), data);
      break;
    case 'deleteOfficialPost':
      deleteById_(ss.getSheetByName(TABS.OFFICIAL_POSTS), data.id);
      break;
    case 'updateAbout':
      writeSettings_(ss.getSheetByName(TABS.ABOUT), data);
      break;
    case 'updateSettings':
      writeSettings_(ss.getSheetByName(TABS.SETTINGS), data);
      break;
  }
  return jsonResponse_({ ok: true, action: action });
}

function ensureTabs_(ss) {
  Object.values(TABS).forEach(name => {
    if (!ss.getSheetByName(name)) ss.insertSheet(name);
  });
}

function readRows_(sheet) {
  const values = sheet.getDataRange().getValues();
  if (values.length < 2) return [];
  const headers = values[0];
  return values.slice(1).filter(r => r[0] !== '').map(row => {
    const obj = {};
    headers.forEach((h, i) => { obj[h] = row[i]; });
    return obj;
  });
}

function upsertById_(sheet, item) {
  const values = sheet.getDataRange().getValues();
  const headers = values.length > 0 ? values[0] : Object.keys(item);
  if (values.length === 0) sheet.appendRow(headers);
  const idIdx = headers.indexOf('id');
  const rowValues = headers.map(h => {
    const val = item[h];
    if (val === undefined || val === null) return '';
    return typeof val === 'object' ? JSON.stringify(val) : val;
  });
  for (let i = 1; i < values.length; i++) {
    if (String(values[i][idIdx]) === String(item.id)) {
      sheet.getRange(i + 1, 1, 1, headers.length).setValues([rowValues]);
      return;
    }
  }
  sheet.appendRow(rowValues);
}

function deleteById_(sheet, id) {
  const values = sheet.getDataRange().getValues();
  for (let i = values.length - 1; i >= 1; i--) {
    if (String(values[i][0]) === String(id)) sheet.deleteRow(i + 1);
  }
}

function readSettings_(sheet) {
  const rows = sheet.getDataRange().getValues();
  const obj = {};
  rows.slice(1).forEach(r => { if (r[0]) obj[r[0]] = r[1]; });
  return Object.keys(obj).length ? obj : null;
}

function writeSettings_(sheet, settings) {
  sheet.clearContents();
  sheet.appendRow(['key', 'value']);
  Object.keys(settings).forEach(k => {
    const v = settings[k];
    sheet.appendRow([k, typeof v === 'object' && v !== null ? JSON.stringify(v) : (v === false ? false : (v || ''))]);
  });
}

function jsonResponse_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
