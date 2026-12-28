import 'dotenv/config';
import express from 'express';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { GoogleGenAI } from '@google/genai';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT) || 3000;
const isProduction = process.env.NODE_ENV === 'production';

const LANG_NAMES: Record<string, string> = {
  vi: 'Tiếng Việt',
  ede: 'Tiếng Êđê (Rade / Rhade, dùng đúng chữ cái ƀ, č, đ, ñ, â, â̆, ê, ê̆, ĭ, ô, ŏ, ô̆, ơ, ơ̆, ư, ŭ, ư̆)',
  en: 'English',
};

function getAiClient(): GoogleGenAI | null {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) return null;
  return new GoogleGenAI({
    apiKey,
    httpOptions: { headers: { 'User-Agent': 'aistudio-build' } },
  });
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: '64kb' }));

  app.get('/api/health', (_req, res) => {
    res.json({ status: 'ok' });
  });

  app.post('/api/translate', async (req, res) => {
    const text = typeof req.body?.text === 'string' ? req.body.text.trim() : '';
    const from = typeof req.body?.from === 'string' ? req.body.from : 'vi';
    const to = typeof req.body?.to === 'string' ? req.body.to : 'ede';

    if (!text) {
      res.status(400).json({ error: 'Vui lòng nhập nội dung cần dịch.' });
      return;
    }
    if (text.length > 2000) {
      res.status(400).json({ error: 'Đoạn văn bản quá dài (tối đa 2.000 ký tự).' });
      return;
    }
    if (!LANG_NAMES[from] || !LANG_NAMES[to]) {
      res.status(400).json({ error: 'Ngôn ngữ dịch không hợp lệ.' });
      return;
    }

    const ai = getAiClient();
    if (!ai) {
      res.status(503).json({
        error: 'Chưa cấu hình GEMINI_API_KEY trong Settings > Secrets để dịch văn bản.',
      });
      return;
    }

    try {
      const interaction = await ai.interactions.create({
        model: 'gemini-helium',
        system_instruction:
          'Bạn là bộ dịch văn bản nhanh tích hợp trong bàn phím RadeKey. Chỉ trả về duy nhất bản dịch tự nhiên, chính xác, không giải thích thêm, không đặt trong dấu ngoặc kép.',
        input: `Dịch từ ${LANG_NAMES[from]} sang ${LANG_NAMES[to]}:\n${text}`,
        generation_config: { thinking_level: 'minimal' },
        store: false,
      });

      const translated = interaction.output_text?.trim();
      if (!translated) {
        res.status(502).json({ error: 'Không nhận được bản dịch từ máy chủ.' });
        return;
      }
      res.json({ translated });
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Lỗi khi gọi dịch vụ dịch.';
      console.error('Translate API error:', message);
      res.status(502).json({ error: message });
    }
  });

  if (isProduction) {
    const distDir = path.resolve(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  } else {
    const { createServer } = await import('vite');
    const vite = await createServer({
      server: {
        middlewareMode: true,
        hmr: false,
      },
      appType: 'custom',
    });

    app.get('/@vite/client', async (_req, res, next) => {
      try {
        const result = await vite.transformRequest('/@vite/client');
        if (!result?.code) return next();
        const patched = result.code.replace(
          'transport.connect(createHMRHandler(handleMessage));',
          '/* HMR disabled in preview environment */'
        );
        res
          .status(200)
          .set({ 'Content-Type': 'application/javascript; charset=utf-8' })
          .end(patched);
      } catch (err) {
        next(err);
      }
    });

    app.use(vite.middlewares);

    app.use('*', async (req, res, next) => {
      try {
        const url = req.originalUrl;
        const indexPath = path.resolve(__dirname, 'index.html');
        let template = fs.readFileSync(indexPath, 'utf-8');
        template = await vite.transformIndexHtml(url, template);
        res.status(200).set({ 'Content-Type': 'text/html' }).end(template);
      } catch (err) {
        vite.ssrFixStacktrace(err as Error);
        next(err);
      }
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Server listening on http://0.0.0.0:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
