import { test, expect } from "@playwright/test";
const password = "BrowserTest123!";
const unique = () => `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
test("seller and buyer complete the marketplace workflow", async ({
  page,
  browser,
}) => {
  const email = `seller-${unique()}@example.com`;
  await page.goto("/register");
  await page.getByLabel("Full name").fill("Browser Seller");
  await page.getByLabel("Email", { exact: true }).fill(email);
  await page.getByLabel("Phone").fill("0000000000");
  await page.getByLabel("College").fill("Demo University");
  await page.getByLabel("Password").fill(password);
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page).toHaveURL(/browse/);
  await page.getByRole("link", { name: "Create Listing", exact: true }).click();
  await page
    .getByLabel("Title", { exact: true })
    .fill("Browser workflow textbook");
  await page
    .getByLabel("Description")
    .fill("A clean textbook for a new semester.");
  await page.getByLabel("Price (INR)").fill("350");
  await page
    .getByRole("combobox", { name: "Category", exact: true })
    .selectOption({ label: "Books" });
  await page.getByLabel("Photos").setInputFiles("tests/fixtures/item.png");
  await expect(
    page.getByRole("button", { name: "Remove photo 1" }),
  ).toBeVisible();
  await expect(
    page.getByRole("button", { name: "Publish listing" }),
  ).toBeEnabled();
  await page.getByRole("button", { name: "Publish listing" }).click();
  await expect(page).toHaveURL(/items\/\d+/);
  const itemURL = page.url();
  await expect(
    page.getByRole("heading", { name: "Browser workflow textbook" }),
  ).toBeVisible();
  await page.screenshot({
    path: "test-results/screenshots/listing.png",
    fullPage: true,
  });
  await page.getByRole("link", { name: "Edit listing", exact: true }).click();
  await page
    .getByLabel("Title", { exact: true })
    .fill("Updated workflow textbook");
  await page.getByRole("button", { name: "Save changes" }).click();
  await expect(
    page.getByRole("heading", { name: "Updated workflow textbook" }),
  ).toBeVisible();
  const context = await browser.newContext();
  const buyer = await context.newPage();
  await buyer.goto(new URL("/register", itemURL).toString());
  await buyer.getByLabel("Full name").fill("Browser Buyer");
  await buyer
    .getByLabel("Email", { exact: true })
    .fill(`buyer-${unique()}@example.com`);
  await buyer.getByLabel("Phone").fill("0000000000");
  await buyer.getByLabel("College").fill("Demo University");
  await buyer.getByLabel("Password").fill(password);
  await buyer.getByRole("button", { name: "Create account" }).click();
  await expect(buyer).toHaveURL(/browse/);
  await buyer.goto(itemURL);
  await buyer.getByRole("button", { name: "Save item", exact: true }).click();
  await buyer.getByRole("button", { name: "Contact seller" }).click();
  await expect(
    buyer.getByRole("link", { name: `Email ${email}` }),
  ).toBeVisible();
  await buyer.getByRole("link", { name: "Wishlist", exact: true }).click();
  await expect(
    buyer.getByRole("heading", { name: "Updated workflow textbook" }),
  ).toBeVisible();
  await buyer.getByRole("button", { name: "Remove", exact: true }).click();
  await expect(
    buyer.getByText("Your saved items will appear here.", { exact: false }),
  ).toBeVisible();
  await page.getByRole("link", { name: "My Listings", exact: true }).click();
  await page
    .getByRole("button", { name: "Mark Sold", exact: true })
    .first()
    .click();
  await expect(page.getByRole("button", {name:"Mark Sold",exact:true}).first()).toBeDisabled();
  await buyer.goto(itemURL);
  await expect(
    buyer.getByRole("button", { name: "Contact seller" }),
  ).toBeDisabled();
  page.once("dialog", (dialog) => dialog.accept());
  await page
    .getByRole("button", { name: "Delete", exact: true })
    .first()
    .click();
  await expect(
    page.getByText("You have no listings yet.", { exact: false }),
  ).toBeVisible();
  await page.getByRole("button", { name: "Logout", exact: true }).click();
  await expect(page).toHaveURL(/login/);
  await context.close();
});
test("mobile navigation and empty search fit the viewport", async ({
  page,
}) => {
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto("/");
  await page.screenshot({
    path: "test-results/screenshots/mobile.png",
    fullPage: true,
  });
  await page.getByRole("button", { name: "Toggle navigation" }).click();
  await page.getByRole("link", { name: "Browse", exact: true }).click();
  await expect(page).toHaveURL(/browse/);
  await page.getByPlaceholder("Search by title", {exact:true}).fill("no-such-product-xyz");
  await page.getByRole("button", { name: "Apply", exact: true }).click();
  await expect(
    page.getByText("No items match your search.", { exact: false }),
  ).toBeVisible();
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= window.innerWidth,
    ),
  ).toBeTruthy();
});
test("administrator moderates a listing and regular users have no moderation link", async ({
  page,
  request,
}) => {
  const login = await request.post("/api/auth/login", {
    data: { email: "admin@example.com", password: "AdminTest123!" },
  });
  expect(login.ok()).toBeTruthy();
  const auth = await login.json();
  await page.goto("/");
  await page.evaluate(
    ({ token }) => localStorage.setItem("campus-marketplace-token", token),
    auth,
  );
  await page.reload();
  await page.getByRole("link", { name: "Moderation", exact: true }).click();
  await expect(
    page.getByRole("heading", { name: "Listing moderation" }),
  ).toBeVisible();
  await expect(
    page.getByText("restricted to the configured administrator", {
      exact: false,
    }),
  ).toHaveCount(0);
  const categories = await (await request.get("/api/categories")).json();
  const title=`Moderation test listing ${unique()}`;
  const itemResponse = await request.post("/api/items", {
    headers: { Authorization: `Bearer ${auth.token}` },
    data: {
      title,
      description: "Remove this test listing",
      price: 100,
      condition: "GOOD",
      categoryId: categories[0].id,
      imageUrls: [],
    },
  });
  expect(itemResponse.ok()).toBeTruthy();
  const item = await itemResponse.json();
  await page.reload();
  const card = page
    .locator("article")
    .filter({ hasText: title });
  await expect(card).toBeVisible();
  page.once("dialog", (dialog) => dialog.accept());
  await card.getByRole("button", { name: "Remove listing" }).click();
  await expect(card).toHaveCount(0);
  expect((await request.get(`/api/items/${item.id}`)).status()).toBe(404);
  await page.getByRole("button", { name: "Logout", exact: true }).click();
  await expect(
    page.getByRole("link", { name: "Moderation", exact: true }),
  ).toHaveCount(0);
});
