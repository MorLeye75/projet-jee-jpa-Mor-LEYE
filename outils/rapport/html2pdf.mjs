// Convertit le rapport HTML (généré par pandoc) en PDF A4 avec Chrome headless.
// Usage : node html2pdf.mjs <entree.html> <sortie.pdf>
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { createRequire } from 'node:module';

// puppeteer-core est installé dans ../schema-diagram (npm install)
const require = createRequire(new URL('../schema-diagram/package.json', import.meta.url));
const puppeteer = require('puppeteer-core');

const [, , input, output] = process.argv;
const chrome = process.env.CHROME_PATH || 'C:/Program Files/Google/Chrome/Application/chrome.exe';

const browser = await puppeteer.launch({ executablePath: chrome, headless: true });
try {
  const page = await browser.newPage();
  await page.goto(pathToFileURL(path.resolve(input)).href, { waitUntil: 'networkidle0' });
  await page.pdf({
    path: output, format: 'A4', printBackground: true,
    margin: { top: '18mm', bottom: '18mm', left: '16mm', right: '16mm' },
    displayHeaderFooter: true,
    headerTemplate: '<div style="font-size:8px;width:100%;text-align:right;padding-right:16mm;color:#888">Projet JEE / JPA — Boutique de DVD</div>',
    footerTemplate: '<div style="font-size:8px;width:100%;text-align:center;color:#888"><span class="pageNumber"></span> / <span class="totalPages"></span></div>',
  });
  console.log(`PDF écrit : ${output}`);
} finally {
  await browser.close();
}
