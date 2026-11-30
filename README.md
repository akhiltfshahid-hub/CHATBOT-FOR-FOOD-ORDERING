# Spice Route — Food Ordering Chatbot

A complete college-project food ordering app built **in place** with Java 21, the JDK's built-in
`com.sun.net.httpserver.HttpServer`, Jackson JSON files, and a framework-free HTML/CSS/vanilla-JS
frontend. There is **no Spring Boot, Node, Python or PHP backend**.

> **Demo tracking disclaimer:** the five-stage order timeline is simulated by the server. It is
> deliberately labelled “not live GPS tracking” in the API and UI. No payment is collected.

---

## Quick start

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
& "C:\Users\akhil\tools\apache-maven-3.9.9\bin\mvn.cmd" -B clean package
java -jar target\food-ordering-chatbot.jar 8099
```

Open **<http://localhost:8099>**.

Without a port argument the app uses **8080**. A port can also be supplied through the
`FOODBOT_PORT` environment variable. Alternative development command:

```powershell
& "C:\Users\akhil\tools\apache-maven-3.9.9\bin\mvn.cmd" -B exec:java
```

### Verified test run

The command below was run on 27 Nov 2026 from the project root:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
& "C:\Users\akhil\tools\apache-maven-3.9.9\bin\mvn.cmd" -B test
```

Result: **Tests run: 44, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**.

---

## Features

| Area | What is included |
| --- | --- |
| Menu | Exactly 25 dishes, each with a unique ID, description, INR price, category, local food photo, rating, prep time, veg/non-veg marker, spice/volume or combo metadata where relevant |
| Discovery | Category chips, debounced name search, veg-only filter, price/rating sorting, image cards, details modal, broken-image fallback |
| Chatbot | Rule-based Java intent classifier with 15 intents and quick-reply buttons; real calls into menu, cart, coupon, checkout and order services |
| Cart | Add/remove, quantity stepper, subtotal and server-validated coupon state, per-browser session ID |
| Checkout | Guided chat flow or REST/UI form, customer validation, final bill, unique `ORD-YYYYMMDD-NNNN` ID |
| Orders | JSON persistence across restarts, session-linked history, full order view and compact five-stage status view |
| Tracking | Order placed → Restaurant confirmed → Preparing → Out for delivery → Delivered; explicit demo advancement and controlled forward status jumps |
| UI | Premium responsive layout, cart drawer, checkout modal, order timeline, skeleton loading and toast feedback |

### The 25 seeded dishes

`data/menu.json` is the runtime source of truth. If it is missing, `JsonMenuRepository` regenerates
it from `MenuSeeder.defaultMenu()` on startup.

