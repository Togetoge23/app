const pageLoading = document.getElementById('page-loading');
const sampleNavigationDelayMs = 1500;
let pageNavigationTimer;

pageLoading.addEventListener('cancel', event => event.preventDefault());

window.addEventListener('pageshow', () => {
    clearTimeout(pageNavigationTimer);
    pageLoading.close();
});

document.addEventListener('click', event => {
    const link = event.target.closest('a[data-page-link]');
    if (!link || event.defaultPrevented || event.button !== 0 ||
        event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) {
        return;
    }

    event.preventDefault();
    if (pageLoading.open) return;

    pageLoading.showModal();
    pageNavigationTimer = setTimeout(() => {
        window.location.assign(link.href);
    }, sampleNavigationDelayMs);
});

document.addEventListener('submit', event => {
    const message = event.target.dataset.confirm;
    if (message && !window.confirm(message)) event.preventDefault();
});

for (const button of document.querySelectorAll('[data-copy]')) {
    button.addEventListener('click', async () => {
        const text = button.closest('section').querySelector('pre').textContent;
        try {
            await navigator.clipboard.writeText(text);
            document.getElementById('status').textContent = 'コピーしました。';
        } catch {
            document.getElementById('status').textContent = '発注文を選択してコピーしてください。';
        }
    });
}

const legacyExport = document.getElementById('legacy-export');
if (legacyExport) {
    try {
        const saved = localStorage.getItem('smart-order-v01');
        if (saved) {
            legacyExport.hidden = false;
            legacyExport.addEventListener('click', () => {
                const link = document.createElement('a');
                link.href = URL.createObjectURL(new Blob([saved], { type: 'application/json' }));
                link.download = 'smart-order-legacy.json';
                link.click();
                setTimeout(() => URL.revokeObjectURL(link.href), 1000);
            });
        }
    } catch { /* Browser storage can be unavailable in private browsing. */ }
}

const product = document.getElementById('product');
if (product) {
    const fields = product.elements;
    const status = document.getElementById('import-status');

    async function lookup(url, scripts = []) {
        const response = await fetch(product.dataset.lookup, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ url, scripts })
        });
        if (!response.ok) throw new Error();
        return response.json();
    }

    fields.url.addEventListener('blur', async () => {
        const raw = fields.url.value;
        if (!raw) return;
        try {
            const info = await lookup(raw);
            if (raw === fields.url.value && !fields.vendor.value.trim()) fields.vendor.value = info.vendor;
        } catch { status.textContent = '商品ページURLを確認してください。'; }
    });

    document.getElementById('open-product').addEventListener('click', () => {
        try {
            const raw = fields.url.value.trim();
            const url = new URL(raw.includes(':') ? raw : 'https://' + raw);
            if (!['http:', 'https:'].includes(url.protocol)) throw new Error();
            window.open(url.href, '_blank', 'noopener,noreferrer');
        } catch { status.textContent = '商品ページURLを確認してください。'; }
    });

    document.getElementById('import-product').addEventListener('click', async () => {
        const raw = fields.url.value;
        status.textContent = '公開商品情報を取得中…';
        try {
            const source = await lookup(raw);
            const response = await fetch(source.url, { credentials: 'omit', signal: AbortSignal.timeout(8000) });
            if (!response.ok) throw new Error();
            const doc = new DOMParser().parseFromString(await response.text(), 'text/html');
            const scripts = Array.from(doc.querySelectorAll('script[type="application/ld+json"]'), el => el.textContent);
            const info = await lookup(raw, scripts);
            if (raw !== fields.url.value) return;
            if (!fields.vendor.value.trim()) fields.vendor.value = info.vendor;
            if (info.name) fields.name.value = info.name;
            if (info.code) fields.code.value = info.code;
            status.textContent = info.listedPrice == null ? '掲載価格を取得できませんでした。商品ページを確認してください。'
                : '掲載価格 ¥' + info.listedPrice + '。販売単位を確認して単価を入力してください。';
        } catch {
            status.textContent = '商品情報を取得できませんでした。商品ページを開いて入力してください。';
        }
    });
}
