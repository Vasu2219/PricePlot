package com.example.price_plot

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebViewDatabase
import com.example.price_plot.data.model.PlatformPrice
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import kotlin.coroutines.resume

/**
 * Off-screen WebView scraper for flash.co.
 *
 * ────────────────────────────────────────────────────────────────────────────
 * CONFIRMED FLOW (from browser recordings 2026-03-07):
 *
 *  1. Load https://flash.co/home
 *  2. React mounts (~2 s)
 *  3. Click the hero section  →  opens the URL-comparison panel (div[2] under main)
 *     Selector: div.bg-v2-hero-gradient > div.flex-col > div > div > div
 *  4. Wait ~1.5 s for the panel to animate open
 *  5. Inject product URL into the panel's input
 *     XPath: /html/body/div[2]/main/div/div[2]/div/div[1]/div[2]/input
 *     (this is DIFFERENT from the AI-chat input which submits to /search)
 *  6. Fire focus/input/change + Enter events
 *  7. flash.co fetches + processes the URL → SPA navigates to product details page
 *  8. Poll for [data-testid="product-details-compare-button"]
 *  9. Click it → "View all N stores" expands the price table
 * 10. Poll for store price cards + extract them
 *
 * NOTE: Without step 3 (hero click), Enter on the visible input submits to AI
 *       chat (/search) not the product comparison service — this was the root
 *       cause of all previous failures where href stayed at /search forever.
 * ────────────────────────────────────────────────────────────────────────────
 */
object FlashScraper {

    private const val POLL_INTERVAL_MS    = 2_000L  // poll cadence
    private const val MAX_POLLS           = 45       // up to 90 s of polling
    private const val TIMEOUT_MS          = 120_000L // hard ceiling — flash can be slow
    private const val AFTER_COMPARE_DELAY = 5_000L   // wait after compare-button click for cards
    private const val HERO_CLICK_DELAY    = 2_000L   // after page load before clicking hero
    private const val PANEL_OPEN_DELAY    = 1_500L   // after hero click, before URL inject
    private const val FIRST_POLL_DELAY    = 6_000L   // after URL inject, AI processing time
    // Only allow S4/S5 fallback if compare button never appeared after this many polls
    private const val S45_FALLBACK_POLLS  = 25