| ID | Name | Category | Base price | Diet | Rating | Prep | Image |
| --- | --- | --- | ---: | --- | ---: | ---: | --- |
| `chicken-biryani` | Chicken Biryani | Biryani | ₹390 | Non-veg | 4.8 | 30 min | `/images/chicken-biryani.jpg` |
| `mutton-biryani` | Mutton Biryani | Biryani | ₹490 | Non-veg | 4.9 | 35 min | `/images/mutton-biryani.jpg` |
| `veg-biryani` | Veg Biryani | Biryani | ₹290 | Veg | 4.5 | 25 min | `/images/veg-biryani.jpg` |
| `paneer-tikka` | Paneer Tikka | North Indian | ₹240 | Veg | 4.7 | 20 min | `/images/paneer-tikka.jpg` |
| `butter-chicken` | Butter Chicken | North Indian | ₹340 | Non-veg | 4.8 | 28 min | `/images/butter-chicken.jpg` |
| `paneer-butter-masala` | Paneer Butter Masala | North Indian | ₹310 | Veg | 4.6 | 25 min | `/images/paneer-butter-masala.jpg` |
| `masala-dosa` | Masala Dosa | South Indian | ₹140 | Veg | 4.7 | 18 min | `/images/masala-dosa.jpg` |
| `idli-sambar` | Idli Sambar | South Indian | ₹90 | Veg | 4.4 | 12 min | `/images/idli-sambar.jpg` |
| `veg-hakka-noodles` | Veg Hakka Noodles | Chinese | ₹180 | Veg | 4.3 | 15 min | `/images/veg-hakka-noodles.jpg` |
| `chicken-fried-rice` | Chicken Fried Rice | Chinese | ₹220 | Non-veg | 4.5 | 16 min | `/images/chicken-fried-rice.jpg` |
| `veg-manchurian` | Veg Manchurian | Chinese | ₹190 | Veg | 4.4 | 18 min | `/images/veg-manchurian.jpg` |
| `chicken-65` | Chicken 65 | South Indian | ₹250 | Non-veg | 4.6 | 20 min | `/images/chicken-65.jpg` |
| `margherita-pizza` | Margherita Pizza | Pizza | ₹290 | Veg | 4.6 | 22 min | `/images/margherita-pizza.jpg` |
| `farmhouse-pizza` | Farmhouse Pizza | Pizza | ₹390 | Veg | 4.7 | 25 min | `/images/farmhouse-pizza.jpg` |
| `veg-burger` | Veg Burger | Burgers | ₹150 | Veg | 4.2 | 15 min | `/images/veg-burger.jpg` |
| `chicken-burger` | Chicken Burger | Burgers | ₹190 | Non-veg | 4.5 | 17 min | `/images/chicken-burger.jpg` |
| `chole-bhature` | Chole Bhature | North Indian | ₹180 | Veg | 4.6 | 22 min | `/images/chole-bhature.jpg` |
| `pav-bhaji` | Pav Bhaji | Street Food | ₹160 | Veg | 4.5 | 18 min | `/images/pav-bhaji.jpg` |
| `samosa` | Samosa | Street Food | ₹40 | Veg | 4.4 | 10 min | `/images/samosa.jpg` |
| `french-fries` | French Fries | Street Food | ₹90 | Veg | 4.1 | 8 min | `/images/french-fries.jpg` |
| `gulab-jamun` | Gulab Jamun | Desserts | ₹90 | Veg | 4.7 | 8 min | `/images/gulab-jamun.jpg` |
| `brownie` | Brownie | Desserts | ₹120 | Veg | 4.5 | 10 min | `/images/brownie.jpg` |
| `ice-cream` | Ice Cream | Desserts | ₹110 | Veg | 4.3 | 5 min | `/images/ice-cream.jpg` |
| `fresh-lime-soda` | Fresh Lime Soda | Beverages | ₹105 | Veg | 4.4 | 5 min | `/images/fresh-lime-soda.jpg` |
| `mango-lassi` | Mango Lassi | Beverages | ₹145 | Veg | 4.7 | 6 min | `/images/mango-lassi.jpg` |

The prices above are the persisted `basePrice`. The polymorphic `price()` used by the API, cart and
UI adds **₹10 packaging** to every `FoodItem` and **₹15 chilling** to every iced `Beverage`, so the
menu card shows ₹400 for Chicken Biryani and ₹120 for Fresh Lime Soda.

The seed contains **23 `FoodItem` + 2 `Beverage`** objects. `ComboMeal` remains part of the domain
model and is covered by unit tests; it is intentionally absent from this menu.

### Coupons

| Code | Discount | Minimum subtotal |
| --- | ---: | ---: |
| `WELCOME10` | 10% | ₹0 |
| `STUDENT15` | 15% | ₹200 |
| `FEAST20` | 20% | ₹600 |

Codes are case-insensitive and validated only on the server. Unknown codes and unmet minimums
return HTTP 400 with a readable JSON error.

---

## Chatbot commands

Every message goes to `POST /api/chat`. The backend classifies the intent, runs real service code,
and returns the reply plus the current cart, menu results and/or orders the UI should redraw.

| Intent | Try saying | Result |
| --- | --- | --- |
| Greeting | `Hello` | Friendly introduction and capability summary |
| Menu | `Show menu` | All 25 available dishes |
| Menu search | `Show biryani` | Dishes whose name/description/category matches |
| Recommend veg | `Recommend vegetarian food` | Highest-rated vegetarian dishes |
| Add item | `Add two chicken biryanis` | Quantity-aware add, then cart snapshot |
| Remove item | `Remove pizza` | Removes a matching line; other lines stay |
| Clear cart | `Clear cart` | Empties the cart |
| View cart | `Show cart` | Lines, quantities and subtotal |
| Calculate total | `Calculate total` | Subtotal, coupon, discount and payable amount |
| Apply coupon | `Apply coupon` → `WELCOME10` | Server-validated coupon stored in the chat session |
| Checkout | `Checkout` → name → phone → address → `yes` | Guided order placement and confirmation |
| Track order | `Track order` → order ID, or `track ORD-20261127-0004` | Current status and five-stage timeline |
| Order history | `Show order history` | Orders attached to the browser's session ID |
| Help | `Help` | Full command list |
| Thanks | `Thanks` | Polite sign-off |

Quick-reply buttons under the composer send these commands without typing; the chat engine is
rule-based and fully local — no external AI service is contacted.

---

## REST API

