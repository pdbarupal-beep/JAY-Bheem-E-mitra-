package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun WebPortalScreen(
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    val htmlContent = """
<!doctype html>
<html lang="hi">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="theme-color" content="#0d3b66">
  <meta name="description" content="Jai Bheem E-Mitra Center, Udrasar — सरकारी व डिजिटल सेवाओं के लिए आपका भरोसेमंद केंद्र।">
  <title>Jai Bheem E-Mitra Center | उदरासर</title>
  <style>
    :root {
      --ink: #102a43;
      --muted: #5c7086;
      --line: #dce7ef;
      --canvas: #f7fbfd;
      --white: #ffffff;
      --blue: #0d3b66;
      --blue-2: #155b91;
      --teal: #008c95;
      --gold: #f2aa4c;
      --gold-light: #fff1d9;
      --green: #16845b;
      --shadow: 0 18px 50px rgba(13, 59, 102, .12);
      --radius: 22px;
      font-family: "Noto Sans Devanagari", "Nirmala UI", Mangal, system-ui, sans-serif;
    }

    * { box-sizing: border-box; }
    html { scroll-behavior: smooth; }
    body { margin: 0; color: var(--ink); background: var(--canvas); line-height: 1.6; }
    body.modal-open { overflow: hidden; }
    a { color: inherit; text-decoration: none; }
    button, input, select, textarea { font: inherit; }
    button { cursor: pointer; }
    .container { width: min(1160px, calc(100% - 40px)); margin: 0 auto; }
    .topbar { background: #082a4a; color: #d6e8f6; font-size: .82rem; }
    .topbar .container { min-height: 39px; display: flex; align-items: center; justify-content: space-between; gap: 16px; }
    .topbar strong { color: #ffe2a8; font-weight: 700; }

    .header-wrap { position: sticky; top: 0; z-index: 30; background: rgba(255,255,255,.94); backdrop-filter: blur(14px); border-bottom: 1px solid rgba(220,231,239,.85); }
    header { height: 78px; display: flex; align-items: center; justify-content: space-between; gap: 24px; }
    .brand { display: flex; align-items: center; gap: 11px; min-width: max-content; }
    .brand-mark { width: 45px; height: 45px; border-radius: 15px; position: relative; display: grid; place-items: center; overflow: hidden; background: linear-gradient(145deg, #f7c66c, #d77b22); color: #0b3457; font-size: 1rem; font-weight: 900; letter-spacing: -.08em; box-shadow: 0 7px 17px rgba(214,123,34,.25); }
    .brand-mark::before { content: ""; position: absolute; width: 70px; height: 70px; border: 1px solid rgba(255,255,255,.7); border-radius: 50%; }
    .brand-mark span { z-index: 1; }
    .brand-text { display: grid; line-height: 1.15; }
    .brand-text strong { color: var(--blue); font-size: 1.02rem; letter-spacing: .025em; }
    .brand-text small { color: #71869a; margin-top: 4px; font-size: .65rem; font-weight: 700; letter-spacing: .06em; }
    .nav { display: flex; align-items: center; gap: 24px; }
    .nav > a:not(.nav-cta) { color: #37526c; font-size: .88rem; font-weight: 650; transition: color .2s; }
    .nav > a:not(.nav-cta):hover { color: var(--teal); }
    .nav-cta, .button { display: inline-flex; justify-content: center; align-items: center; gap: 9px; border: 0; border-radius: 11px; font-weight: 750; transition: transform .2s, box-shadow .2s, background .2s; }
    .nav-cta { padding: 10px 15px; color: #fff; background: var(--blue); font-size: .86rem; }
    .button { min-height: 47px; padding: 11px 20px; }
    .button:hover, .nav-cta:hover { transform: translateY(-2px); box-shadow: 0 10px 22px rgba(13,59,102,.18); }
    .button-primary { color: #fff; background: var(--blue); }
    .button-secondary { color: var(--blue); background: #fff; border: 1px solid #c9d9e5; }
    .button-warm { color: #18364f; background: #ffc96a; }
    .menu-button { display: none; width: 42px; height: 42px; border: 1px solid var(--line); border-radius: 11px; background: #fff; color: var(--blue); font-size: 1.35rem; }

    .hero { isolation: isolate; position: relative; overflow: hidden; background: linear-gradient(120deg, #e7f4fb 0%, #f8fcfe 53%, #fff3dd 100%); }
    .hero::before { content: ""; position: absolute; z-index: -1; width: 550px; height: 550px; right: -210px; top: -240px; border: 62px solid rgba(22,132,91,.08); border-radius: 50%; }
    .hero::after { content: ""; position: absolute; z-index: -1; width: 280px; height: 280px; left: 39%; bottom: -245px; border: 55px solid rgba(242,170,76,.15); border-radius: 50%; }
    .hero .container { min-height: 590px; display: grid; align-items: center; grid-template-columns: 1.14fr .86fr; gap: 65px; padding: 68px 0; }
    .eyebrow { display: inline-flex; align-items: center; gap: 7px; color: #127179; font-size: .82rem; font-weight: 800; letter-spacing: .07em; text-transform: uppercase; }
    .eyebrow::before { content: ""; width: 26px; height: 2px; background: currentColor; }
    h1, h2, h3, p { margin-top: 0; }
    .hero h1 { max-width: 730px; margin: 13px 0 18px; color: #0b3457; font-size: clamp(2.35rem, 5.1vw, 4.15rem); line-height: 1.16; letter-spacing: -.05em; }
    .hero h1 em { color: #c57624; font-style: normal; }
    .hero-copy > p:not(.eyebrow) { max-width: 650px; color: #4e657c; font-size: 1.03rem; }
    .hero-actions { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 29px; }
    .trust { display: flex; flex-wrap: wrap; gap: 19px; margin-top: 31px; color: #486377; font-size: .86rem; font-weight: 700; }
    .trust span { display: inline-flex; align-items: center; gap: 7px; }
    .trust b { display: grid; width: 19px; height: 19px; place-items: center; border-radius: 50%; color: #fff; background: var(--green); font-size: .72rem; }
    .hero-card { position: relative; overflow: hidden; padding: 31px; border: 1px solid rgba(255,255,255,.85); border-radius: 27px; color: #fff; background: linear-gradient(145deg, #124b78, #092f52); box-shadow: 0 26px 55px rgba(13,59,102,.24); }
    .hero-card::after { content: ""; position: absolute; width: 265px; height: 265px; border: 45px solid rgba(255,255,255,.08); border-radius: 50%; right: -134px; top: -110px; }
    .card-brand { display: flex; align-items: center; gap: 10px; padding-bottom: 24px; border-bottom: 1px solid rgba(255,255,255,.16); }
    .card-brand .brand-mark { width: 38px; height: 38px; border-radius: 12px; font-size: .85rem; }
    .card-brand strong { display: block; font-size: .95rem; letter-spacing: .04em; }
    .card-brand small { color: #b6d2e5; font-size: .73rem; }
    .hero-card h2 { max-width: 320px; margin: 28px 0 9px; position: relative; z-index: 1; font-size: 1.75rem; line-height: 1.26; }
    .hero-card > p { position: relative; z-index: 1; color: #b8d5e9; font-size: .89rem; }
    .card-services { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; margin: 25px 0; position: relative; z-index: 1; }
    .card-services span { padding: 9px 10px; border: 1px solid rgba(255,255,255,.13); border-radius: 10px; color: #e3f3fc; background: rgba(255,255,255,.07); font-size: .8rem; }
    .card-footer { display: flex; align-items: center; justify-content: space-between; padding-top: 19px; border-top: 1px solid rgba(255,255,255,.16); position: relative; z-index: 1; }
    .card-footer small { color: #bad6e8; font-size: .72rem; }
    .card-footer b { color: #ffd784; font-size: .86rem; }

    .quick-strip { position: relative; z-index: 2; margin-top: -30px; }
    .quick-grid { display: grid; grid-template-columns: repeat(4, 1fr); overflow: hidden; border: 1px solid #e0eaf0; border-radius: 17px; background: #fff; box-shadow: var(--shadow); }
    .quick-item { display: flex; align-items: center; gap: 13px; padding: 19px; border-right: 1px solid #e2ebf1; transition: background .2s; }
    .quick-item:last-child { border: 0; }
    .quick-item:hover { background: #f4fafc; }
    .quick-icon { width: 41px; height: 41px; display: grid; place-items: center; flex: 0 0 auto; border-radius: 12px; color: #0f7580; background: #e0f4f1; font-size: 1.13rem; }
    .quick-item:nth-child(2) .quick-icon { color: #a96317; background: #fff0da; }
    .quick-item:nth-child(3) .quick-icon { color: #3657a3; background: #e9efff; }
    .quick-item:nth-child(4) .quick-icon { color: #16845b; background: #e1f5eb; }
    .quick-item small { display: block; color: #6e8394; font-size: .73rem; }
    .quick-item b { color: #24465e; font-size: .87rem; }

    section.section { padding: 97px 0; }
    .section-heading { max-width: 680px; margin-bottom: 37px; }
    .section-heading h2, .split-copy h2, .contact-copy h2 { margin: 10px 0 13px; color: #0c385d; font-size: clamp(1.9rem, 3.4vw, 2.8rem); line-height: 1.22; letter-spacing: -.04em; }
    .section-heading p, .split-copy > p, .contact-copy > p { color: var(--muted); }

    .service-toolbar { display: flex; justify-content: space-between; align-items: center; gap: 18px; margin-bottom: 22px; }
    .result-count { color: #60778a; font-size: .86rem; }
    .searchbox { width: min(100%, 330px); display: flex; align-items: center; gap: 9px; padding: 0 13px; border: 1px solid #ccdce6; border-radius: 11px; background: #fff; color: #628094; }
    .searchbox:focus-within { border-color: var(--teal); box-shadow: 0 0 0 4px rgba(0,140,149,.10); }
    .searchbox input { width: 100%; min-height: 43px; border: 0; outline: 0; color: var(--ink); background: transparent; font-size: .88rem; }
    .services-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 17px; }
    .service-card { display: flex; flex-direction: column; min-height: 242px; padding: 23px; border: 1px solid #dce7ee; border-radius: 17px; background: #fff; box-shadow: 0 7px 18px rgba(26,70,99,.035); transition: transform .25s, box-shadow .25s, border-color .25s; }
    .service-card:hover { transform: translateY(-5px); border-color: #a4d4d7; box-shadow: 0 16px 28px rgba(19,81,108,.11); }
    .service-icon { width: 49px; height: 49px; display: grid; place-items: center; margin-bottom: 17px; border-radius: 14px; background: #edf6f8; font-size: 1.35rem; }
    .service-card:nth-child(3n+2) .service-icon { background: #fff3df; }
    .service-card:nth-child(3n) .service-icon { background: #eef0ff; }
    .service-card h3 { margin-bottom: 6px; color: #193f5d; font-size: 1.1rem; line-height: 1.35; }
    .service-card p { margin-bottom: 15px; color: #61778a; font-size: .85rem; }
    .service-card button { align-self: flex-start; margin-top: auto; padding: 0; border: 0; color: #0b747d; background: none; font-size: .84rem; font-weight: 800; }
    .service-card button:hover { color: #075c63; text-decoration: underline; }
    .empty-services { display: none; grid-column: 1 / -1; padding: 45px; border: 1px dashed #b8cbd8; border-radius: 16px; text-align: center; color: #647b8e; background: #fff; }

    .process { background: #e9f5f5; }
    .process-grid { display: grid; grid-template-columns: .9fr 1.1fr; gap: 85px; align-items: center; }
    .steps { display: grid; gap: 13px; }
    .step { display: grid; grid-template-columns: 41px 1fr; gap: 14px; padding: 17px; border: 1px solid #d0e6e6; border-radius: 15px; background: rgba(255,255,255,.68); }
    .step-num { width: 33px; height: 33px; display: grid; place-items: center; border-radius: 10px; color: #fff; background: var(--teal); font-size: .82rem; font-weight: 900; }
    .step h3 { margin: 0 0 3px; color: #16445d; font-size: 1rem; }
    .step p { margin: 0; color: #60778a; font-size: .84rem; }
    .info-panel { position: relative; padding: 34px; overflow: hidden; border-radius: 23px; color: #fff; background: linear-gradient(150deg, #115b7d, #0d3762); box-shadow: 0 20px 34px rgba(13,59,102,.18); }
    .info-panel::before { content: ""; position: absolute; width: 305px; height: 305px; right: -165px; bottom: -170px; border: 52px solid rgba(242,170,76,.17); border-radius: 50%; }
    .info-panel .eyebrow { color: #f9cc78; }
    .info-panel h3 { position: relative; margin: 10px 0; font-size: 1.75rem; line-height: 1.35; }
    .info-panel > p { position: relative; color: #bfdaea; }
    .panel-list { position: relative; display: grid; gap: 10px; margin-top: 26px; }
    .panel-list span { display: flex; align-items: center; gap: 10px; color: #edf8ff; font-size: .88rem; }
    .panel-list i { width: 19px; height: 19px; display: grid; place-items: center; border-radius: 50%; color: #0d3b66; background: #ffd273; font-style: normal; font-size: .65rem; font-weight: 900; }

    .schemes-wrap { display: grid; grid-template-columns: .84fr 1.16fr; gap: 59px; align-items: start; }
    .scheme-note { padding: 25px; border: 1px solid #f0d9ad; border-radius: 18px; background: #fff9ed; color: #73511f; font-size: .9rem; }
    .scheme-note b { color: #9d6318; }
    .schemes { display: grid; gap: 11px; }
    .scheme-link { display: flex; align-items: center; gap: 14px; padding: 16px; border: 1px solid #dce7ee; border-radius: 14px; background: #fff; transition: transform .2s, border-color .2s; }
    .scheme-link:hover { transform: translateX(4px); border-color: #9fcbd1; }
    .scheme-link .scheme-icon { width: 39px; height: 39px; display: grid; place-items: center; flex: 0 0 auto; border-radius: 11px; background: #eef7fa; font-size: 1.05rem; }
    .scheme-link span { flex: 1; }
    .scheme-link small { display: block; color: #74899a; font-size: .74rem; }
    .scheme-link b { color: #234861; font-size: .91rem; }
    .scheme-link > i { color: #168b8e; font-style: normal; }

    .print-section { padding: 85px 0; color: #fff; background: #082e50; }
    .print-intro { display: flex; justify-content: space-between; align-items: end; gap: 35px; margin-bottom: 30px; }
    .print-intro h2 { max-width: 700px; margin: 9px 0 0; font-size: clamp(1.95rem, 3.5vw, 2.85rem); line-height: 1.23; letter-spacing: -.04em; }
    .print-intro .eyebrow { color: #f7c56e; }
    .print-intro > p { max-width: 330px; margin: 0; color: #b5d2e5; font-size: .88rem; }
    .print-studio { display: grid; grid-template-columns: .9fr 1.1fr; gap: 18px; }
    .print-controls, .print-preview { border: 1px solid rgba(255,255,255,.16); border-radius: 19px; background: rgba(255,255,255,.07); }
    .print-controls { padding: 25px; }
    .print-controls h3 { margin-bottom: 16px; font-size: 1.1rem; }
    .upload-zone { display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 122px; padding: 17px; border: 1.5px dashed #71a6c3; border-radius: 14px; text-align: center; background: rgba(6,42,74,.18); cursor: pointer; transition: background .2s; }
    .upload-zone:hover { background: rgba(255,255,255,.08); }
    .upload-zone input { position: absolute; width: 1px; height: 1px; opacity: 0; }
    .upload-zone b { color: #fcd482; font-size: .91rem; }
    .upload-zone span { color: #b7d4e5; font-size: .76rem; }
    .settings-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin: 18px 0; }
    .field-label { display: grid; gap: 5px; color: #bfd9e9; font-size: .76rem; }
    .field-label input, .field-label select { width: 100%; padding: 9px 10px; border: 1px solid #5f91ae; border-radius: 9px; outline: 0; color: #ecf8ff; background: #0c426a; }
    .field-label input:focus, .field-label select:focus { border-color: #f5c36d; }
    .price-box { display: flex; align-items: center; justify-content: space-between; gap: 8px; padding: 13px 14px; border-radius: 12px; background: rgba(0,0,0,.19); }
    .price-box small { display: block; color: #b3d0e1; }
    .price-box b { color: #ffcf7c; font-size: 1.22rem; }
    .print-actions { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 14px; }
    .print-actions .button { min-height: 43px; padding: 8px; font-size: .83rem; }
    .print-preview { min-height: 360px; padding: 19px; }
    .preview-label { display: flex; justify-content: space-between; gap: 12px; color: #bed8e8; font-size: .78rem; }
    .preview-label b { color: #ffcf7c; }
    .paper { position: relative; display: grid; place-items: center; min-height: 296px; margin-top: 14px; overflow: hidden; border-radius: 7px; color: #607d92; background: #eef4f6; }
    .paper img { width: 100%; height: 296px; object-fit: contain; }
    .paper .placeholder { max-width: 260px; padding: 20px; text-align: center; font-size: .86rem; }
    .paper .placeholder span { display: block; margin-bottom: 8px; font-size: 2rem; }
    .pdf-preview { display: none; padding: 22px; color: #426075; text-align: center; }
    .pdf-preview b { display: block; margin-top: 8px; color: #174768; }

    .about { background: #fff; }
    .about-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 78px; align-items: center; }
    .about-visual { display: grid; grid-template-columns: 1fr 1fr; gap: 13px; }
    .about-large, .about-small { border-radius: 19px; overflow: hidden; }
    .about-large { min-height: 325px; padding: 28px; display: flex; flex-direction: column; justify-content: end; color: #fff; background: linear-gradient(155deg, #0f6383, #0c355d); }
    .about-large .brand-mark { margin-bottom: auto; }
    .about-large h3 { margin: 18px 0 3px; font-size: 1.5rem; line-height: 1.25; }
    .about-large p { margin: 0; color: #c4deec; font-size: .86rem; }
    .about-stack { display: grid; gap: 13px; }
    .about-small { min-height: 156px; padding: 20px; color: #194561; background: #f9e6bf; }
    .about-small:nth-child(2) { color: #fff; background: #16846d; }
    .about-small b { display: block; font-size: 2rem; line-height: 1; }
    .about-small span { display: block; margin-top: 9px; font-size: .84rem; font-weight: 700; }
    .about-points { display: grid; gap: 10px; margin: 25px 0 29px; }
    .about-points span { display: flex; align-items: center; gap: 10px; color: #476479; font-size: .9rem; }
    .about-points i { width: 23px; height: 23px; display: grid; place-items: center; flex: 0 0 auto; border-radius: 50%; color: #fff; background: var(--green); font-style: normal; font-size: .72rem; }

    .faq-grid { display: grid; grid-template-columns: .8fr 1.2fr; gap: 74px; align-items: start; }
    .faq-side { position: sticky; top: 100px; }
    .faq-side h2 { margin: 10px 0 15px; color: #0c385d; font-size: clamp(1.9rem, 3.4vw, 2.7rem); line-height: 1.25; letter-spacing: -.04em; }
    .faq-side p { color: var(--muted); }
    .faq-list { display: grid; gap: 10px; }
    details { border: 1px solid #dbe7ee; border-radius: 13px; background: #fff; }
    summary { display: flex; align-items: center; justify-content: space-between; gap: 20px; padding: 17px 18px; color: #274a62; font-weight: 760; cursor: pointer; list-style: none; }
    summary::-webkit-details-marker { display: none; }
    summary::after { content: "+"; width: 23px; height: 23px; display: grid; place-items: center; flex: 0 0 auto; border-radius: 7px; color: #0a7079; background: #e4f4f3; font-size: 1.12rem; font-weight: 500; }
    details[open] summary::after { content: "−"; }
    details p { margin: 0; padding: 0 18px 17px; color: #61778a; font-size: .88rem; }

    .contact { padding: 78px 0; color: #fff; background: linear-gradient(110deg, #0b3960, #0e6380); }
    .contact-grid { display: grid; grid-template-columns: .85fr 1.15fr; gap: 65px; align-items: center; }
    .contact .eyebrow { color: #ffd17a; }
    .contact h2 { color: #fff; }
    .contact-copy > p { color: #c2dbe8; }
    .contact-details { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
    .contact-detail { display: flex; align-items: center; gap: 12px; min-height: 93px; padding: 15px; border: 1px solid rgba(255,255,255,.17); border-radius: 14px; background: rgba(255,255,255,.08); transition: background .2s; }
    .contact-detail:hover { background: rgba(255,255,255,.14); }
    .contact-detail:last-child { grid-column: 1 / -1; }
    .contact-detail .contact-icon { width: 38px; height: 38px; display: grid; place-items: center; flex: 0 0 auto; border-radius: 10px; color: #0e5574; background: #fbd27f; }
    .contact-detail small { display: block; color: #b7d4e5; font-size: .73rem; }
    .contact-detail b { display: block; color: #fff; font-size: .88rem; line-height: 1.4; }

    footer { padding: 25px 0; color: #8da8b9; background: #062944; }
    footer .container { display: flex; align-items: center; justify-content: space-between; gap: 22px; }
    footer .brand-text strong { color: #fff; }
    footer .brand-text small { color: #9eb8c9; }
    footer p { margin: 0; font-size: .79rem; }
    .whatsapp { position: fixed; z-index: 25; right: 23px; bottom: 23px; width: 54px; height: 54px; display: grid; place-items: center; border: 0; border-radius: 50%; color: #fff; background: #20b866; box-shadow: 0 11px 25px rgba(0,0,0,.22); font-size: 1.5rem; }
    .whatsapp:hover { background: #139b51; }

    .modal { position: fixed; z-index: 50; inset: 0; display: none; align-items: center; justify-content: center; padding: 20px; background: rgba(4,29,48,.64); backdrop-filter: blur(4px); }
    .modal.show { display: flex; animation: fade .18s ease-out; }
    @keyframes fade { from { opacity: 0; } to { opacity: 1; } }
    .dialog { position: relative; width: min(100%, 520px); max-height: min(720px, calc(100vh - 40px)); overflow: auto; padding: 29px; border-radius: 21px; background: #fff; box-shadow: 0 24px 70px rgba(0,0,0,.22); }
    .dialog h2 { margin: 0 35px 5px 0; color: #0e3b60; font-size: 1.55rem; line-height: 1.3; }
    .dialog > p { color: #62788a; font-size: .88rem; }
    .close { position: absolute; top: 17px; right: 17px; width: 33px; height: 33px; border: 0; border-radius: 9px; color: #436078; background: #eef4f7; font-size: 1.35rem; line-height: 1; }
    .close:hover { color: #0d3b66; background: #e1edf2; }
    .form-grid { display: grid; gap: 14px; margin-top: 20px; }
    .form-grid label { display: grid; gap: 5px; color: #426176; font-size: .82rem; font-weight: 700; }
    .form-grid input, .form-grid select, .form-grid textarea { width: 100%; padding: 11px 12px; border: 1px solid #cedde6; border-radius: 10px; outline: 0; color: #173b55; background: #fff; }
    .form-grid textarea { min-height: 76px; resize: vertical; }
    .form-grid input:focus, .form-grid select:focus, .form-grid textarea:focus { border-color: #0b8a91; box-shadow: 0 0 0 4px rgba(0,140,149,.10); }
    .payment-card { display: grid; grid-template-columns: 130px 1fr; gap: 21px; align-items: center; margin: 21px 0; padding: 18px; border-radius: 15px; background: #f2faf9; }
    .qr { width: 130px; height: 130px; display: grid; grid-template-columns: repeat(9, 1fr); grid-template-rows: repeat(9, 1fr); gap: 3px; padding: 7px; border: 6px solid #153e5d; border-radius: 7px; background: #fff; }
    .qr span { background: transparent; }
    .qr span.fill { background: #153e5d; }
    .qr span.finder { background: #153e5d; box-shadow: inset 0 0 0 8px #fff, inset 0 0 0 13px #153e5d; }
    .payment-card small { display: block; color: #627d8e; }
    .payment-card b { display: block; margin: 5px 0 12px; color: #164a69; font-size: 1.1rem; overflow-wrap: anywhere; }
    .upi-link { color: #087d78; font-size: .85rem; font-weight: 800; text-decoration: underline; }
    .notice { margin: 14px 0 0; padding: 11px 13px; border-radius: 10px; color: #7b571e; background: #fff4dc; font-size: .78rem; }
    .toast { position: fixed; z-index: 70; left: 50%; bottom: 30px; max-width: calc(100% - 40px); padding: 12px 18px; border-radius: 10px; color: #fff; background: #173e5a; box-shadow: 0 10px 25px rgba(0,0,0,.2); font-size: .88rem; transform: translate(-50%, 100px); opacity: 0; transition: transform .25s, opacity .25s; }
    .toast.show { transform: translate(-50%, 0); opacity: 1; }
    .admin-link { padding: 8px 11px; border: 1px solid #50758d; border-radius: 8px; color: #d5e8f2; background: transparent; font-size: .78rem; }
    .admin-link:hover { color: #fff; border-color: #f6c56e; }
    .payment-qr-image { width: 130px; height: 130px; padding: 6px; border: 6px solid #153e5d; border-radius: 8px; background: #fff; object-fit: contain; }
    .payment-summary { padding: 11px 13px; border: 1px solid #cfe8e5; border-radius: 10px; color: #19556a; background: #ecf8f6; font-size: .82rem; }
    .payment-summary strong { color: #087b78; }
    .admin-dialog { width: min(100%, 1030px); }
    .admin-login { max-width: 390px; margin: 18px auto 4px; padding: 24px; border: 1px solid #d7e4eb; border-radius: 16px; background: #f7fbfd; text-align: center; }
    .admin-login .lock { display: grid; width: 52px; height: 52px; place-items: center; margin: 0 auto 12px; border-radius: 15px; color: #0e6079; background: #dff2f3; font-size: 1.35rem; }
    .admin-login h3 { margin: 0 0 6px; color: #123d5c; }
    .admin-login p { margin-bottom: 16px; color: #637a8b; font-size: .8rem; }
    .admin-dashboard { display: none; }
    .admin-dashboard.show { display: block; }
    .admin-hero { display: flex; justify-content: space-between; align-items: flex-start; gap: 20px; margin: 19px 0; padding: 18px; border-radius: 15px; color: #effbff; background: linear-gradient(120deg, #0e526f, #0b3a61); }
    .admin-hero h3 { margin: 0 0 3px; font-size: 1.15rem; }
    .admin-hero p { margin: 0; color: #bfd9e9; font-size: .78rem; }
    .admin-hero .button { flex: 0 0 auto; min-height: 39px; padding: 8px 12px; font-size: .8rem; }
    .admin-columns { display: grid; grid-template-columns: .8fr 1.2fr; gap: 16px; }
    .admin-box { padding: 18px; border: 1px solid #dbe7ed; border-radius: 14px; background: #fbfdfe; }
    .admin-box h3 { margin: 0 0 13px; color: #194762; font-size: 1.02rem; }
    .admin-box .form-grid { margin-top: 0; gap: 10px; }
    .inline-check { display: flex !important; align-items: center; gap: 7px; color: #49687c !important; font-size: .78rem !important; }
    .inline-check input { width: auto !important; }
    .gateway-note { margin-top: 11px; padding: 10px; border-radius: 9px; color: #7a5b26; background: #fff3dc; font-size: .76rem; }
    .orders-box { margin-top: 16px; }
    .order-filter { display: flex; justify-content: space-between; align-items: center; gap: 12px; margin-bottom: 12px; }
    .order-filter small { color: #667f90; }
    .order-filter select { padding: 7px 9px; border: 1px solid #ccdde6; border-radius: 8px; color: #31566e; background: #fff; font-size: .78rem; }
    .order-table-wrap { overflow-x: auto; border: 1px solid #dbe7ed; border-radius: 10px; }
    .order-table { width: 100%; min-width: 665px; border-collapse: collapse; text-align: left; font-size: .78rem; }
    .order-table th, .order-table td { padding: 11px; border-bottom: 1px solid #e5edf2; vertical-align: top; }
    .order-table th { color: #577185; background: #f4f8fa; font-size: .71rem; letter-spacing: .025em; text-transform: uppercase; }
    .order-table tr:last-child td { border-bottom: 0; }
    .order-table b { display: block; color: #1c4660; }
    .order-table small { display: block; color: #738b9b; }
    .status { display: inline-block; padding: 3px 7px; border-radius: 99px; font-size: .68rem; font-weight: 800; }
    .status.pending { color: #875b18; background: #fff0d4; }
    .status.paid { color: #13704e; background: #dcf4e8; }
    .table-actions { display: flex; flex-wrap: wrap; gap: 5px; }
    .table-actions button { padding: 5px 7px; border: 1px solid #cbdde7; border-radius: 6px; color: #1c5b77; background: #fff; font-size: .7rem; font-weight: 700; }
    .table-actions button:hover { border-color: #17838a; color: #087278; }
    .table-actions button.pay { color: #126642; border-color: #a3d8bd; background: #effaf4; }
    .order-empty { padding: 24px; color: #708897; text-align: center; font-size: .83rem; }
    .receipt { display: none; }
    @media (max-width: 760px) { .admin-columns { grid-template-columns: 1fr; } .admin-hero { align-items: stretch; flex-direction: column; } .admin-hero .button { width: 100%; } }

    @media (max-width: 920px) {
      .nav { gap: 14px; }
      .nav > a:not(.nav-cta) { font-size: .8rem; }
      .hero .container { grid-template-columns: 1fr .8fr; gap: 30px; }
      .services-grid { grid-template-columns: repeat(2, 1fr); }
      .process-grid, .schemes-wrap, .about-grid, .faq-grid, .contact-grid { gap: 39px; }
      .about-grid, .faq-grid { grid-template-columns: 1fr 1fr; }
    }
    @media (max-width: 760px) {
      .container { width: min(100% - 30px, 580px); }
      .topbar .container { justify-content: center; min-height: 36px; font-size: .72rem; text-align: center; }
      .topbar .container span:last-child { display: none; }
      header { height: 68px; }
      .brand-mark { width: 40px; height: 40px; border-radius: 13px; font-size: .88rem; }
      .brand-text strong { font-size: .9rem; }
      .brand-text small { font-size: .55rem; }
      .menu-button { display: grid; place-items: center; }
      .nav { position: absolute; top: 68px; right: 15px; left: 15px; display: none; flex-direction: column; align-items: stretch; gap: 0; padding: 10px; border: 1px solid #d9e6ed; border-radius: 15px; background: #fff; box-shadow: var(--shadow); }
      .nav.open { display: flex; }
      .nav > a:not(.nav-cta) { padding: 11px; font-size: .91rem; }
      .nav-cta { margin: 7px 2px 2px; }
      .hero .container { min-height: auto; grid-template-columns: 1fr; gap: 37px; padding: 58px 0 62px; }
      .hero h1 { font-size: clamp(2.15rem, 10.5vw, 3.15rem); }
      .hero-copy > p:not(.eyebrow) { font-size: .95rem; }
      .hero-card { padding: 25px; }
      .quick-strip { margin-top: -20px; }
      .quick-grid { grid-template-columns: 1fr 1fr; }
      .quick-item { padding: 14px; border-bottom: 1px solid #e2ebf1; }
      .quick-item:nth-child(2) { border-right: 0; }
      .quick-item:nth-child(3), .quick-item:nth-child(4) { border-bottom: 0; }
      .quick-icon { width: 35px; height: 35px; }
      section.section { padding: 68px 0; }
      .section-heading { margin-bottom: 27px; }
      .service-toolbar { align-items: stretch; flex-direction: column-reverse; }
      .searchbox { width: 100%; }
      .services-grid, .process-grid, .schemes-wrap, .about-grid, .faq-grid, .contact-grid, .print-studio { grid-template-columns: 1fr; }
      .services-grid { gap: 12px; }
      .service-card { min-height: 213px; }
      .process-grid, .schemes-wrap, .about-grid, .faq-grid, .contact-grid { gap: 32px; }
      .process .split-copy { order: -1; }
      .info-panel { padding: 28px; }
      .print-section { padding: 65px 0; }
      .print-intro { align-items: start; flex-direction: column; gap: 11px; }
      .print-intro > p { max-width: 100%; }
      .print-preview { min-height: 315px; }
      .paper, .paper img { min-height: 240px; height: 240px; }
      .faq-side { position: static; }
      .contact-details { grid-template-columns: 1fr; }
      .contact-detail:last-child { grid-column: auto; }
      footer .container { align-items: flex-start; flex-direction: column; gap: 13px; }
      footer p { max-width: 280px; }
      .payment-card { grid-template-columns: 1fr; justify-items: center; text-align: center; }
    }
    @media (max-width: 390px) {
      .quick-grid { grid-template-columns: 1fr; }
      .quick-item, .quick-item:nth-child(2), .quick-item:nth-child(3) { border-right: 0; border-bottom: 1px solid #e2ebf1; }
      .settings-grid, .print-actions { grid-template-columns: 1fr; }
      .hero-actions .button { width: 100%; }
    }
    @media print {
      body * { visibility: hidden; }
      #printArea, #printArea * { visibility: visible; }
      #printArea { position: absolute; left: 0; top: 0; width: 100%; }
    }
  </style>
</head>
<body>
  <div class="topbar"><div class="container"><span><strong>●</strong> राजस्थान ई-मित्र एवं डिजिटल सेवा केंद्र</span><span>सोम–शनि: सुबह 9 बजे – शाम 7 बजे</span></div></div>
  <div class="header-wrap">
    <header class="container">
      <a class="brand" href="#home" aria-label="मुखपृष्ठ">
        <span class="brand-mark"><span>JB</span></span>
        <span class="brand-text"><strong>JAI BHEEM</strong><small>E-MITRA CENTER • UDRASAR</small></span>
      </a>
      <button class="menu-button" id="menuButton" aria-label="मेनू खोलें" aria-expanded="false">☰</button>
      <nav class="nav" id="siteNav">
        <a href="#home">मुखपृष्ठ</a><a href="#services">सेवाएँ</a><a href="#schemes">योजनाएँ</a><a href="#print">प्रिंट स्टूडियो</a><a href="#contact">संपर्क</a>
        <a class="nav-cta" href="tel:+917231005148">☎ अभी कॉल करें</a>
      </nav>
    </header>
  </div>

  <main>
    <section class="hero" id="home">
      <div class="container">
        <div class="hero-copy">
          <span class="eyebrow">भरोसेमंद डिजिटल सेवा केंद्र</span>
          <h1>सरकारी और डिजिटल सेवाएँ, <em>अब आपके गाँव में।</em></h1>
          <p>ई-मित्र, आधार, पैन कार्ड, सरकारी योजनाएँ, ऑनलाइन फॉर्म और प्रिंटिंग—हर जरूरी काम एक ही जगह, सही मार्गदर्शन के साथ।</p>
          <div class="hero-actions">
            <a class="button button-primary" href="#services">सभी सेवाएँ देखें <span>→</span></a>
            <a class="button button-secondary" href="tel:+917231005148">☎ 72310 05148</a>
          </div>
          <div class="trust"><span><b>✓</b> अनुभवी सहायता</span><span><b>✓</b> उचित सेवा शुल्क</span><span><b>✓</b> तेज़ काम</span></div>
        </div>
        <aside class="hero-card" aria-label="Jai Bheem E-Mitra Center">
          <div class="card-brand"><span class="brand-mark"><span>JB</span></span><span><strong>JAI BHEEM</strong><small>ई-मित्र सेंटर • उदरासर</small></span></div>
          <h2>आपका अपना सेवा केंद्र</h2>
          <p>सही दस्तावेज़, सही जानकारी और समय पर सहायता।</p>
          <div class="card-services"><span>ई-मित्र सेवाएँ</span><span>दस्तावेज़ प्रिंट</span><span>ऑनलाइन आवेदन</span><span>सरकारी योजनाएँ</span></div>
          <div class="card-footer"><small>उदरासर, श्री डूँगरगढ़, बीकानेर</small><b>सेवा में सदैव</b></div>
        </aside>
      </div>
    </section>

    <div class="quick-strip"><div class="container"><div class="quick-grid">
      <a class="quick-item" href="#services"><span class="quick-icon">▦</span><span><small>एक जगह पर</small><b>डिजिटल सेवाएँ</b></span></a>
      <a class="quick-item" href="#schemes"><span class="quick-icon">◈</span><span><small>विश्वसनीय सहायता</small><b>सरकारी योजनाएँ</b></span></a>
      <a class="quick-item" href="#print"><span class="quick-icon">▣</span><span><small>तेज़ व साफ़</small><b>प्रिंट व स्कैन</b></span></a>
      <a class="quick-item" href="tel:+917231005148"><span class="quick-icon">☎</span><span><small>सहायता चाहिए?</small><b>हमें कॉल करें</b></span></a>
    </div></div></div>

    <section class="section" id="services">
      <div class="container">
        <div class="section-heading"><span class="eyebrow">हमारी सेवाएँ</span><h2>रोज़मर्रा के ज़रूरी काम, आसानी से।</h2><p>सेवा चुनें और अपनी जरूरत बताएं। हम आवश्यक दस्तावेज़ व अगला कदम स्पष्ट रूप से बताएँगे।</p></div>
        <div class="service-toolbar"><span class="result-count" id="resultCount">12 सेवाएँ उपलब्ध हैं</span><label class="searchbox"><span>⌕</span><input id="serviceSearch" type="search" placeholder="सेवा खोजें…" autocomplete="off"></label></div>
        <div class="services-grid" id="serviceGrid">
          <article class="service-card" data-service="ई-मित्र सेवाएँ बिल भुगतान प्रमाणपत्र ऑनलाइन आवेदन"><span class="service-icon">▦</span><h3>ई-मित्र सेवाएँ</h3><p>बिल भुगतान, प्रमाणपत्र और ऑनलाइन सरकारी सेवाओं में सहायता।</p><button data-service-name="ई-मित्र सेवाएँ">सहायता लें →</button></article>
          <article class="service-card" data-service="आधार सेवा अपडेट पीवीसी कार्ड डाउनलोड"><span class="service-icon">▤</span><h3>आधार सहायता</h3><p>आधार डाउनलोड, PVC कार्ड, अपडेट के लिए मार्गदर्शन।</p><button data-service-name="आधार सहायता">सहायता लें →</button></article>
          <article class="service-card" data-service="पैन कार्ड नया सुधार प्रिंट"><span class="service-icon">▭</span><h3>पैन कार्ड</h3><p>नया आवेदन, सुधार, ई-पैन व पैन कार्ड प्रिंट सहायता।</p><button data-service-name="पैन कार्ड">सहायता लें →</button></article>
          <article class="service-card" data-service="जाति आय मूल निवास प्रमाणपत्र"><span class="service-icon">◫</span><h3>प्रमाण पत्र</h3><p>जाति, आय, मूल निवास व अन्य प्रमाणपत्र आवेदन।</p><button data-service-name="प्रमाण पत्र">सहायता लें →</button></article>
          <article class="service-card" data-service="भर्ती नौकरी फॉर्म एडमिट कार्ड रिजल्ट"><span class="service-icon">✦</span><h3>भर्ती व परीक्षा</h3><p>ऑनलाइन फॉर्म, एडमिट कार्ड, रिजल्ट और आवेदन प्रिंट।</p><button data-service-name="भर्ती व परीक्षा">सहायता लें →</button></article>
          <article class="service-card" data-service="बिजली पानी मोबाइल बिल भुगतान रिचार्ज"><span class="service-icon">⚡</span><h3>बिल भुगतान</h3><p>बिजली, पानी, मोबाइल और अन्य बिलों का सुरक्षित भुगतान।</p><button data-service-name="बिल भुगतान">सहायता लें →</button></article>
          <article class="service-card" data-service="फोटो कॉपी स्कैन लेमिनेशन प्रिंट"><span class="service-icon">▣</span><h3>प्रिंट, स्कैन व कॉपी</h3><p>A4 प्रिंट, फोटो कॉपी, स्कैन और लेमिनेशन सेवा।</p><button data-service-name="प्रिंट, स्कैन व कॉपी">सहायता लें →</button></article>
          <article class="service-card" data-service="ड्राइविंग लाइसेंस डीएल आवेदन प्रिंट"><span class="service-icon">▱</span><h3>ड्राइविंग लाइसेंस</h3><p>लाइसेंस आवेदन, स्लॉट व डिजिटल DL प्रिंट सहायता।</p><button data-service-name="ड्राइविंग लाइसेंस">सहायता लें →</button></article>
          <article class="service-card" data-service="राशन कार्ड जन आधार परिवार आईडी"><span class="service-icon">▧</span><h3>जन आधार व राशन</h3><p>जन आधार, राशन कार्ड और परिवार विवरण की सहायता।</p><button data-service-name="जन आधार व राशन">सहायता लें →</button></article>
          <article class="service-card" data-service="पासपोर्ट फोटो आईडी कार्ड डिजाइन"><span class="service-icon">◉</span><h3>फोटो व ID कार्ड</h3><p>पासपोर्ट फोटो, स्कूल/स्टाफ ID और कार्ड डिजाइन।</p><button data-service-name="फोटो व ID कार्ड">सहायता लें →</button></article>
          <article class="service-card" data-service="जीएसटी सीएससी रजिस्ट्रेशन व्यापार"><span class="service-icon">▥</span><h3>व्यापार पंजीकरण</h3><p>GST, CSC ID और व्यवसाय संबंधी आवेदन में सहायता।</p><button data-service-name="व्यापार पंजीकरण">सहायता लें →</button></article>
          <article class="service-card" data-service="पोस्टर बायोडाटा पीपीटी डिजाइन"><span class="service-icon">✎</span><h3>डिज़ाइन सेवाएँ</h3><p>पोस्टर, विवाह बायोडाटा, प्रोफाइल और PPT डिजाइन।</p><button data-service-name="डिज़ाइन सेवाएँ">सहायता लें →</button></article>
          <div class="empty-services" id="emptyServices">इस नाम की कोई सेवा नहीं मिली। कृपया हमें कॉल करें—हम मदद करेंगे।</div>
        </div>
      </div>
    </section>

    <section class="section process">
      <div class="container process-grid">
        <div class="split-copy"><span class="eyebrow">कैसे काम करता है</span><h2>सरल प्रक्रिया, स्पष्ट जानकारी।</h2><p>हर आवेदन की जरूरत अलग होती है। हमारे साथ काम शुरू करने से पहले आपको सही दस्तावेज़ और संभावित प्रक्रिया की जानकारी मिलती है।</p><div class="steps"><div class="step"><span class="step-num">01</span><div><h3>सेवा चुनें</h3><p>ऑनलाइन सेवा चुनें या कॉल करके अपनी जरूरत बताएं।</p></div></div><div class="step"><span class="step-num">02</span><div><h3>दस्तावेज़ तैयार करें</h3><p>हम जरूरी दस्तावेज़ों की सूची साझा करेंगे।</p></div></div><div class="step"><span class="step-num">03</span><div><h3>काम पूरा करें</h3><p>सेवा की स्थिति व अगली जानकारी समय पर पाएं।</p></div></div></div></div>
        <aside class="info-panel"><span class="eyebrow">सहायता चाहिए?</span><h3>काम शुरू करने से पहले एक बार बात कर लें।</h3><p>आपके समय और चक्कर—दोनों की बचत के लिए हम पहले सही जानकारी देते हैं।</p><div class="panel-list"><span><i>✓</i> दस्तावेज़ की सामान्य सूची</span><span><i>✓</i> आवेदन की प्रक्रिया की जानकारी</span><span><i>✓</i> काम की स्थिति पर सहायता</span></div><a class="button button-warm" href="tel:+917231005148" style="margin-top:28px">☎ 72310 05148</a></aside>
      </div>
    </section>

    <section class="section" id="schemes">
      <div class="container schemes-wrap">
        <div class="split-copy"><span class="eyebrow">उपयोगी लिंक</span><h2>सरकारी पोर्टल, एक आसान जगह पर।</h2><p>नीचे दिए लिंक आपको आधिकारिक वेबसाइट पर ले जाते हैं। आवेदन या जानकारी के लिए संबंधित पोर्टल पर नवीनतम निर्देश अवश्य जाँचें।</p><div class="scheme-note"><b>ध्यान दें:</b> किसी भी सरकारी सेवा के लिए OTP, पासवर्ड या बैंक PIN किसी को न दें। सहायता के लिए केंद्र पर संपर्क करें।</div></div>
        <div class="schemes">
          <a class="scheme-link" href="https://sso.rajasthan.gov.in/signin" target="_blank" rel="noopener noreferrer"><span class="scheme-icon">◈</span><span><small>राजस्थान सरकार</small><b>राजस्थान SSO पोर्टल</b></span><i>↗</i></a>
          <a class="scheme-link" href="https://emitra.rajasthan.gov.in/" target="_blank" rel="noopener noreferrer"><span class="scheme-icon">▦</span><span><small>राजस्थान ई-गवर्नेंस</small><b>ई-मित्र राजस्थान</b></span><i>↗</i></a>
          <a class="scheme-link" href="https://myaadhaar.uidai.gov.in/" target="_blank" rel="noopener noreferrer"><span class="scheme-icon">▤</span><span><small>UIDAI</small><b>माय आधार पोर्टल</b></span><i>↗</i></a>
          <a class="scheme-link" href="https://www.onlineservices.protean-tinpan.com/" target="_blank" rel="noopener noreferrer"><span class="scheme-icon">▭</span><span><small>Protean / PAN सेवाएँ</small><b>ऑनलाइन पैन सेवाएँ</b></span><i>↗</i></a>
          <a class="scheme-link" href="https://www.csc.gov.in/" target="_blank" rel="noopener noreferrer"><span class="scheme-icon">▥</span><span><small>Digital India</small><b>कॉमन सर्विस सेंटर (CSC)</b></span><i>↗</i></a>
        </div>
      </div>
    </section>

    <section class="print-section" id="print">
      <div class="container">
        <div class="print-intro"><div><span class="eyebrow">वर्किंग प्रिंट स्टूडियो</span><h2>A4 दस्तावेज़ की प्रिंट रिक्वेस्ट, अब ऑनलाइन।</h2></div><p>फ़ाइल चुनें, पेज और कॉपी चुनें, कीमत देखें और प्रिंट रिक्वेस्ट बनाएं। अंतिम प्रिंट से पहले केंद्र की पुष्टि ज़रूरी है।</p></div>
        <div class="print-studio">
          <div class="print-controls"><h3>1. फाइल और प्रिंट सेटिंग</h3><label class="upload-zone"><input id="fileInput" type="file" accept="image/*,application/pdf"><b>＋ फाइल चुनें</b><span id="fileName">JPG, PNG या PDF (अधिकतम 10 MB)</span></label><div class="settings-grid"><label class="field-label">प्रिंट मोड<select id="printMode"><option value="bw">ब्लैक एंड व्हाइट</option><option value="color">कलर</option></select></label><label class="field-label">पेज<input id="pages" type="number" min="1" max="100" value="1"></label><label class="field-label">कॉपी<input id="copies" type="number" min="1" max="20" value="1"></label><label class="field-label">कागज़<select id="paperSize"><option>A4</option><option>A5</option></select></label></div><div class="price-box"><span><small>अनुमानित प्रिंट शुल्क</small><span id="priceText">1 पेज × 1 कॉपी</span></span><b id="price">₹3</b></div><div class="print-actions"><button class="button button-warm" id="openPayment">▦ भुगतान विवरण</button><button class="button button-secondary" id="requestPrint">🖨 प्रिंट रिक्वेस्ट</button></div></div>
          <div class="print-preview" id="printArea"><div class="preview-label"><span>2. फाइल प्रीव्यू</span><b id="previewStatus">फाइल चुनें</b></div><div class="paper" id="paper"><div class="placeholder" id="placeholder"><span>▣</span>आपकी चुनी हुई फाइल का प्रीव्यू यहाँ दिखाई देगा।</div><div class="pdf-preview" id="pdfPreview"><span style="font-size:2.1rem">▤</span><b id="pdfName">PDF दस्तावेज़</b><small>PDF का प्रिंट विकल्प अगले चरण में उपलब्ध होगा।</small></div><img id="imagePreview" alt="अपलोड की गई फाइल का प्रीव्यू"></div></div>
        </div>
      </div>
    </section>

    <section class="section about">
      <div class="container about-grid"><div class="about-visual"><div class="about-large"><span class="brand-mark"><span>JB</span></span><h3>सेवा में<br>सम्मान और भरोसा</h3><p>आपकी डिजिटल जरूरतों के साथ।</p></div><div class="about-stack"><div class="about-small"><b>9–7</b><span>सोमवार से शनिवार उपलब्ध</span></div><div class="about-small"><b>12+</b><span>मुख्य डिजिटल सेवाएँ</span></div></div></div><div class="split-copy"><span class="eyebrow">हमारे बारे में</span><h2>उदरासर का अपना डिजिटल सहायता केंद्र।</h2><p>Jai Bheem E-Mitra Center में हमारा उद्देश्य हर व्यक्ति को सही डिजिटल सेवा तक सरल पहुँच देना है। हम काम को जल्दी, स्पष्टता से और सम्मान के साथ करने पर विश्वास रखते हैं।</p><div class="about-points"><span><i>✓</i> स्थानीय लोगों की जरूरतों को समझने वाली सहायता</span><span><i>✓</i> ऑनलाइन फॉर्म और दस्तावेज़ों में मार्गदर्शन</span><span><i>✓</i> केंद्र पर व्यक्तिगत सहायता उपलब्ध</span></div><a class="button button-primary" href="#contact">संपर्क जानकारी देखें →</a></div></div>
    </section>

    <section class="section" id="faq"><div class="container faq-grid"><div class="faq-side"><span class="eyebrow">अक्सर पूछे जाने वाले प्रश्न</span><h2>आपके सवालों के आसान जवाब।</h2><p>कोई और सवाल हो तो फोन पर बात करें—हम उचित जानकारी देने की कोशिश करेंगे।</p><a class="button button-primary" href="tel:+917231005148" style="margin-top:12px">☎ कॉल करें</a></div><div class="faq-list"><details open><summary>केंद्र कब खुला रहता है?</summary><p>हम सोमवार से शनिवार, सुबह 9:00 बजे से शाम 7:00 बजे तक उपलब्ध रहते हैं। आने से पहले कॉल करना सुविधाजनक रहेगा।</p></details><details><summary>सेवा के लिए कौन-से दस्तावेज़ लाने होंगे?</summary><p>दस्तावेज़ सेवा के अनुसार बदलते हैं। सामान्यतः आधार, जन आधार, मोबाइल नंबर और संबंधित मूल दस्तावेज़ साथ रखें।</p></details><details><summary>क्या आवेदन की स्थिति पता की जा सकती है?</summary><p>उपलब्ध आवेदन या रसीद संख्या के आधार पर स्थिति जाँचने में सहायता की जा सकती है।</p></details><details><summary>क्या ऑनलाइन भुगतान सुरक्षित है?</summary><p>भुगतान केवल अपनी पुष्टि के बाद करें और OTP, PIN या पासवर्ड किसी के साथ साझा न करें।</p></details></div></div></section>

    <section class="contact" id="contact"><div class="container contact-grid"><div class="contact-copy"><span class="eyebrow">संपर्क करें</span><h2>हम आपकी सेवा के लिए तैयार हैं।</h2><p>काम या जरूरी दस्तावेज़ों की जानकारी के लिए कॉल करें, ईमेल भेजें या केंद्र का रास्ता देखें।</p></div><div class="contact-details"><a class="contact-detail" href="tel:+917231005148"><span class="contact-icon">☎</span><span><small>कॉल करें</small><b>+91 72310 05148</b></span></a><a class="contact-detail" href="mailto:pdbarupal@gmail.com"><span class="contact-icon">✉</span><span><small>ईमेल</small><b>pdbarupal@gmail.com</b></span></a><a class="contact-detail" href="https://www.google.com/maps/search/?api=1&query=Udrasar%2C+Sri+Dungargarh%2C+Bikaner%2C+Rajasthan+331801" target="_blank" rel="noopener noreferrer"><span class="contact-icon">⌖</span><span><small>पता / दिशा</small><b>उदरासर, श्री डूँगरगढ़, बीकानेर, राजस्थान 331801</b></span></a></div></div></section>
  </main>

  <footer><div class="container"><a class="brand" href="#home"><span class="brand-mark"><span>JB</span></span><span class="brand-text"><strong>JAI BHEEM</strong><small>E-MITRA CENTER • UDRASAR</small></span></a><p>सरकारी और डिजिटल सेवाओं का भरोसेमंद केंद्र</p><small>© <span id="year"></span> Jai Bheem E-Mitra Center</small></div></footer>
  <a class="whatsapp" href="https://wa.me/917231005148" target="_blank" rel="noopener noreferrer" aria-label="WhatsApp पर संपर्क करें">◉</a>

  <div class="modal" id="serviceModal" aria-hidden="true"><div class="dialog" role="dialog" aria-modal="true" aria-labelledby="serviceTitle"><button class="close" data-close="serviceModal" aria-label="बंद करें">×</button><h2 id="serviceTitle">सेवा के लिए रिक्वेस्ट</h2><p>अपनी जानकारी भरें। यह रिक्वेस्ट आपके ब्राउज़र में सुरक्षित रहेगी और आपको कॉल करके सेवा पूरी करनी होगी।</p><form class="form-grid" id="serviceForm"><label>आपका नाम<input required name="name" autocomplete="name" placeholder="अपना नाम लिखें"></label><label>मोबाइल नंबर<input required name="phone" inputmode="tel" pattern="[0-9+ -]{10,16}" placeholder="10 अंकों का मोबाइल नंबर"></label><label>चुनी गई सेवा<select id="selectedService" name="service" required></select></label><label>संदेश / जानकारी<textarea name="note" placeholder="कोई खास जानकारी या प्रश्न"></textarea></label><button class="button button-primary" type="submit">रिक्वेस्ट सेव करें</button></form></div></div>
  <div class="modal" id="paymentModal" aria-hidden="true"><div class="dialog" role="dialog" aria-modal="true" aria-labelledby="paymentTitle"><button class="close" data-close="paymentModal" aria-label="बंद करें">×</button><h2 id="paymentTitle">प्रिंट भुगतान विवरण</h2><p>रिक्वेस्ट की पुष्टि के बाद ही भुगतान करें। भुगतान के बाद ट्रांज़ैक्शन रेफरेंस संभालकर रखें।</p><div class="payment-card"><div class="qr" aria-label="सजावटी UPI भुगतान पैटर्न" id="qrPattern"></div><div><small>UPI भुगतान के लिए ID</small><b>prabhu-dayal01@ptyes</b><a class="upi-link" id="upiLink" href="upi://pay?pa=prabhu-dayal01@ptyes&pn=Jai%20Bheem%20E-Mitra%20Center" target="_blank">UPI ऐप खोलें ↗</a></div></div><form class="form-grid" id="paymentForm"><label>ट्रांज़ैक्शन रेफरेंस (वैकल्पिक)<input name="transaction" placeholder="जैसे UPI Ref. नंबर"></label><button class="button button-primary" type="submit">भुगतान की सूचना सेव करें</button></form><p class="notice">यह वेबसाइट सीधे पैसे प्राप्त नहीं करती। UPI भुगतान की पुष्टि केंद्र से अवश्य करें।</p></div></div>
  <div class="toast" id="toast" role="status" aria-live="polite"></div>

  <script>
    (() => {
      const services = ['ई-मित्र सेवाएँ','आधार सहायता','पैन कार्ड','प्रमाण पत्र','भर्ती व परीक्षा','बिल भुगतान','प्रिंट, स्कैन व कॉपी','ड्राइविंग लाइसेंस','जन आधार व राशन','फोटो व ID कार्ड','व्यापार पंजीकरण','डिज़ाइन सेवाएँ'];
      const getEl = selector => document.querySelector(selector);
      const getAllEl = selector => Array.from(document.querySelectorAll(selector));
      const toast = getEl('#toast');
      let toastTimer;
      function showToast(message) {
        toast.textContent = message;
        toast.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => toast.classList.remove('show'), 3600);
      }
      function openModal(id) {
        const modal = document.getElementById(id);
        modal.classList.add('show'); modal.setAttribute('aria-hidden', 'false'); document.body.classList.add('modal-open');
        const firstInput = modal.querySelector('input, select, textarea'); if (firstInput) setTimeout(() => firstInput.focus(), 100);
      }
      function closeModal(id) {
        const modal = document.getElementById(id);
        modal.classList.remove('show'); modal.setAttribute('aria-hidden', 'true');
        if (!document.querySelector('.modal.show')) document.body.classList.remove('modal-open');
      }

      getEl('#year').textContent = new Date().getFullYear();
      const menuButton = getEl('#menuButton'), siteNav = getEl('#siteNav');
      menuButton.addEventListener('click', () => {
        const open = siteNav.classList.toggle('open');
        menuButton.setAttribute('aria-expanded', open); menuButton.textContent = open ? '×' : '☰';
      });
      getAllEl('#siteNav a').forEach(link => link.addEventListener('click', () => { siteNav.classList.remove('open'); menuButton.textContent = '☰'; menuButton.setAttribute('aria-expanded', 'false'); }));

      const selectedService = getEl('#selectedService');
      services.forEach(service => { const option = document.createElement('option'); option.value = service; option.textContent = service; selectedService.append(option); });
      getAllEl('.service-card button').forEach(button => button.addEventListener('click', () => { selectedService.value = button.dataset.serviceName; openModal('serviceModal'); }));
      getAllEl('.quick-item[href="#services"]').forEach(link => link.addEventListener('click', () => setTimeout(() => getEl('#serviceSearch').focus(), 600)));

      getEl('#serviceSearch').addEventListener('input', event => {
        const term = event.target.value.trim().toLowerCase(); let count = 0;
        getAllEl('.service-card').forEach(card => { const visible = card.dataset.service.toLowerCase().includes(term); card.style.display = visible ? '' : 'none'; if (visible) count++; });
        getEl('#resultCount').textContent = term ? (count + ' सेवा' + (count === 1 ? '' : 'एँ') + ' मिलीं') : '12 सेवाएँ उपलब्ध हैं';
        getEl('#emptyServices').style.display = count ? 'none' : 'block';
      });

      getAllEl('.close').forEach(button => button.addEventListener('click', () => closeModal(button.dataset.close)));
      getAllEl('.modal').forEach(modal => modal.addEventListener('click', event => { if (event.target === modal) closeModal(modal.id); }));
      document.addEventListener('keydown', event => { if (event.key === 'Escape') getAllEl('.modal.show').forEach(modal => closeModal(modal.id)); });

      getEl('#serviceForm').addEventListener('submit', event => {
        event.preventDefault(); const form = new FormData(event.currentTarget); const requests = JSON.parse(localStorage.getItem('jb-emitra-requests') || '[]');
        requests.push({ name: form.get('name'), phone: form.get('phone'), service: form.get('service'), note: form.get('note'), createdAt: new Date().toISOString() });
        localStorage.setItem('jb-emitra-requests', JSON.stringify(requests)); event.currentTarget.reset(); closeModal('serviceModal');
        showToast('आपकी रिक्वेस्ट सेव हो गई। कृपया केंद्र से कॉल पर पुष्टि करें।');
      });

      const fileInput = getEl('#fileInput'), fileName = getEl('#fileName'), imagePreview = getEl('#imagePreview'), placeholder = getEl('#placeholder'), pdfPreview = getEl('#pdfPreview'), pdfName = getEl('#pdfName'), previewStatus = getEl('#previewStatus');
      let printFile = null, printFileUrl = '';
      fileInput.addEventListener('change', event => {
        const file = event.target.files[0]; if (!file) return;
        if (file.size > 10 * 1024 * 1024) { showToast('कृपया 10 MB से छोटी फाइल चुनें।'); fileInput.value = ''; return; }
        if (printFileUrl) URL.revokeObjectURL(printFileUrl); printFile = file; fileName.textContent = file.name; previewStatus.textContent = 'तैयार';
        imagePreview.style.display = 'none'; pdfPreview.style.display = 'none'; placeholder.style.display = 'none';
        if (file.type === 'application/pdf') { pdfPreview.style.display = 'block'; pdfName.textContent = file.name; }
        else if (file.type.startsWith('image/')) { printFileUrl = URL.createObjectURL(file); imagePreview.src = printFileUrl; imagePreview.style.display = 'block'; }
        else { placeholder.style.display = 'block'; placeholder.textContent = 'यह फाइल प्रीव्यू के लिए समर्थित नहीं है।'; }
      });
      const pages = getEl('#pages'), copies = getEl('#copies'), printMode = getEl('#printMode');
      function calculatePrice() { const pageCount = Math.max(1, Math.min(100, Number(pages.value) || 1)); const copyCount = Math.max(1, Math.min(20, Number(copies.value) || 1)); pages.value = pageCount; copies.value = copyCount; const perPage = printMode.value === 'color' ? 10 : 3; getEl('#price').textContent = '₹' + (pageCount * copyCount * perPage); getEl('#priceText').textContent = pageCount + ' पेज × ' + copyCount + ' कॉपी'; }
      [pages, copies, printMode].forEach(input => input.addEventListener('input', calculatePrice)); calculatePrice();
      getEl('#openPayment').addEventListener('click', () => openModal('paymentModal'));
      getEl('#paymentForm').addEventListener('submit', event => { event.preventDefault(); const ref = new FormData(event.currentTarget).get('transaction'); localStorage.setItem('jb-emitra-payment-note', JSON.stringify({ reference: ref, createdAt: new Date().toISOString() })); closeModal('paymentModal'); showToast('भुगतान सूचना सेव हो गई। केंद्र से पुष्टि करें।'); });
      getEl('#requestPrint').addEventListener('click', () => {
        if (!printFile) { showToast('पहले प्रिंट के लिए फाइल चुनें।'); fileInput.focus(); return; }
        const details = { fileName: printFile.name, pages: pages.value, copies: copies.value, mode: printMode.value, size: getEl('#paperSize').value, createdAt: new Date().toISOString() };
        const requests = JSON.parse(localStorage.getItem('jb-emitra-print-requests') || '[]'); requests.push(details); localStorage.setItem('jb-emitra-print-requests', JSON.stringify(requests));
        if (printFile.type === 'application/pdf') { const url = URL.createObjectURL(printFile); window.open(url, '_blank', 'noopener'); showToast('PDF नए टैब में खुल गई है। वहाँ से प्रिंट चुनें और केंद्र से पुष्टि करें।'); }
        else { window.print(); showToast('प्रिंट प्रीव्यू खुल रहा है। अंतिम प्रिंट से पहले केंद्र की पुष्टि करें।'); }
      });

      const qrPattern = getEl('#qrPattern');
      const qrBits = '1111111010010011010101011011101010010111001101010101011010010011011111111011010110100101101110101010010101111101101010101011010111010101010110100101101111111';
      for (let i = 0; i < 81; i++) { const cell = document.createElement('span'); if (qrBits[i % qrBits.length] === '1') cell.className = 'fill'; if ([0, 6, 54].includes(i)) cell.classList.add('finder'); qrPattern.append(cell); }
    })();
  </script>
</body>
</html>
    """

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = true
                    displayZoomControls = false
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString() ?: return false
                        if (url.startsWith("tel:") ||
                            url.startsWith("mailto:") ||
                            url.startsWith("upi:") ||
                            url.contains("maps") ||
                            url.contains("wa.me")
                        ) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Ignore
                            }
                            return true
                        }
                        return false
                    }
                }
                loadDataWithBaseURL("https://jaybheem-emitra.rajasthan.gov.in", htmlContent, "text/html", "utf-8", null)
            }
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("web_portal_webview")
    )
}