    // ─────────────────────────────────────────────────────────────────────────
    // JS_EXTRACT  — runs on every poll tick
    //
    // Phase A: if [data-testid="product-details-compare-button"] is visible and
    //          not yet clicked → click it, return strategy="compare-clicked".
    //
    // Phase B: extract store price cards with 5 strategies:
    //   S1  a.block.cursor-pointer.rounded-2xl      (spec anchor cards)
    //   S2  a.cursor-pointer.rounded-2xl            (relaxed anchor)
    //   S3  any <a> with ₹ and >=2 spans            (anchor fallback)
    //   S4  div/button/li with store-name + ₹       (non-anchor result cards)
    //   S5  raw body-text scan near store names      (last resort)
    // ─────────────────────────────────────────────────────────────────────────
    private val JS_EXTRACT = """
(function(){
  try {
    var results = [];
    var strategy = 'none';
    var href = window.location.href;
    var isProductDetails = href.indexOf('/product-details/') !== -1;
    var isSearchPage     = href.indexOf('/product-search/')  !== -1;

    // Phase A: click compare button if present and not yet clicked.
    // The "View all N stores" button appears on BOTH /product-details/ and /product-search/.
    // Must click it to expand the full store list.
    if ((isProductDetails || isSearchPage) && !window.__flashCompareClicked) {
      var cmpBtn = document.querySelector('[data-testid="product-details-compare-button"]')
                || document.querySelector('[data-testid*="compare"]');
      if (!cmpBtn) {
        var allBtns = Array.from(document.querySelectorAll('button,a,div[role="button"]'));
        cmpBtn = allBtns.find(function(b){
          return /view all \d+ store|compare price|see all price|all stores/i.test(b.textContent);
        }) || null;
      }
      if (cmpBtn) {
        window.__flashCompareClicked = true;
        cmpBtn.click();
        var bt0 = document.body ? document.body.textContent.trim().replace(/\s+/g,' ') : '';
        return JSON.stringify({
          stores:[], productImage:'', cardCount:0, strategy:'compare-clicked',
          diag:{ hasRupee:bt0.indexOf('\u20b9')!==-1, hasAmazon:bt0.indexOf('Amazon')!==-1,
                 hasFlipkart:bt0.indexOf('Flipkart')!==-1, allDivs:document.querySelectorAll('div').length,
                 compareClicked:true, href:href, title:document.title.substring(0,80),
                 bodyPreview:bt0.substring(0,500) }
        });
      }
    }

    // Phase B: extract store price cards

    function findPrice(el) {
      var kids = el.querySelectorAll('span,div,p,strong');
      for (var j=0; j<kids.length; j++) {
        var t = kids[j].childElementCount===0 ? kids[j].textContent : '';
        if (t.indexOf('\u20b9')!==-1 || t.indexOf('Rs')!==-1) return kids[j];
      }
      var own = el.childElementCount===0 ? el.textContent : '';
      if (own.indexOf('\u20b9')!==-1) return el;
      return null;
    }

    function findName(el) {
      return el.querySelector('span[class*="font-semibold"],span[class*="font-bold"],strong,h3,h4,[class*="store-name"],[class*="storeName"]');
    }

    function extractFromCards(cards) {
      var out = [];
      for (var i=0; i<cards.length; i++) {
        var card    = cards[i];
        var nameEl  = findName(card);
        var priceEl = findPrice(card);
        var storeName = nameEl ? nameEl.textContent.trim() : (card.getAttribute('aria-label')||'');
        // Fallback 1: img alt attribute (store logo usually has alt="Amazon" etc.)
        if (!storeName) {
          var logoImg = card.querySelector('img[alt]');
          if (logoImg) storeName = logoImg.getAttribute('alt').trim();
        }
        // Fallback 2: first leaf text node that looks like a store name (no ₹, short)
        if (!storeName) {
          var leaves = Array.from(card.querySelectorAll('span,p,div,a'));
          for (var k=0; k<leaves.length; k++) {
            var lt = leaves[k].childElementCount===0 ? leaves[k].textContent.trim() : '';
            if (lt.length>2 && lt.length<60 && lt.indexOf('\u20b9')===-1 && lt.indexOf('Rs ')===-1
                && lt.indexOf('%')===-1 && lt.indexOf('EMI')===-1) {
              storeName=lt; break;
            }
          }
        }
        var priceText = priceEl ? priceEl.textContent.trim() : '';
        // Fallback: scan card text for ₹ pattern if priceEl not found
        if (!priceText) {
          var pm = card.textContent.match(/\u20b9\s*([\d,]{3,8})/);
          if (pm) priceText = '\u20b9'+pm[1];
        }
        if (!storeName || !priceText) continue;
        var imgEl   = card.querySelector('img');
        var stockEl = card.querySelector('[style*="rgb(220"]') || card.querySelector('[class*="out-of-stock"],[class*="outOfStock"]');
        out.push({ storeName:storeName, price:priceText,
                   storeLogoUrl:imgEl?imgEl.src:'',
                   storeLink:card.href||card.getAttribute('href')||'',
                   stockStatus:stockEl?'Out of stock':'In stock', deliveryInfo:'' });
      }
      return out;
    }

    // S1 exact Tailwind combo
    var cards = document.querySelectorAll('a.block.cursor-pointer.rounded-2xl');
    if (cards.length>0) { strategy='S1:exact'; results=extractFromCards(cards); }

    // S2 relaxed anchor
    if (!results.length) {
      cards = document.querySelectorAll('a.cursor-pointer.rounded-2xl');
      if (cards.length>0) { strategy='S2:cursor+rounded'; results=extractFromCards(cards); }
    }

    // S3 any anchor with rupee + >=2 spans
    if (!results.length) {
      var c3 = Array.from(document.querySelectorAll('a')).filter(function(a){
        return a.textContent.indexOf('\u20b9')!==-1 && a.querySelectorAll('span').length>=2 && a.textContent.length<600;
      });
      if (c3.length>0) { strategy='S3:anchor-rupee'; results=extractFromCards(c3); }
    }

    // S4 div/button/li with store-keyword + rupee
    if (!results.length) {
      var keys = ['amazon','flipkart','croma','reliance','vijay','tatacliq','tata cliq',
                  'jiomart','snapdeal','cashify','poorvika','sangeetha','swiggy','bajaj'];
      var c4 = Array.from(document.querySelectorAll('div,button,li,article,section')).filter(function(el){
        if (el.textContent.indexOf('\u20b9')===-1) return false;
        var len=el.textContent.trim().length; if (len<5||len>800) return false;
        var low=el.textContent.toLowerCase();
        return keys.some(function(k){ return low.indexOf(k)!==-1; });
      });
      c4.sort(function(a,b){ return a.textContent.length-b.textContent.length; });
      if (c4.length>0) { strategy='S4:div-store+rupee'; results=extractFromCards(c4); }
    }

    // S5 raw body-text scan
    if (!results.length) {
      var names5 = ['Amazon','Flipkart','Croma','Reliance Digital','Vijay Sales','TataCliq',
                    'JioMart','Snapdeal','Cashify','Poorvika','Sangeetha'];
      var bt5 = document.body ? document.body.textContent : '';
      names5.forEach(function(s){
        var idx=bt5.indexOf(s); if (idx===-1) return;
        var near=bt5.substring(Math.max(0,idx-80),idx+200);
        var pm=near.match(/\u20b9\s*([\d,]{3,8})/);
        if (pm) { strategy='S5:body-scan'; results.push({storeName:s,price:'\u20b9'+pm[1],storeLogoUrl:'',storeLink:'',stockStatus:'In stock',deliveryInfo:''}); }
      });
    }

    var bt=document.body?document.body.textContent.trim().replace(/\s+/g,' '):'';
    var diag={
      s1:document.querySelectorAll('a.block.cursor-pointer.rounded-2xl').length,
      s2:document.querySelectorAll('a.cursor-pointer.rounded-2xl').length,
      allAnchors:document.querySelectorAll('a').length,
      allDivs:document.querySelectorAll('div').length,
      compareBtn:isProductDetails
                   ? (document.querySelector('[data-testid="product-details-compare-button"]')!==null
                      || document.querySelector('[data-testid*="compare"]')!==null)
                   : false,
      compareClicked:window.__flashCompareClicked===true,
      hasRupee:bt.indexOf('\u20b9')!==-1,
      hasAmazon:bt.indexOf('Amazon')!==-1,
      hasFlipkart:bt.indexOf('Flipkart')!==-1,
      href:href,
      title:document.title.substring(0,80),
      bodyPreview:bt.substring(0,500)
    };
    var pImg=document.querySelector('img.w-full.max-h-16.rounded-lg.object-contain')||document.querySelector('img[class*="max-h-16"]');
    return JSON.stringify({stores:results,productImage:pImg?pImg.src:'',cardCount:results.length,strategy:strategy,diag:diag});
  } catch(e) {
    return JSON.stringify({stores:[],productImage:'',cardCount:0,strategy:'error:'+e.message,error:e.message});
  }
})()
    """.trimIndent()