All responses are JSON. `ApiHandler` maps `ValidationException → 400`, `NotFoundException → 404`,
`ConflictException → 409`, wrong methods → `405`, and unexpected failures → `500`. Every error uses
the uniform body `{"error": "<CODE>", "message": "<human-readable reason>"}`.

### Read and discovery

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/health` | `{ "status": "ok", "menuItems": 25 }` |
| `GET` | `/api/menu` | All available dishes as `MenuItemView` objects |
| `GET` | `/api/menu?q=biryani&category=Biryani&veg=true&sort=rating` | Optional filters: name query, exact category, veg-only, `price-asc`, `price-desc`, `rating` |
| `GET` | `/` | Frontend (`index.html`) |
| `GET` | `/css/styles.css`, `/js/*.js`, `/images/*.jpg`, `/images/fallback.svg` | Static assets from the classpath |

`MenuItemView` exposes `id`, `name`, `description`, `price`, `kind`, `category`, `imageUrl`,
`rating`, `available`, `vegetarian`, `summary`, `prepMinutes`, and kind-specific fields such as
`spiceLevel`, `volumeMl`, `hot` or `discountPercent`.

### Chat and cart

| Method | Path | Body / query | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/chat` | `{"sessionId":"s1","message":"add 2 paneer tikka"}` | Returns `{reply, suggestions, cart, items?, order?, orders?}` |
| `GET` | `/api/cart?sessionId=s1` | — | Current cart snapshot |
| `POST` | `/api/cart` | `{"sessionId":"s1","itemId":"samosa","quantity":2}` | Add to cart |
| `PATCH` | `/api/cart` | `{"sessionId":"s1","itemId":"samosa","quantity":1}` | Set quantity (`0` removes) |
| `DELETE` | `/api/cart?sessionId=s1&itemId=samosa` | — | Remove one line |

`CartView` contains `lines` (`itemId`, `name`, `quantity`, `unitPrice`, `lineTotal`), `itemCount`,
`subtotal` and an optional `discountCode`. The final discount is calculated at checkout and returned
on `OrderView` as `discount` and `total`.

### Orders and tracking

| Method | Path | Body / query | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/orders?sessionId=s1` | or `?phone=9876543210` | Order history; omit both for all orders |
| `POST` | `/api/orders` | `{"sessionId":"s1","name":"Asha","phone":"9876543210","address":"12 MG Road, Pune","discountCode":"WELCOME10"}` | Place order, returns `201` and `OrderView` |
| `GET` | `/api/orders/{orderId}` | — | Full `OrderView` |
| `GET` | `/api/orders/{orderId}/status` | — | Compact `OrderStatusView` |
| `POST` | `/api/orders/{orderId}/status` | `{"status":"OUT_FOR_DELIVERY"}` | Controlled forward jump; illegal/backward change → `409` |
| `POST` | `/api/orders/{orderId}/advance` | `{}` | Next simulated stage; terminal state → `409` |
| `POST` | `/api/orders/{orderId}/cancel` | `{}` | Cancel an active order |

`{orderId}` must match `ORD-YYYYMMDD-NNNN`; malformed IDs return `400`, unknown valid IDs return
`404`. `OrderView` adds `statusLabel`, `step`, `totalSteps`, `simulated`, `sessionId`, `placedAt`
and order lines. `OrderStatusView` adds the five `stages`, `simulated: true`, and an explicit
“not live GPS tracking” note.

Example status response:

```json
{
  "orderId": "ORD-20261127-0004",
  "status": "PLACED",
  "statusLabel": "Order placed",
  "step": 1,
  "totalSteps": 5,
  "stages": ["Order placed", "Restaurant confirmed", "Preparing", "Out for delivery", "Delivered"],
  "simulated": true,
  "note": "Simulated progress for this college demo - not live GPS tracking."
}
```

### curl-style smoke test

```powershell
$base = "http://localhost:8099"
Invoke-RestMethod "$base/api/health"
Invoke-RestMethod "$base/api/menu?category=Biryani&sort=rating"
Invoke-RestMethod -Method Post -ContentType application/json -Uri "$base/api/chat" `
  -Body '{"sessionId":"demo","message":"add 2 chicken biryanis"}'
$order = Invoke-RestMethod -Method Post -ContentType application/json -Uri "$base/api/orders" `
  -Body '{"sessionId":"demo","name":"Asha","phone":"9876543210","address":"12 MG Road, Pune"}'
Invoke-RestMethod "$base/api/orders/$($order.id)/status"
```

---

## Architecture and OOP mapping

```
src/main/java/com/college/foodbot/
├── model/         MenuItem hierarchy, Cart, Order, Customer, OrderStatus
├── interfaces/    Priced, Discountable
├── repository/    MenuRepository, OrderRepository + JSON implementations and seed
├── service/       MenuService, CartService, DiscountService, OrderService, ids
├── chatbot/       Intent, IntentMatcher, IntentHandler implementations, CheckoutFlow
├── api/           Request/response DTOs (records)
├── web/           ApiServer, ApiHandler, StaticHandler, JSON/HTTP helpers
└── Main.java      Dependency wiring and port resolution

src/main/resources/static/
├── index.html
├── css/styles.css
├── js/{api,app,cart,chat,menu,ui}.js
└── images/{25 dish photos,fallback.svg}

data/
├── menu.json      Persisted seedable menu
└── orders.json    Persisted orders (created on first checkout)
```

| Concept | Where it is demonstrated |
| --- | --- |
| **Encapsulation** | `MenuItem`, `Cart`, `Order` and `Customer` keep fields private, validate on construction and expose controlled mutation (`setAvailable`, `add`, `setQuantity`, `setStatus`). Repositories return copies. DTO records expose a deliberately narrow API view. |
| **Inheritance** | Abstract `MenuItem` → `FoodItem`, `Beverage`, `ComboMeal`; each subclass adds only its own data and pricing behaviour. Jackson's `kind` discriminator preserves the subtype in JSON. |
| **Polymorphism** | `price()`/`kind()` are implemented differently per subclass; `IntentHandler` implementations share one `handle()` contract and are dispatched by an `EnumMap`; `OrderStatus` constants carry their own label, step and transition behaviour. |
| **Abstraction** | `MenuRepository` and `OrderRepository` hide file storage; `Priced` and `Discountable` describe capabilities; `IntentHandler` hides intent logic from the engine; `HttpHandler` separates REST and static concerns. |
| **Interfaces** | `Priced`, `Discountable`, `MenuRepository`, `OrderRepository`, `IntentHandler`, `HttpHandler` (JDK). |
| **Dependency injection** | `Main` constructs repositories → services → chatbot → handlers → server. Services never instantiate their own repositories. |
| **Value objects** | Java records for `CartLine`, `OrderLine`, `Customer`-adjacent DTOs, `Discount`, `ChatResponse`, `OrderView`, `OrderStatusView`. |

### Class diagram

```mermaid
classDiagram
    direction LR

    class Priced {
        <<interface>>
        +price() double
    }
    class Discountable {
        <<interface>>
        +discountPercent() double
    }
    class MenuItem {
        <<abstract>>
        -String id
        -String name
        -double basePrice
        -String category
        -String imageUrl
        -double rating
        -int prepMinutes
        -boolean vegetarian
        +kind() String
        +price() double
    }
    class FoodItem
    class Beverage
    class ComboMeal

    Priced <|.. MenuItem
    MenuItem <|-- FoodItem
    MenuItem <|-- Beverage
    MenuItem <|-- ComboMeal
    Discountable <|.. ComboMeal

    class MenuRepository {
        <<interface>>
        +findAll()
        +findById(id)
        +saveAll(items)
    }
    class JsonMenuRepository
    MenuRepository <|.. JsonMenuRepository
    JsonMenuRepository --> MenuItem : persists

    class OrderRepository {
        <<interface>>
        +save(order)
        +findById(id)
        +findBySessionId(id)
    }
    class JsonOrderRepository
    OrderRepository <|.. JsonOrderRepository

    class MenuService
    class CartService
    class DiscountService
    class OrderService
    MenuService --> MenuRepository
    CartService --> MenuService
    OrderService --> OrderRepository
    OrderService --> DiscountService
    OrderService --> CartService

    class IntentHandler {
        <<interface>>
        +intent() Intent
        +handle(session, message) ChatReply
    }
    class ChatbotEngine
    class CheckoutFlow
    class IntentMatcher
    ChatbotEngine --> IntentMatcher
    ChatbotEngine --> IntentHandler : polymorphic registry
    ChatbotEngine --> CheckoutFlow
    CheckoutFlow --> OrderService
    CheckoutFlow --> DiscountService

    class ApiHandler
    class StaticHandler
    class ApiServer
    ApiServer --> ApiHandler
    ApiServer --> StaticHandler
    ApiHandler --> MenuService
    ApiHandler --> CartService
    ApiHandler --> OrderService
    ApiHandler --> ChatbotEngine

    class Cart
    class Order
    class OrderStatus {
        <<enumeration>>
        PLACED
        RESTAURANT_CONFIRMED
        PREPARING
        OUT_FOR_DELIVERY
        DELIVERED
        CANCELLED
    }
    Cart --> MenuItem
    Order --> OrderStatus
    OrderService --> Order
```

---

## Testing coverage

Six JUnit 5 test classes (44 tests) exercise:

1. **ChatbotEngineTest (14)** — all required intents, quantity parsing, cart mutations, coupon and checkout conversation, order history and suggestions.
2. **IntentMatcherTest (2)** — priority rules and representative phrases.
3. **MenuPricingTest (8)** — the 25-item seed, unique IDs, metadata, polymorphism and pricing.
4. **JsonPersistenceTest (4)** — polymorphic menu write/read and order round-trip across simulated restarts.
5. **OrderServiceTest (8)** — canonical ID validation, coupons, five-stage transitions, session history and conflict errors.
6. **[ApiServerTest.java](src/test/java/com/college/foodbot/web/ApiServerTest.java) (8)** — real `HttpServer` on an ephemeral port: health/menu, filters, chat, checkout, tracking, status codes, static files and dish images.

The full chat → cart → checkout → status → history journey is also smoke-tested over real HTTP on
port 8099, along with all 13 required example commands.

---

## Image attribution and fallbacks

All 25 dish photos are local images downloaded from **Wikimedia Commons** into
`src/main/resources/static/images`, so the app works offline after packaging. Most are 960px Commons
thumbnails; a few are unmodified originals. Each menu image uses `/images/fallback.svg` via `onerror`
if a file is missing. The previously used McDonald's-branded fries photo was replaced with a verified
CC0 image. Full creator, source URL, licence and modification details are in
[CREDITS.md](CREDITS.md). The source Commons file for each dish is summarized below:

| Dish ID | Wikimedia Commons file |
| --- | --- |
| `chicken-biryani` | `Chicken biriyani- My cafe restaurant - Meghalaya DSC 009.jpg` |
| `mutton-biryani` | `Muglai Mutton biryani with whole spiced potato.JPG` |
| `veg-biryani` | `Vegetable Biryani IMG 001.jpg` |
| `paneer-tikka` | `Paneer Tikka Shashlik PK012.jpg` |
| `butter-chicken` | `Butter chicken rice bowl - chaiiwala 2024-02-10.jpg` |
| `paneer-butter-masala` | `Paneer Butter Masala 3.jpg` |
| `masala-dosa` | `Masala Dosa in Ballygunge, Kolkata.jpg` |
| `idli-sambar` | `Idli Sambar-Noida-UP-SP004.jpg` |
| `veg-hakka-noodles` | `Vegetable Hakka Noodles.jpg` |
| `chicken-fried-rice` | `Fried Rice with Fried Chicken.jpg` |
| `veg-manchurian` | `Vegetable Manchurian - NUJS - Kolkata 20170806133419.jpg` |
| `chicken-65` | `Chicken 65 (Dish).jpg` |
| `margherita-pizza` | `Margherita pizza on plate.jpg` |
| `farmhouse-pizza` | `Farmhouse Pizza-Domino's-Ahmedabad-Gujarat-202013-1.jpg` |
| `veg-burger` | `Fancy Veggie Burger and Fries - Joe's Burger House 2024-07-07.jpg` |
| `chicken-burger` | `Chicken-burger-combo (1).jpg` |
| `chole-bhature` | `Chole Bhature 1.jpg` |
| `pav-bhaji` | `Pav Bhaji.jpg` |
| `samosa` | `Samosa 4.jpg` |
| `french-fries` | `French Fries.JPG` |
| `gulab-jamun` | `Gulab jamun (Gibraltar, November 2020).jpg` |
| `brownie` | `Chocolate-brownie-hachatw.jpg` |
| `ice-cream` | `Ice Cream Scoop.jpg` |
| `fresh-lime-soda` | `Fresh limeade.jpg` |
| `mango-lassi` | `Mango Lassi .jpg` |

Open `https://commons.wikimedia.org/wiki/File:<name>` (replace spaces with underscores) for the live
Commons record. The required per-image author, source, licence and modification information is in
[CREDITS.md](CREDITS.md), which should be kept with the project when it is submitted or shared.

---

## Known limitations

- Carts and chatbot sessions are in memory; orders and the menu persist in JSON.
- Tracking is a deterministic simulation, not courier GPS or a real logistics integration.
- No payment gateway is connected; checkout only records the order.
- The explicit `POST /api/orders/{id}/status` route is a demo control and only permits forward
  transitions; it is not a production state machine.

---

## Final run

```powershell
java -jar target\food-ordering-chatbot.jar 8099
```

URL: <http://localhost:8099>
