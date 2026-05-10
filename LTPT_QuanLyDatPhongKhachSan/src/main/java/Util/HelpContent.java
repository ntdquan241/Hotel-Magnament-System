package Util;

public class HelpContent {

    public static String getManualContent() {
        return """
            <!DOCTYPE html>
            <html lang="vi">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>H\u01b0\u1edbng D\u1eabn S\u1eed D\u1ee5ng - Gia Minh Hotel</title>
                <style>
                    /* --- 1. CORE VARIABLES & RESET --- */
                    :root {
                        --primary: #00A67E;       /* Xanh ch\u1ee7 \u0111\u1ea1o */
                        --primary-dark: #008f6b;
                        --primary-light: #e6f7f2;
                        --accent: #2563EB;        /* Xanh d\u01b0\u01a1ng nh\u1ea5n */
                        --text-dark: #1F2937;
                        --text-gray: #6B7280;
                        --bg-body: #F3F4F6;
                        --bg-white: #FFFFFF;
                        --border: #E5E7EB;
                        --shadow-sm: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
                        --shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
                        --radius: 10px;
                    }
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    
                    body {
                        font-family: 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                        background-color: var(--bg-body);
                        color: var(--text-dark);
                        line-height: 1.6;
                        display: flex;
                        height: 100vh;
                        overflow: hidden;
                    }

                    /* --- 2. SIDEBAR (THANH \u0110I\u1ec0U H\u01af\u1edaNG) --- */
                    aside {
                        width: 280px;
                        background: var(--bg-white);
                        border-right: 1px solid var(--border);
                        display: flex;
                        flex-direction: column;
                        flex-shrink: 0;
                        z-index: 10;
                    }
                    .sidebar-header {
                        padding: 24px;
                        border-bottom: 1px solid var(--border);
                    }
                    .brand {
                        font-size: 20px;
                        font-weight: 800;
                        color: var(--primary);
                        display: flex; align-items: center; gap: 10px;
                    }
                    .brand svg { width: 28px; height: 28px; }
                    
                    .nav-scroll {
                        flex: 1;
                        overflow-y: auto;
                        padding: 20px 15px;
                    }
                    .nav-group-title {
                        font-size: 11px;
                        text-transform: uppercase;
                        color: #9CA3AF;
                        font-weight: 700;
                        margin: 15px 0 8px 12px;
                        letter-spacing: 0.5px;
                    }
                    .nav-link {
                        display: flex;
                        align-items: center;
                        padding: 10px 15px;
                        color: var(--text-gray);
                        text-decoration: none;
                        border-radius: 8px;
                        font-weight: 500;
                        font-size: 14px;
                        transition: all 0.2s;
                        margin-bottom: 2px;
                    }
                    .nav-link:hover {
                        background-color: var(--primary-light);
                        color: var(--primary-dark);
                    }
                    .nav-link.active {
                        background-color: var(--primary-light);
                        color: var(--primary-dark);
                        font-weight: 700;
                    }
                    .nav-link svg { margin-right: 12px; width: 18px; height: 18px; }

                    /* --- 3. MAIN CONTENT --- */
                    main {
                        flex: 1;
                        overflow-y: auto;
                        scroll-behavior: smooth;
                        position: relative;
                        padding: 0 0 50px 0;
                    }

                    /* Hero Search Header */
                    .hero-header {
                        background: linear-gradient(135deg, var(--primary) 0%, #047857 100%);
                        color: white;
                        padding: 60px 40px 90px;
                        text-align: center;
                    }
                    .hero-title { font-size: 28px; font-weight: 700; margin-bottom: 10px; }
                    .search-wrapper {
                        max-width: 600px;
                        margin: 20px auto 0;
                        position: relative;
                    }
                    .search-input {
                        width: 100%;
                        padding: 15px 20px 15px 50px;
                        border-radius: 50px;
                        border: none;
                        outline: none;
                        font-size: 15px;
                        box-shadow: 0 4px 15px rgba(0,0,0,0.15);
                    }
                    .search-icon {
                        position: absolute; left: 20px; top: 50%;
                        transform: translateY(-50%);
                        color: #9CA3AF;
                    }

                    /* Content Container */
                    .container {
                        max-width: 960px;
                        margin: -50px auto 0;
                        padding: 0 20px;
                    }

                    /* Cards & Sections */
                    section {
                        background: white;
                        border-radius: var(--radius);
                        padding: 30px;
                        margin-bottom: 30px;
                        box-shadow: var(--shadow-md);
                        scroll-margin-top: 20px;
                        border: 1px solid var(--border);
                    }
                    .section-head {
                        display: flex; align-items: center;
                        margin-bottom: 25px;
                        padding-bottom: 15px;
                        border-bottom: 1px solid var(--border);
                    }
                    .section-icon {
                        width: 40px; height: 40px;
                        background: var(--primary-light);
                        color: var(--primary);
                        border-radius: 10px;
                        display: flex; align-items: center; justify-content: center;
                        font-size: 20px; margin-right: 15px;
                    }
                    h2 { font-size: 20px; color: var(--text-dark); }

                    /* --- 4. COMPONENTS --- */
                    
                    /* Color Grid */
                    .color-grid {
                        display: grid;
                        grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
                        gap: 15px;
                    }
                    .status-box {
                        display: flex; align-items: center;
                        padding: 15px;
                        border: 1px solid #F3F4F6;
                        border-radius: 8px;
                        background: #FAFAFA;
                    }
                    .dot { width: 14px; height: 14px; border-radius: 50%; margin-right: 12px; flex-shrink: 0; }
                    
                    /* Timeline Steps */
                    .timeline { position: relative; padding-left: 30px; }
                    .timeline::before {
                        content: ''; position: absolute; left: 8px; top: 5px; bottom: 0;
                        width: 2px; background: #E5E7EB;
                    }
                    .step { position: relative; margin-bottom: 35px; }
                    .step:last-child { margin-bottom: 0; }
                    .step-badge {
                        position: absolute; left: -30px; top: 0;
                        width: 18px; height: 18px;
                        background: var(--primary);
                        border: 4px solid white;
                        border-radius: 50%;
                        box-shadow: 0 0 0 1px var(--primary);
                    }
                    .step-title { font-weight: 700; color: var(--text-dark); margin-bottom: 5px; display: block; font-size: 16px; }
                    .step-desc { font-size: 14px; color: var(--text-gray); }
                    .highlight {
                        background: #FEF3C7; color: #92400E; padding: 2px 6px; border-radius: 4px; font-weight: 600; font-size: 13px;
                    }

                    /* Shortcuts Table */
                    .shortcut-table { width: 100%; border-collapse: collapse; }
                    .shortcut-table th, .shortcut-table td { text-align: left; padding: 12px; border-bottom: 1px solid #eee; }
                    .shortcut-table th { color: var(--text-gray); font-size: 13px; font-weight: 600; }
                    .kbd {
                        display: inline-block; padding: 3px 6px;
                        font-family: monospace; font-size: 12px;
                        background: #F3F4F6; border: 1px solid #D1D5DB;
                        border-radius: 4px; color: #374151; box-shadow: 0 1px 0 #D1D5DB;
                    }

                    /* Colors Utility */
                    .bg-green { background: #10B981; }
                    .bg-yellow { background: #F59E0B; }
                    .bg-red { background: #EF4444; }
                    .bg-cyan { background: #06B6D4; }
                    .bg-gray { background: #9CA3AF; }
                    .bg-orange { background: #F97316; }

                    /* FAQ Accordion */
                    .accordion-btn {
                        width: 100%; text-align: left; padding: 15px;
                        background: #F9FAFB; border: 1px solid #E5E7EB;
                        border-radius: 6px; margin-bottom: 10px;
                        font-weight: 600; cursor: pointer;
                        display: flex; justify-content: space-between;
                    }
                    .accordion-btn:hover { background: #F3F4F6; }
                    .accordion-content {
                        max-height: 0; overflow: hidden;
                        transition: max-height 0.3s ease-out;
                        padding: 0 15px; color: var(--text-gray); font-size: 14px;
                    }
                    .accordion-content.open { padding-bottom: 15px; max-height: 200px; }

                    /* Footer */
                    footer {
                        text-align: center; padding: 30px; font-size: 13px; color: #9CA3AF;
                    }

                    /* --- RESPONSIVE --- */
                    @media (max-width: 768px) {
                        aside { display: none; }
                        .container { padding: 0 15px; margin-top: -30px; }
                        .hero-header { padding: 40px 20px 60px; }
                    }
                </style>
            </head>
            <body>

                <aside>
                    <div class="sidebar-header">
                        <div class="brand">
                            <svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 9h-2V7H7v2H5V7c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2v2zm0 8h-2v-2H7v2H5v-2c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2v2zM7 5h10V3H7v2zM5 21h14c1.1 0 2-.9 2-2v-6H3v6c0 1.1.9 2 2 2z"/></svg>
                            Gia Minh Docs
                        </div>
                    </div>
                    <div class="nav-scroll">
                        <div class="nav-group-title">Nghi\u1ec7p V\u1ee5 Ch\u00ednh</div>
                        <a href="#colors" class="nav-link active">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/></svg>
                            Tr\u1ea1ng Th\u00e1i Phong
                        </a>
                        <a href="#checkin" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/></svg>
                            Nh\u1eadn Phong (Check-in)
                        </a>
                        <a href="#checkout" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M16 13l-1.41-1.41L13 13.17V4h-2v9.17l-1.59-1.59L8 13l4 4 4-4zM4 19v2h16v-2H4z"/></svg>
                            Tr\u1ea3 Phong (Check-out)
                        </a>
                        <a href="#booking" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M17 12h-5v5h5v-5zM16 1v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2h-1V1h-2zm3 18H5V8h14v11z"/></svg>
                            \u0110\u1eb7t Phong Tr\u01b0\u1edbc
                        </a>

                        <div class="nav-group-title">Qu\u1ea3n L\u00fd & Ti\u1ec7n \u00cdch</div>
                        <a href="#clean" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M16 11h-1V3c0-1.1-.9-2-2-2h-2c-1.1 0-2 .9-2 2v8H8v2h2v7h4v-7h2v-2zm-5-8h2v8h-2V3zm-6.68 6.55L3.1 11.23l4.63 2.13-1.07 2.34-4.62-2.12 1.23-2.67 1.05.64zM16.27 13.36l4.63-2.13 1.22 2.66 1.05-.63-1.22-2.66-4.63 2.13 1.07 2.34-4.62-2.12 1.23-2.67 1.05.64z"/></svg>
                            D\u1ecdn Phong
                        </a>
                        <a href="#shortcuts" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M20 5H4c-1.1 0-1.99.9-1.99 2L2 17c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm-9 3h2v2h-2V8zm0 3h2v2h-2v-2zM8 8h2v2H8V8zm0 3h2v2H8v-2zm-1 2H5v-2h2v2zm0-3H5V8h2v2zm9 7H8v-2h8v2zm0-4h-2v-2h2v2zm0-3h-2V8h2v2zm3 3h-2v-2h2v2zm0-3h-2V8h2v2z"/></svg>
                            Ph\u00edm T\u1eaft Nhanh
                        </a>
                        <a href="#faq" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M11 18h2v-2h-2v2zm1-16C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8-8zm0-14c-2.21 0-4 1.79-4 4h2c0-1.1.9-2 2-2s2 .9 2 2c0 2-3 1.75-3 5h2c0-2.25 3-2.5 3-5 0-2.21-1.79-4-4-4z"/></svg>
                            X\u1eed L\u00fd S\u1ef1 C\u1ed1 (FAQ)
                        </a>
                    </div>
                </aside>

                <main>
                    <div class="hero-header">
                        <div class="hero-title">Trung T\u00e2m Tr\u1ee3 Gi\u00fap</div>
                        <p>T\u00e0i li\u1ec7u h\u01b0\u1edbng d\u1eabn quy tr\u00ecnh nghi\u1ec7p v\u1ee5 L\u1ec5 T\u00e2n Kh\u00e1ch S\u1ea1n</p>
                        <div class="search-wrapper">
                            <span class="search-icon">\ud83d\udd0d</span>
                            <input type="text" class="search-input" id="searchInput" placeholder="Bạn cần tìm gì? (VD: Check-in, đãổi phòng, hủy cọc...)" onkeyup="filterContent()">
                        </div>
                    </div>

                    <div class="container">
                        
                        <section id="colors" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\ud83c\udfa8</div>
                                <h2>\u00dd Ngh\u0129a M\u00e0u S\u1eafc S\u01a1 \u0110\u1ed3 Phong</h2>
                            </div>
                            <div class="color-grid">
                                <div class="status-box">
                                    <span class="dot bg-green"></span>
                                    <div>
                                        <div style="font-weight:700">Phong Tr\u1ed1ng</div>
                                        <div style="font-size:12px; color:#6B7280">S\u1eb5n s\u00e0ng \u0111\u00f3n kh\u00e1ch</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-yellow"></span>
                                    <div>
                                        <div style="font-weight:700">\u0110ang C\u00f3 Kh\u00e1ch</div>
                                        <div style="font-size:12px; color:#6B7280">Kh\u00e1ch \u0111ang thu\u00ea ph\u00f2ng</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-orange"></span>
                                    <div>
                                        <div style="font-weight:700">S\u1eafp H\u1ebft Gi\u1edd</div>
                                        <div style="font-size:12px; color:#6B7280">C\u1ea7n nh\u1eafc kh\u00e1ch gia h\u1ea1n</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-red"></span>
                                    <div>
                                        <div style="font-weight:700">Ch\u1edd D\u1ecdn D\u1eb9p</div>
                                        <div style="font-size:12px; color:#6B7280">Phong b\u1ea9n sau khi tr\u1ea3</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-cyan"></span>
                                    <div>
                                        <div style="font-weight:700">\u0110\u1eb7t Tr\u01b0\u1edbc</div>
                                        <div style="font-size:12px; color:#6B7280">Kh\u00e1ch \u0111\u00e3 c\u1ecdc ph\u00f2ng</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-gray"></span>
                                    <div>
                                        <div style="font-weight:700">B\u1ea3o Tr\u00ec</div>
                                        <div style="font-size:12px; color:#6B7280">H\u1ecfng h\u00f3c, ng\u1eebng ph\u1ee5c v\u1ee5</div>
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section id="checkin" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\ud83d\udce5</div>
                                <h2>Quy Tr\u00ecnh Nh\u1eadn Phong (Check-in)</h2>
                            </div>
                            <div class="timeline">
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 1: Ch\u1ecdn ph\u00f2ng</span>
                                    <div class="step-desc">
                                        T\u00ecm ph\u00f2ng c\u00f3 m\u00e0u <span class="highlight bg-green" style="color:white">Xanh L\u00e1</span> tr\u00ean s\u01a1 \u0111\u1ed3. Nh\u1ea5p \u0111\u00e3\u00fap chu\u1ed9t v\u00e0o ph\u00f2ng \u0111\u00f3.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 2: Nh\u1eadp th\u00f4ng tin kh\u00e1ch</span>
                                    <div class="step-desc">
                                        Nh\u1eadp s\u1ed1 <b>CCCD/CMND</b> v\u00e0 nh\u1ea5n Enter.
                                        <ul>
                                            <li>N\u1ebfu l\u00e0 kh\u00e1ch c\u0169: H\u1ec7 th\u1ed1ng t\u1ef1 \u0111\u00e3i\u1ec1n t\u00ean v\u00e0 \u0111\u1ecba ch\u1ec9.</li>
                                            <li>N\u1ebfu l\u00e0 kh\u00e1ch m\u1edbi: Vui l\u00f2ng nh\u1eadp \u0111\u1ea7y \u0111\u00e3\u1ee7 H\u1ecd t\u00ean.</li>
                                        </ul>
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 3: Ch\u1ecdn h\u00ecnh th\u1ee9c thu\u00ea</span>
                                    <div class="step-desc">
                                        Ch\u1ecdn m\u1ed9t trong c\u00e1c lo\u1ea1i gi\u00e1:
                                        <b>Thu\u00ea Gi\u1edd</b> (m\u1eb7c \u0111\u1ecbnh 1-2h \u0111\u1ea7u), <b>Qua \u0110\u00eam</b>, ho\u1eb7c <b>Theo Ng\u00e0y</b>. Ki\u1ec3m tra l\u1ea1i s\u1ed1 ti\u1ec1n d\u1ef1 ki\u1ebfn.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 4: Ho\u00e0n t\u1ea5t</span>
                                    <div class="step-desc">
                                        B\u1ea5m n\u00fat <b>"Nhận Phong"</b>. Phong s\u1ebd chuy\u1ec3n sang m\u00e0u <span class="highlight bg-yellow" style="color:white">V\u00e0ng</span>. \u0110\u1ed3ng h\u1ed3 b\u1eaft \u0111\u1ea7u t\u00ednh gi\u1edd.
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section id="checkout" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\ud83d\udce4</div>
                                <h2>Quy Tr\u00ecnh Tr\u1ea3 Phong (Check-out)</h2>
                            </div>
                            <div class="timeline">
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 1: M\u1edf h\u00f3a \u0111\u01a1n</span>
                                    <div class="step-desc">
                                        Ch\u1ecdn ph\u00f2ng \u0111ang c\u00f3 kh\u00e1ch (M\u00e0u V\u00e0ng/Cam). B\u1ea5m n\u00fat <b>"Thanh Toán"</b> ho\u1eb7c nh\u1ea5p \u0111\u00e3\u00fap v\u00e0o ph\u00f2ng.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 2: C\u1eadp nh\u1eadt d\u1ecbch v\u1ee5 (Minibar)</span>
                                    <div class="step-desc">
                                        H\u1ecfi kh\u00e1ch v\u1ec1 \u0111\u1ed3 d\u00f9ng trong ph\u00f2ng (N\u01b0\u1edbc su\u1ed1i, m\u00ec ly, b\u00f2 h\u00fac...).
                                        Chuy\u1ec3n sang tab <b>"Dịch vụ"</b> v\u00e0 th\u00eam s\u1ed1 l\u01b0\u1ee3ng t\u01b0\u01a1ng \u1ee9ng.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 3: Ph\u1ee5 thu & Gi\u1ea3m gi\u00e1 (N\u1ebfu c\u00f3)</span>
                                    <div class="step-desc">
                                        <ul>
                                            <li>N\u1ebfu kh\u00e1ch l\u00e0m h\u1ecfng \u0111\u1ed3: Nh\u1eadp ti\u1ec1n ph\u1ea1t v\u00e0o \u00f4 <b>"Phụ thu"</b>.</li>
                                            <li>N\u1ebfu kh\u00e1ch quen/VIP: Nh\u1eadp s\u1ed1 ti\u1ec1n ho\u1eb7c % v\u00e0o \u00f4 <b>"Giảm giá"</b>.</li>
                                        </ul>
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">B\u01b0\u1edbc 4: K\u1ebft th\u00fac</span>
                                    <div class="step-desc">
                                        B\u1ea5m <b>"Thanh Toán & In HD"</b>. Phong chuy\u1ec3n sang m\u00e0u <span class="highlight bg-red" style="color:white">\u0110\u1ecf</span> (Ch\u1edd d\u1ecdn).
                                    </div>
                                </div>
                            </div>
                        </section>
                        
                        <section id="booking" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\ud83d\udcc5</div>
                                <h2>Quy Tr\u00ecnh \u0110\u1eb7t Phong Tr\u01b0\u1edbc</h2>
                            </div>
                            <div class="step-desc" style="margin-bottom:15px;">
                                D\u00e0nh cho kh\u00e1ch g\u1ecdi \u0111i\u1ec7n tho\u1ea1i \u0111\u1eb7t tr\u01b0\u1edbc.
                            </div>
                            <div class="timeline">
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">T\u1ea1o Booking</span>
                                    <div class="step-desc">
                                        Nh\u1ea5p chu\u1ed9t ph\u1ea3i v\u00e0o ph\u00f2ng tr\u1ed1ng -> Ch\u1ecdn <b>"Đặt phòng trước"</b>. Nh\u1eadp t\u00ean kh\u00e1ch, S\u0110T v\u00e0 gi\u1edd d\u1ef1 ki\u1ebfn \u0111\u1ebfn.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Nh\u1eadn c\u1ecdc (T\u00f9y ch\u1ecdn)</span>
                                    <div class="step-desc">
                                        N\u1ebfu kh\u00e1ch chuy\u1ec3n kho\u1ea3n c\u1ecdc, nh\u1eadp s\u1ed1 ti\u1ec1n v\u00e0o \u00f4 <b>"Tiền trả trước"</b>. Phong s\u1ebd chuy\u1ec3n m\u00e0u <span class="highlight bg-cyan" style="color:white">Xanh D\u01b0\u01a1ng</span>.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Khi kh\u00e1ch \u0111\u1ebfn</span>
                                    <div class="step-desc">
                                        Nh\u1ea5p \u0111\u00e3\u00fap v\u00e0o ph\u00f2ng \u0110\u1eb7t tr\u01b0\u1edbc -> B\u1ea5m <b>"Nhận phòng"</b> \u0111\u1ec3 chuy\u1ec3n sang tr\u1ea1ng th\u00e1i \u0111ang \u1edf.
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section id="clean" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\ud83e\uddf9</div>
                                <h2>Quy Tr\u00ecnh D\u1ecdn Phong</h2>
                            </div>
                            <p style="color:#4B5563; margin-bottom:15px;">Sau khi kh\u00e1ch tr\u1ea3 ph\u00f2ng, ph\u00f2ng s\u1ebd c\u00f3 m\u00e0u \u0110\u1ecf (B\u1ea9n). L\u1ec5 t\u00e2n c\u1ea7n b\u00e1o t\u1ea1p v\u1ee5 d\u1ecdn d\u1eb9p.</p>
                            <div style="background:#F3F4F6; padding:15px; border-radius:8px; border-left: 4px solid var(--primary);">
                                <strong>Thao t\u00e1c:</strong> Sau khi d\u1ecdn xong, chu\u1ed9t ph\u1ea3i v\u00e0o ph\u00f2ng m\u00e0u \u0110\u1ecf -> Ch\u1ecdn <b>"Đã dọn sạch"</b> -> Phong tr\u1edf v\u1ec1 m\u00e0u Xanh (Tr\u1ed1ng).
                            </div>
                        </section>

                        <section id="shortcuts" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\u2328\ufe0f</div>
                                <h2>Ph\u00edm T\u1eaft Nhanh (Hotkeys)</h2>
                            </div>
                            <table class="shortcut-table">
                                <thead>
                                    <tr>
                                        <th>Ph\u00edm t\u1eaft</th>
                                        <th>Ch\u1ee9c n\u0103ng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td><span class="kbd">F5</span></td>
                                        <td>L\u00e0m m\u1edbi (Refresh) tr\u1ea1ng th\u00e1i ph\u00f2ng</td>
                                    </tr>
                                    <tr>
                                        <td><span class="kbd">Ctrl</span> + <span class="kbd">F</span></td>
                                        <td>M\u1edf khung t\u00ecm ki\u1ebfm h\u00f3a \u0111\u01a1n</td>
                                    </tr>
                                    <tr>
                                        <td><span class="kbd">Enter</span></td>
                                        <td>X\u00e1c nh\u1eadn (trong c\u00e1c h\u1ed9p tho\u1ea1i)</td>
                                    </tr>
                                    <tr>
                                        <td><span class="kbd">Esc</span></td>
                                        <td>Tho\u00e1t / \u0110\u00f3ng c\u1eeda s\u1ed5 hi\u1ec7n t\u1ea1i</td>
                                    </tr>
                                </tbody>
                            </table>
                        </section>

                        <section id="faq" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">\u2753</div>
                                <h2>C\u00e2u H\u1ecfi Th\u01b0\u1eddng G\u1eb7p & X\u1eed L\u00fd S\u1ef1 C\u1ed1</h2>
                            </div>
                            
                            <button class="accordion-btn">Kh\u00e1ch mu\u1ed1n \u0111\u1ed5i sang ph\u00f2ng kh\u00e1c?</button>
                            <div class="accordion-content">
                                <p>Chu\u1ed9t ph\u1ea3i v\u00e0o ph\u00f2ng kh\u00e1ch \u0111ang \u1edf, ch\u1ecdn <b>"Đổi phòng"</b>. Danh s\u00e1ch c\u00e1c ph\u00f2ng tr\u1ed1ng s\u1ebd hi\u1ec7n ra, b\u1ea1n ch\u1ecdn ph\u00f2ng \u0111\u00edch v\u00e0 b\u1ea5m OK. Ti\u1ec1n ph\u00f2ng s\u1ebd t\u1ef1 \u0111\u1ed9ng t\u00ednh n\u1ed1i ti\u1ebfp.</p>
                            </div>

                            <button class="accordion-btn">L\u1ee1 tay Check-out nh\u1ea7m ph\u00f2ng?</button>
                            <div class="accordion-content">
                                <p>V\u00e0o m\u1ee5c <b>"Quản lý hóa đãơn"</b> -> T\u00ecm h\u00f3a \u0111\u01a1n v\u1eeba thanh to\u00e1n -> Ch\u1ecdn <b>"Mở lại phòng"</b>. L\u01b0u \u00fd: Ch\u1ec9 th\u1ef1c hi\u1ec7n \u0111\u01b0\u1ee3c trong v\u00f2ng 30 ph\u00fat sau khi check-out.</p>
                            </div>

                            <button class="accordion-btn">Th\u00eam n\u01b0\u1edbc ng\u1ecdt/\u0111\u1ed3 \u0103n v\u00e0o kho th\u1ebf n\u00e0o?</button>
                            <div class="accordion-content">
                                <p>V\u00e0o menu <b>Kho & D\u1ecbch V\u1ee5</b> tr\u00ean thanh c\u00f4ng c\u1ee5 ch\u00ednh -> Ch\u1ecdn <b>"Nhập kho"</b>. Ch\u1ecdn m\u1eb7t h\u00e0ng v\u00e0 nh\u1eadp s\u1ed1 l\u01b0\u1ee3ng, gi\u00e1 v\u1ed1n.</p>
                            </div>
                            
                            <button class="accordion-btn">Ph\u1ea7n m\u1ec1m b\u00e1o l\u1ed7i k\u1ebft n\u1ed1i CSDL?</button>
                            <div class="accordion-content">
                                <p>Ki\u1ec3m tra l\u1ea1i d\u00e2y m\u1ea1ng LAN ho\u1eb7c Wifi. N\u1ebfu v\u1eabn kh\u00f4ng \u0111\u01b0\u1ee3c, vui l\u00f2ng g\u1ecdi k\u1ef9 thu\u1eadt vi\u00ean: 09xx.xxx.xxx.</p>
                            </div>
                        </section>

                    </div> <footer>
                        &copy; 2024 Gia Minh Hotel Management System - Phi\u00ean b\u1ea3n Pro v3.0<br>
                        H\u1ec7 th\u1ed1ng \u0111\u01b0\u1ee3c thi\u1ebft k\u1ebf t\u1ed1i \u01b0u h\u00f3a cho m\u00e0n h\u00ecnh c\u1ea3m \u1ee9ng v\u00e0 chu\u1ed9t.
                    </footer>

                </main>
                
                <script>
                    // 1. Navigation Active on Scroll
                    const sections = document.querySelectorAll("section");
                    const navLinks = document.querySelectorAll(".nav-link");
                    const mainBox = document.querySelector("main");

                    mainBox.addEventListener("scroll", () => {
                        let current = "";
                        sections.forEach(section => {
                            const sectionTop = section.offsetTop;
                            if (mainBox.scrollTop >= sectionTop - 150) {
                                current = section.getAttribute("id");
                            }
                        });
                        navLinks.forEach(link => {
                            link.classList.remove("active");
                            if (link.getAttribute("href").includes(current)) {
                                link.classList.add("active");
                            }
                        });
                    });

                    // 2. Search Function
                    function filterContent() {
                        const input = document.getElementById("searchInput");
                        const filter = input.value.toUpperCase();
                        const items = document.getElementsByClassName("searchable");

                        for (let i = 0; i < items.length; i++) {
                            let text = items[i].innerText || items[i].textContent;
                            if (text.toUpperCase().indexOf(filter) > -1) {
                                items[i].style.display = "";
                            } else {
                                items[i].style.display = "none";
                            }
                        }
                    }

                    // 3. Accordion Logic
                    const accBtns = document.querySelectorAll(".accordion-btn");
                    accBtns.forEach(btn => {
                        btn.addEventListener("click", function() {
                            this.classList.toggle("active");
                            const content = this.nextElementSibling;
                            if (content.style.maxHeight) {
                                content.style.maxHeight = null;
                                content.classList.remove("open");
                            } else {
                                content.style.maxHeight = content.scrollHeight + "px";
                                content.classList.add("open");
                            }
                        });
                    });
                </script>
            </body>
            </html>
            """;
    }
}