    // ─────────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────────

    @SuppressLint("SetJavaScriptEnabled")
    suspend fun search(context: Context, productUrl: String): Pair<List<PlatformPrice>, String?> =
        suspendCancellableCoroutine { cont ->
            val mainHandler = Handler(Looper.getMainLooper())

            mainHandler.post {
                var webView: WebView? = null
                var done = false
                var pollRunnable: Runnable? = null
                var pollCount = 0
                var lastStoreCount = 0        // track store count across polls
                var stablePolls   = 0         // consecutive polls with same count

                fun finish(prices: List<PlatformPrice>, image: String?) {
                    if (!done) {
                        done = true
                        pollRunnable?.let { mainHandler.removeCallbacks(it) }
                        webView?.destroy()
                        webView = null
                        if (!cont.isCompleted) cont.resume(Pair(prices, image))
                    }
                }

                val timeoutRunnable = Runnable {
                    android.util.Log.w("FlashScraper", "90 s timeout — giving up")
                    finish(emptyList(), null)
                }
                mainHandler.postDelayed(timeoutRunnable, TIMEOUT_MS)

                /**
                 * Self-rescheduling DOM poll.
                 * Handles compare-button click automatically and URL-change detection.
                 */
                fun startPolling(wv: WebView, delayMs: Long = POLL_INTERVAL_MS) {
                    pollCount = 0
                    var lastHref = ""
                    var compareWasClicked = false  // tracks whether compare button was ever clicked
                    val pr = object : Runnable {
                        override fun run() {
                            if (done) return
                            wv.evaluateJavascript(JS_EXTRACT) { rawResult ->
                                if (done) return@evaluateJavascript
                                val json   = unescapeJsString(rawResult ?: "")
                                val prices = parseStorePrices(json)
                                var strat       = "?"
                                var bodyPreview = ""
                                var href        = "?"
                                try {
                                    val root    = JSONObject(json)
                                    val diag    = root.optJSONObject("diag")
                                    strat       = root.optString("strategy", "?")
                                    href        = diag?.optString("href",          "?") ?: "?"
                                    val hasRup  = diag?.optBoolean("hasRupee",      false) ?: false
                                    val hasAmz  = diag?.optBoolean("hasAmazon",     false) ?: false
                                    val hasFkr  = diag?.optBoolean("hasFlipkart",   false) ?: false
                                    val cmpBtn  = diag?.optBoolean("compareBtn",    false) ?: false
                                    val cmpClk  = diag?.optBoolean("compareClicked",false) ?: false
                                    val divs    = diag?.optInt("allDivs",             0)    ?: 0
                                    val anchors = diag?.optInt("allAnchors",           0)    ?: 0
                                    bodyPreview = diag?.optString("bodyPreview", "") ?: ""
                                    if (cmpClk) compareWasClicked = true
                                    android.util.Log.d("FlashScraper",
                                        "Poll #${pollCount + 1}: strategy=$strat " +
                                        "stores=${prices.size} anchors=$anchors divs=$divs " +
                                        "cmpBtn=$cmpBtn cmpClicked=$compareWasClicked " +
                                        "\u20b9=$hasRup amz=$hasAmz fkr=$hasFkr href=$href")

                                    // Compare button was just clicked — wait for cards to expand
                                    if (strat == "compare-clicked") {
                                        compareWasClicked = true
                                        android.util.Log.d("FlashScraper",
                                            "Compare button clicked — waiting ${AFTER_COMPARE_DELAY}ms for cards")
                                        pollCount = 0
                                        mainHandler.postDelayed(this, AFTER_COMPARE_DELAY)
                                        return@evaluateJavascript
                                    }

                                    // PRIORITY: accept when store count has been stable for 2 polls
                                    // (flash.co loads stores progressively — waiting 2 polls ensures
                                    //  we capture all stores before the SPA navigates away).
                                    val stillLoading = bodyPreview.contains("Research Progress")
                                                    || bodyPreview.contains("AI is brewing")
                                                    || bodyPreview.contains("Flash AI is")
                                                    || bodyPreview.contains("Estimated time")
                                    if (prices.isNotEmpty()) {
                                        if (prices.size > lastStoreCount) {
                                            // Count grew — reset stability counter, keep waiting
                                            android.util.Log.d("FlashScraper",
                                                "Store count grew: $lastStoreCount → ${prices.size}, waiting for stable")
                                            lastStoreCount = prices.size
                                            stablePolls = 1
                                            pollCount++
                                            mainHandler.postDelayed(this, POLL_INTERVAL_MS)
                                            return@evaluateJavascript
                                        }
                                        stablePolls++
                                        if (stablePolls >= 2 || pollCount >= 8) {
                                            // Still confirming product? Keep polling — do NOT accept yet.
                                            if (stillLoading) {
                                                android.util.Log.d("FlashScraper",
                                                    "Stores stable (${prices.size}) but page still confirming product — waiting for load to finish")
                                                pollCount++
                                                mainHandler.postDelayed(this, POLL_INTERVAL_MS)
                                                return@evaluateJavascript
                                            }
                                            // Loading finished + store count stable → accept
                                            mainHandler.removeCallbacks(timeoutRunnable)
                                            android.util.Log.d("FlashScraper",
                                                "Got ${prices.size} stores from flash.co \u2713 ($strat, href=$href, stable=$stablePolls)")
                                            prices.forEach { p ->
                                                android.util.Log.d("FlashScraper",
                                                    "  Store: ${p.platform} = \u20b9${String.format("%.0f", p.price)} [${p.availability}]")
                                            }
                                            finish(prices, parseProductImage(json))
                                            return@evaluateJavascript
                                        } else {
                                            pollCount++
                                            mainHandler.postDelayed(this, POLL_INTERVAL_MS)
                                            return@evaluateJavascript
                                        }
                                    } else {
                                        // Reset stability on zero results
                                        lastStoreCount = 0
                                        stablePolls = 0
                                    }

                                    // No useful results yet — track SPA navigation and keep polling
                                    if (lastHref.isNotEmpty() && href != lastHref && !href.contains("/home")) {
                                        android.util.Log.d("FlashScraper",
                                            "SPA URL: $lastHref → $href, resetting polls")
                                        lastHref = href
                                        pollCount = 0
                                        lastStoreCount = 0
                                        stablePolls = 0
                                        mainHandler.postDelayed(this, 4_000L)
                                        return@evaluateJavascript
                                    }
                                    lastHref = href
                                } catch (_: Exception) { strat = "parse-error" }

                                when {
                                    pollCount >= MAX_POLLS - 1 -> {
                                        mainHandler.removeCallbacks(timeoutRunnable)
                                        android.util.Log.w("FlashScraper",
                                            "Max polls ($MAX_POLLS) reached — no results")
                                        finish(emptyList(), null)
                                    }
                                    else -> {
                                        pollCount++
                                        mainHandler.postDelayed(this, POLL_INTERVAL_MS)
                                    }
                                }
                            }
                        }
                    }
                    pollRunnable = pr
                    mainHandler.postDelayed(pr, delayMs)
                }

                try {
                    // ── Wipe all persistent state so flash.co sees a brand-new visitor ──
                    // Clears cookies, DOM storage, cache, form data, and HTTP auth.
                    // This prevents flash.co from counting repeated sessions and
                    // triggering its phone-number login wall.
                    val cm = CookieManager.getInstance()
                    cm.removeAllCookies(null)
                    cm.flush()
                    WebStorage.getInstance().deleteAllData()
                    WebViewDatabase.getInstance(context.applicationContext).apply {
                        clearFormData()
                        clearHttpAuthUsernamePassword()
                    }
                    WebView.clearClientCertPreferences(null)
                    // ── Create a fresh WebView with no backing data ───────────────────
                    val wv = WebView(context.applicationContext)
                    webView = wv
                    wv.clearCache(true)
                    wv.clearHistory()
                    wv.clearFormData()

                    wv.settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        // Randomise Chrome minor version slightly to vary the UA fingerprint
                        val minorBuild = (6000..9999).random()
                        userAgentString =
                            "Mozilla/5.0 (Linux; Android 13; Pixel 7) " +
                            "AppleWebKit/537.36 (KHTML, like Gecko) " +
                            "Chrome/124.0.$minorBuild.0 Mobile Safari/537.36"
                        // Disable saving of any form/password data inside WebView
                        saveFormData = false
                        @Suppress("DEPRECATION")
                        savePassword = false
                        cacheMode = WebSettings.LOAD_NO_CACHE
                    }

                    val query = productUrl
                    var searchInjected = false

                    wv.webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            if (done) return
                            pollRunnable?.let { mainHandler.removeCallbacks(it) }
                            android.util.Log.d("FlashScraper", "Page finished: $url")

                            val cleanUrl = url.trimEnd('/')
                            val isHome = cleanUrl == "https://flash.co"
                                      || cleanUrl == "https://www.flash.co"
                                      || cleanUrl == "https://flash.co/home"
                                      || cleanUrl == "https://www.flash.co/home"

                            if (isHome && !searchInjected) {
                                searchInjected = true   // set early to prevent double-inject

                                // STEP 1: wait for React to mount, then click the hero section
                                // The hero click OPENS the URL-comparison panel (div[2] under main).
                                // Without this click, Enter submits to AI-chat (/search) — not product.
                                mainHandler.postDelayed({
                                    if (!done) {
                                        view.evaluateJavascript(buildHeroClickJs()) { heroRes ->
                                            android.util.Log.d("FlashScraper", "Hero click: $heroRes")

                                            // STEP 2: wait for the panel to animate open, then inject URL
                                            mainHandler.postDelayed({
                                                if (!done) {
                                                    val esc = query
                                                        .replace("\\", "\\\\")
                                                        .replace("'", "\\'")
                                                    view.evaluateJavascript(buildSearchInjectJs(esc)) { res ->
                                                        android.util.Log.d("FlashScraper", "Search inject: $res")
                                                        // STEP 3: wait for AI to process + product page to render
                                                        if (!done) startPolling(view, FIRST_POLL_DELAY)
                                                    }
                                                }
                                            }, PANEL_OPEN_DELAY)
                                        }
                                    }
                                }, HERO_CLICK_DELAY)

                            } else {
                                // Non-home page finished (e.g. after redirect) — start polling
                                startPolling(view)
                            }
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: WebResourceError
                        ) {
                            if (request.isForMainFrame && !done) {
                                mainHandler.removeCallbacks(timeoutRunnable)
                                android.util.Log.w("FlashScraper", "Page load error — skipping")
                                finish(emptyList(), null)
                            }
                        }
                    }

