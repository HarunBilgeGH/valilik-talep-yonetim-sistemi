const { chromium } = require("playwright");
const assert = require("node:assert/strict");
async function test() {
  const browser = await chromium.launch(
    process.env.EDGE_PATH ? { executablePath: process.env.EDGE_PATH } : {},
  );
  try {
    const page = await browser.newPage({
      viewport: { width: 375, height: 812 },
    });
    page.setDefaultTimeout(6000);
    page.on("pageerror", console.error);
    const url = "http://127.0.0.1:18081";
    await page.goto(url);
    const click = (text) =>
      page.getByText(text, { exact: true }).first().click();
    const fill = (name, value) =>
      page.locator('[name="' + name + '"]').fill(value);
    async function login(username) {
      await fill("username", username);
      await fill("password", "1234");
      await click("Giriş yap");
      await page.getByText("Talep merkezi").waitFor();
    }
    async function logout() {
      assert(
        await page.evaluate(
          () => document.documentElement.scrollWidth <= innerWidth,
        ),
      );
      await click("Çıkış");
      await page.getByText("Giriş yap").waitFor();
    }
    const ticket = () =>
      page.locator("summary").filter({ hasText: "Yazıcı testi" });
    await login("personel");
    const forbidden = await page.request.post(url + "/api/units", {
      headers: { "X-Talep": "web" },
      data: { name: "Deneme", active: true },
    });
    assert.equal(forbidden.status(), 403);
    await click("Yeni talep oluştur");
    await fill("title", "Yazıcı testi");
    await fill("description", "Çıktı alınamıyor");
    await click("Talep oluştur");
    await ticket().waitFor();
    await logout();
    assert.equal(
      (await page.request.get(url + "/api/dashboard")).status(),
      401,
    );
    await login("yonetici");
    await ticket().click();
    await click("Onayla");
    await ticket().filter({ hasText: "Onaylandı" }).waitFor();
    await page.locator("[name=technician]").selectOption({ index: 1 });
    await click("Ata");
    await ticket().filter({ hasText: "Atandı" }).waitFor();
    await logout();
    await login("teknisyen");
    await ticket().click();
    await click("İşleme al");
    await fill("comment", "Bakım yapıldı");
    await click("Yorum ekle");
    await page.getByText(/Bakım yapıldı/).waitFor();
    await click("Tamamla");
    await ticket().filter({ hasText: "Tamamlandı" }).waitFor();
    await logout();
    await login("admin");
    await click("Kullanıcı ve birim yönetimi");
    await page.locator("[name=departmentId]").waitFor();
    await page.getByLabel("Ara", { exact: true }).fill("olmayan");
    await page.getByText("Görüntülenecek talep yok.").waitFor();
    await click("Temizle");
    await ticket().waitFor();
    await logout();
    console.log("PASS web workflow");
  } finally {
    await browser.close();
  }
}
test().catch((e) => {
  console.error(e);
  process.exitCode = 1;
});
