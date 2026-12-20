"""PlayNow end-to-end test in a real browser (Playwright + Chrome).

It uses the application running locally with the sample data:
    pip install playwright && python -m playwright install chromium
    BASE_URL=http://localhost:8082 python tests/e2e_browser_test.py

Checks: home figures, login with token, live bids between two browsers
(Server-Sent Events), product publication with photo upload, admin audit
with the user who made each change, and closing the session.
"""
import os
import re
import struct
import sys
import tempfile
import zlib

from playwright.sync_api import expect, sync_playwright

BASE = os.environ.get("BASE_URL", "http://localhost:8082")
APP = f"{BASE}/app"
PASSWORD = "123456"  # password of the sample accounts (sample data only)
results = []


def check(name, condition):
    results.append((name, bool(condition)))
    print(("PASS " if condition else "FAIL ") + name)


def tiny_png(path):
    """Writes a valid 8x8 orange PNG to test the photo upload."""
    raw = b"".join(b"\x00" + b"\xf0\x8a\x24" * 8 for _ in range(8))
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 8, 8, 8, 2, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


def login(page, email):
    page.goto(f"{APP}/login")
    page.get_by_label("Correo electrónico").fill(email)
    page.get_by_label("Contraseña").fill(PASSWORD)
    page.get_by_role("button", name="Entrar").click()
    page.wait_for_url(re.compile(r".*/(dashboard|admin)$"), timeout=20000)


def run():
    with sync_playwright() as p:
        browser = p.chromium.launch(executable_path=os.environ.get("CHROME", "/usr/bin/google-chrome"), headless=True)
        bidder = browser.new_context(viewport={"width": 1280, "height": 900}).new_page()
        watcher = browser.new_context(viewport={"width": 1280, "height": 900}).new_page()
        errors = []
        bidder.on("pageerror", lambda e: errors.append(str(e)))

        # Home with the public figures (/api/stats)
        bidder.goto(f"{APP}/")
        expect(bidder.get_by_text("subastas activas", exact=True)).to_be_visible(timeout=30000)
        check("home shows the figures", bidder.locator(".stats strong").first.inner_text().strip() != "")

        # Login: the token is saved, not the password
        login(bidder, "camila.vargas@correo.com")
        stored = bidder.evaluate("localStorage.getItem('playnow_session')") or ""
        check("session keeps a signed token", stored.count(".") >= 2 and PASSWORD not in stored)

        # An active auction where Camila is neither the seller nor the highest bidder
        auctions = bidder.request.get(f"{BASE}/api/auctions?status=active").json()
        bids = bidder.request.get(f"{BASE}/api/bids").json()
        target = None
        for a in auctions:
            last = [b for b in bids if b["auctionId"] == a["auctionId"]]
            top = max(last, key=lambda b: float(b["amount"]))["user"]["userId"] if last else None
            if a["product"]["seller"]["userId"] != 3 and top != 3:
                target = a
                break
        check("found an auction to bid on", target is not None)
        url = f"{APP}/auctions/{target['auctionId']}"

        # The second browser (visitor) watches the same auction
        watcher.goto(url)
        expect(watcher.get_by_text("Pujas en vivo")).to_be_visible(timeout=20000)
        before = watcher.locator(".price-large").inner_text()

        bidder.goto(url)
        bidder.get_by_role("button", name=re.compile("pujar", re.I)).click()
        expect(bidder.get_by_text(re.compile("registrada"))).to_be_visible(timeout=15000)
        check("bid accepted", True)

        # Live update: the visitor sees the new price without reloading
        expect(watcher.locator(".price-large")).not_to_have_text(before, timeout=10000)
        check("other browser updated live (SSE)", True)

        # Publish a product with a photo
        png = os.path.join(tempfile.mkdtemp(), "foto.png")
        tiny_png(png)
        bidder.goto(f"{APP}/publish")
        bidder.get_by_label("Nombre del producto").fill("Lámpara de escritorio prueba e2e")
        bidder.get_by_label("Descripción").fill("Lámpara LED con brazo flexible, prueba automática.")
        bidder.get_by_label("Precio inicial (COP)").fill("85000")
        bidder.get_by_label("Categoría").select_option("home")
        bidder.get_by_label("Foto del producto (opcional)").set_input_files(png)
        expect(bidder.locator(".image-preview img")).to_be_visible()
        bidder.get_by_role("button", name="Publicar producto").click()
        bidder.wait_for_url(re.compile(r".*/create-auction$"), timeout=15000)
        products = bidder.request.get(f"{BASE}/api/products?search=prueba e2e").json()
        image_url = products[0]["imageUrl"] if products else ""
        check("product saved with uploaded photo", image_url.startswith("/api/products/"))
        image = bidder.request.get(BASE + image_url)
        check("photo served as PNG", image.ok and image.headers.get("content-type") == "image/png")

        # Administrator: audit shows who made the bid
        bidder.get_by_role("button", name="Cerrar sesión").click()
        login(bidder, "laura.mendoza@correo.com")
        bidder.get_by_role("tab", name="Auditoría").click()
        expect(bidder.get_by_role("columnheader", name="Usuario")).to_be_visible(timeout=15000)
        check("audit shows who made the change", bidder.get_by_role("cell", name="Camila Vargas").count() > 0)
        check("audit shows the total count", bidder.get_by_text(re.compile(r"\d+ de \d+ cambios")).count() == 1)
        bidder.screenshot(path="/tmp/e2e_admin_audit.png", full_page=True)

        # Logout removes the session
        bidder.get_by_role("button", name="Cerrar sesión").click()
        bidder.wait_for_timeout(800)
        check("logout removes the session", bidder.evaluate("localStorage.getItem('playnow_session')") is None)
        check("no JavaScript errors", not errors)
        browser.close()


if __name__ == "__main__":
    run()
    failed = [n for n, ok in results if not ok]
    print(f"\nPassed: {len(results) - len(failed)}  Failed: {len(failed)}")
    sys.exit(1 if failed else 0)
