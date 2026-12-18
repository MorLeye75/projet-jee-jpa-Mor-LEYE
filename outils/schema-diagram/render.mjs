// II-4) Rend un diagramme Mermaid (.mmd) en PNG et PDF avec Chrome (puppeteer-core).
// Usage : node render.mjs <entree.mmd> <sortie-sans-extension> "<titre>"
import fs from 'node:fs';
import path from 'node:path';
import { createRequire } from 'node:module';
import puppeteer from 'puppeteer-core';

const require = createRequire(import.meta.url);
const [, , input, outBase, title = ''] = process.argv;
const mermaidJs = require.resolve('mermaid/dist/mermaid.min.js');
const chrome = process.env.CHROME_PATH || 'C:/Program Files/Google/Chrome/Application/chrome.exe';
const definition = fs.readFileSync(input, 'utf8');

const browser = await puppeteer.launch({ executablePath: chrome, headless: true });
try {
  const page = await browser.newPage();
  await page.setViewport({ width: 1600, height: 1000, deviceScaleFactor: 2 });
  await page.setContent(`<!DOCTYPE html><html><head><meta charset="utf-8">
    <style>body{margin:0;padding:24px;background:#fff;font-family:Arial,sans-serif}
    h1{font-size:22px;margin:0 0 12px;color:#222}#wrap{display:inline-block}</style></head>
    <body><div id="wrap"><h1></h1><div id="diagram"></div></div></body></html>`);
  await page.addScriptTag({ path: mermaidJs });
  const size = await page.evaluate(async (def, t) => {
    document.querySelector('h1').textContent = t;
    window.mermaid.initialize({ startOnLoad: false, theme: 'default',
      er: { useMaxWidth: false, layoutDirection: 'TB' }, securityLevel: 'strict' });
    const { svg } = await window.mermaid.render('er', def);
    document.getElementById('diagram').innerHTML = svg;
    const r = document.getElementById('wrap').getBoundingClientRect();
    return { w: Math.ceil(r.width) + 48, h: Math.ceil(r.height) + 48 };
  }, definition, title);

  await page.setViewport({ width: size.w, height: size.h, deviceScaleFactor: 2 });
  await page.screenshot({ path: `${outBase}.png`, fullPage: true });
  await page.pdf({ path: `${outBase}.pdf`, width: `${size.w}px`, height: `${size.h + 10}px`,
                   printBackground: true, pageRanges: '1' });
  console.log(`${path.basename(outBase)}.png / .pdf : ${size.w}x${size.h}px`);
} finally {
  await browser.close();
}
