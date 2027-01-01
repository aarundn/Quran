// Goes inside the Google Sheet: Extensions > Apps Script. It adds each email of the landing page as a row.
function doPost(event) {
  const email = String(event.parameter.email || '').trim().toLowerCase();
  if (email.length > 254 || !/^[a-z0-9][^@\s]*@[^@\s]+\.[^@\s]+$/.test(email)) return answer(false);

  const lock = LockService.getScriptLock();
  lock.waitLock(10000);
  try {
    const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];
    const saved = sheet.getRange('A:A').createTextFinder(email).matchEntireCell(true).findNext();
    if (!saved) sheet.appendRow([email, new Date()]);
  } finally {
    lock.releaseLock();
  }
  return answer(true);
}

function answer(ok) {
  return ContentService.createTextOutput(JSON.stringify({ ok })).setMimeType(ContentService.MimeType.JSON);
}
