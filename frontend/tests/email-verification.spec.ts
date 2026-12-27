import { test, expect } from "@playwright/test";
test("email delivery, confirmation, login and replay protection", async ({
  page,
  request,
}) => {
  test.skip(
    process.env.EMAIL_VERIFICATION_E2E !== "true",
    "Requires the local SMTP capture stack",
  );
  const email = `verified-${Date.now()}@example.com`;
  const password = "EmailTest123!";
  await page.goto("/register");
  await page.getByLabel("Full name").fill("Verified Student");
  await page.getByLabel("Email", { exact: true }).fill(email);
  await page.getByLabel("Phone").fill("0000000000");
  await page.getByLabel("College").fill("Test Campus");
  await page.getByLabel("Password").fill(password);
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page).toHaveURL(/verify-email/);
  expect(
    await page.evaluate(() => localStorage.getItem("campus-marketplace-token")),
  ).toBeNull();
  const login = await request.post("/api/auth/login", {
    data: { email, password },
  });
  expect(login.status()).toBe(403);
  const inboxURL = process.env.MAILPIT_URL || "http://127.0.0.1:8025";
  const messages = await (
    await request.get(inboxURL + "/api/v1/messages")
  ).json();
  const entry = messages.messages.find(
    (message: { To: { Address: string }[] }) =>
      message.To.some((to) => to.Address === email),
  );
  expect(entry).toBeTruthy();
  const message = await (
    await request.get(`${inboxURL}/api/v1/message/${entry.ID}`)
  ).json();
  const url = message.Text.match(
    /https?:[^\s]+verify-email#token=[a-f0-9]{64}/,
  )?.[0];
  expect(url).toBeTruthy();
  await page.goto(url);
  await page.getByRole("button", { name: "Confirm email address" }).click();
  await expect(page.getByRole("status")).toContainText("Email verified.");
  expect(page.url()).not.toContain("#");
  await page.getByRole("link", { name: "Return to sign in" }).click();
  await page.getByLabel("Email", { exact: true }).fill(email);
  await page.getByLabel("Password").fill(password);
  await page.getByRole("button", { name: "Login", exact: true }).click();
  await expect(page).toHaveURL(/browse/);
  const token = url.split("#token=")[1];
  const replay = await request.post("/api/auth/verify-email", {
    data: { token },
  });
  expect(replay.status()).toBe(400);
});