                    wv.loadUrl("https://flash.co/home")
                    android.util.Log.d("FlashScraper",
                        "Loading flash.co/home, will inject URL: $query")

                    cont.invokeOnCancellation {
                        mainHandler.post {
                            mainHandler.removeCallbacks(timeoutRunnable)
                            finish(emptyList(), null)
                        }
                    }
                } catch (e: Exception) {
                    mainHandler.removeCallbacks(timeoutRunnable)
                    android.util.Log.e("FlashScraper", "WebView setup failed: ${e.message}")
                    finish(emptyList(), null)
                }
            }
        }

    // ─────────────────────────────────────────────────────────────────────────
    // JS helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Step 1: Click the hero section to open the URL-comparison panel.
     * Selector confirmed from browser recording: div.bg-v2-hero-gradient > div.flex-col > div > div > div
     */
    private fun buildHeroClickJs() = """
(function(){
  var el = document.querySelector('div.bg-v2-hero-gradient > div.flex-col > div > div > div');
  if (!el) el = document.querySelector('div.bg-v2-hero-gradient div div div div div');
  if (!el) el = document.querySelector('div.bg-v2-hero-gradient');
  if (!el) {
    return JSON.stringify({status:'hero-not-found',
      divCount: document.querySelectorAll('div').length,
      body: document.body ? document.body.textContent.trim().substring(0,200) : 'empty'});
  }
  el.click();
  return JSON.stringify({status:'hero-clicked', tag:el.tagName, cls:el.className.substring(0,80)});
})()
    """.trimIndent()

    /**
     * Step 2: Inject the product URL into the panel input that appeared after hero click.
     *
     * Recording XPath: /html/body/div[2]/main/div/div[2]/div/div[1]/div[2]/input
     * This is the URL-comparison input — DIFFERENT from the AI-chat input that's always
     * visible and submits to /search.
     * We try XPath first (most specific), then CSS fallbacks.
     */
    private fun buildSearchInjectJs(escapedUrl: String) = """
(function(){
  // 1. Try the exact XPath from the browser recording (most reliable)
  var inp = null;
  try {
    var xr = document.evaluate(
      '/html/body/div[2]/main/div/div[2]/div/div[1]/div[2]/input',
      document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null
    );
    inp = xr.singleNodeValue;
  } catch(e) {}

  // 2. CSS fallbacks for the panel that opened after hero click
  if (!inp) inp = document.querySelector('main > div > div:nth-of-type(2) input[type="url"]');
  if (!inp) inp = document.querySelector('main > div > div:nth-of-type(2) input[type="text"]');
  if (!inp) inp = document.querySelector('main > div > div:nth-of-type(2) input');

  // 3. Generic fallbacks (avoid the AI-chat input if possible)
  if (!inp) inp = document.querySelector('input[type="url"]');
  if (!inp) inp = document.querySelector('input[placeholder*="link"]');
  if (!inp) inp = document.querySelector('input[placeholder*="URL"]');
  if (!inp) inp = document.querySelector('input[placeholder*="url"]');
  if (!inp) inp = document.querySelector('input[type="text"]');
  if (!inp) inp = document.querySelector('input');

  if (!inp) {
    var all = Array.from(document.querySelectorAll('input'))
              .map(function(i){ return i.type+':'+i.placeholder; }).join('|');
    return JSON.stringify({status:'no-input', inputList:all.substring(0,400)});
  }

  // Fill value via React's native setter so onChange fires
  var desc = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value');
  if (desc && desc.set) { desc.set.call(inp, '$escapedUrl'); }
  else { inp.value = '$escapedUrl'; }

  inp.focus();
  ['focus','input','change'].forEach(function(e){ inp.dispatchEvent(new Event(e,{bubbles:true})); });

  var kbOpts = {key:'Enter', keyCode:13, which:13, bubbles:true, cancelable:true};
  ['keydown','keypress'].forEach(function(e){ inp.dispatchEvent(new KeyboardEvent(e, kbOpts)); });
  inp.dispatchEvent(new KeyboardEvent('keyup', {key:'Enter', keyCode:13, bubbles:true}));

  var form = inp.closest('form');
  if (form) form.dispatchEvent(new Event('submit',{bubbles:true,cancelable:true}));

  var btn = document.querySelector('button[type="submit"]')
         || document.querySelector('form button')
         || document.querySelector('button[aria-label*="earch"]');
  if (btn) btn.click();

  return JSON.stringify({
    status:'injected',
    inputType: inp.type,
    placeholder: inp.placeholder,
    value: inp.value.substring(0,60),
    path: (inp.closest('[class]') ? inp.closest('[class]').className.substring(0,60) : 'root')
  });
})()
    """.trimIndent()

    // ─────────────────────────────────────────────────────────────────────────
    // Data helpers
    // ─────────────────────────────────────────────────────────────────────────

    private fun unescapeJsString(raw: String): String {
        var s = raw.trim()
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\/",  "/")
                .replace("\\n",  "")
                .replace("\\r",  "")
        }
        return s
    }

    private fun parseStorePrices(json: String): List<PlatformPrice> {
        if (json.isBlank()) return emptyList()
        return try {
            val root   = JSONObject(json)
            val stores = root.optJSONArray("stores") ?: return emptyList()
            val list   = mutableListOf<PlatformPrice>()
            for (i in 0 until stores.length()) {
                val item  = stores.getJSONObject(i)
                val name  = item.optString("storeName").trim()
                val price = parseRupeePrice(item.optString("price"))
                val link  = item.optString("storeLink")
                val stock = item.optString("stockStatus", "In stock")
                if (price >= 10.0 && name.isNotBlank()) {
                    list += PlatformPrice(
                        platform     = normalizePlatform(name),
                        price        = price,
                        currency     = "INR",
                        availability = stock,
                        link         = link
                    )
                }
            }
            list
        } catch (e: Exception) {
            android.util.Log.e("FlashScraper", "JSON parse error: ${e.message}")
            emptyList()
        }
    }

    private fun parseProductImage(json: String): String? {
        if (json.isBlank()) return null
        return try {
            JSONObject(json).optString("productImage").takeIf { it.isNotBlank() }
        } catch (_: Exception) { null }
    }

    private fun parseRupeePrice(raw: String): Double {
        val digits = raw.replace(Regex("[^0-9]"), "")
        return digits.toDoubleOrNull() ?: 0.0
    }

    private fun normalizePlatform(raw: String): String = when {
        raw.contains("amazon",    ignoreCase = true) -> "Amazon"
        raw.contains("flipkart",  ignoreCase = true) -> "Flipkart"
        raw.contains("reliance",  ignoreCase = true) -> "Reliance Digital"
        raw.contains("jiomart",   ignoreCase = true) -> "Jiomart"
        raw.contains("croma",     ignoreCase = true) -> "Croma"
        raw.contains("vijay",     ignoreCase = true) -> "Vijay Sales"
        raw.contains("tata cliq", ignoreCase = true) -> "TataCliq"
        raw.contains("tatacliq",  ignoreCase = true) -> "TataCliq"
        raw.contains("snapdeal",  ignoreCase = true) -> "Snapdeal"
        raw.contains("poorvika",  ignoreCase = true) -> "Poorvika"
        raw.contains("sangeetha", ignoreCase = true) -> "Sangeetha"
        raw.contains("cashify",   ignoreCase = true) -> "Cashify"
        raw.contains("paytm",     ignoreCase = true) -> "PaytmMall"
        raw.contains("swiggy",    ignoreCase = true) -> "Swiggy"
        raw.contains("bajaj",     ignoreCase = true) -> "Bajaj Markets"
        raw.contains("vle",       ignoreCase = true) -> "Vle Bazaar"
        raw.contains("addme",     ignoreCase = true) -> "Addmecart"
        else -> raw.trim()
    }
}
