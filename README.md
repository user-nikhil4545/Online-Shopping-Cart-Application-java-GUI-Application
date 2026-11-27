# Online Shopping Cart Application

A desktop shopping cart application built with **Java Swing**, developed as the Java term project. It demonstrates GUI design and Java **event handling** using several listener types.

## Author

- **Name:** Nikhil Kanoujiya
- **Roll No:** IT2250
- **Class / Div:** SY B, Department of Information Technology

## Features

- Product catalog with 17 sample products across 4 categories (Electronics, Clothing, Books, Stationery)
- Live search by product name and category filter
- Add to cart with quantity selection and stock validation
- Edit quantity, remove an item, or clear the cart
- Coupon codes with discount calculation
- Automatic bill: subtotal, discount, 18% GST and grand total
- Checkout form with input validation (name, 10-digit phone, address, payment method)
- Payment options: Cash on Delivery, UPI, Card (card number field enabled only for Card)
- Order receipt shown after a successful order; stock is updated and the cart is reset
- Menu bar with keyboard shortcuts, status bar, and exit confirmation

## Requirements

- JDK 8 or later
- No external libraries or database

## How to Compile and Run

```bash
javac ShoppingCartApp.java
java ShoppingCartApp
```

Or open `ShoppingCartApp.java` in any IDE (NetBeans, IntelliJ IDEA, Eclipse, VS Code) and run the `main` method.

## How to Use

1. Browse the catalog, or type in the **Search** box and pick a **Category**.
2. Select a product, set the **Quantity**, and click **Add to Cart** (or double-click the product).
3. In the cart, select an item to **Edit Qty** or **Remove** it. Double-clicking a cart row also edits the quantity, and the `Delete` key removes the selected item.
4. Enter a coupon code and click **Apply** (or press Enter).
5. Click **Proceed to Checkout**, fill in the details, and click **Place Order**.

### Coupon Codes

| Code | Discount |
|---|---|
| `SAVE10` | 10% |
| `WELCOME5` | 5% |
| `FESTIVE20` | 20% |

### Keyboard Shortcuts

| Shortcut | Action |
|---|---|
| `Ctrl + L` | Clear cart |
| `Ctrl + Enter` | Checkout |
| `Ctrl + Q` | Exit |
| `Delete` | Remove selected cart item |

## Event Handling Used

| Listener | Where it is used |
|---|---|
| `ActionListener` | Buttons, menu items, Enter key in coupon field |
| `ItemListener` | Category combo box; card radio button enabling the card number field |
| `DocumentListener` | Live product search while typing |
| `ChangeListener` | Quantity spinner |
| `ListSelectionListener` | Enabling Add / Remove / Edit buttons when a row is selected |
| `MouseListener` (`MouseAdapter`) | Double-click on catalog or cart rows |
| `KeyListener` (`KeyAdapter`) | `Delete` key removes the selected cart item |
| `WindowListener` (`WindowAdapter`) | Confirmation before closing the window |

## Project Structure

```
ShoppingCartApp.java   # complete application (single file)
README.md              # this file
```

### Main classes inside `ShoppingCartApp.java`

- `ShoppingCartApp`: the main `JFrame`; builds the UI, registers event handlers and holds the cart logic
- `Product`: product id, name, category, price and stock
- `CartItem`: a product with the quantity added to the cart

## Concepts Demonstrated

- Swing components: `JFrame`, `JTable`, `JSplitPane`, `JSpinner`, `JComboBox`, `JDialog`, `JMenuBar`, `JRadioButton`
- Layout managers: `BorderLayout`, `FlowLayout`, `GridLayout`, `GridBagLayout`, `BoxLayout`
- Event-driven programming with listeners, adapters and lambda expressions
- Collections (`ArrayList`, `LinkedHashMap`) and input validation using regular expressions
- Inner (nested) classes and basic object-oriented design

## Limitations and Future Scope

- Product data is hard-coded and resets when the app is closed
- Payment is simulated; no real payment gateway is used
- Possible extensions: user login, database storage (JDBC and MySQL), order history, product images, admin panel for managing stock

## License

Created for academic purposes.
