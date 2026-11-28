# Smart Café – Development Log

**Module:** CTEC3703 – Mobile Application Development & Big Data  
**Project:** Smart Café – Mobile Ordering and Management Application  
**Development Role:** Customer Application  
**Developer:** Brandon Hextall
**Development Start Date:** 29 October 2026
**Submission Date:** 16 November 2026

---

# 1. Development Environment and Technologies

| Technology | Purpose |
|---|---|
| Android Studio | Android development environment |
| Kotlin | Application programming language |
| Jetpack Compose | User interface development |
| Firebase Authentication | Customer authentication |
| Cloud Firestore | Cloud database |
| GitHub | Version control and project documentation |
| Data Analytics API | Product analysis and recommendations |

---

# 2. Development Timeline and Progress

Record development activities chronologically.

## Development Session 1 – 4 November 2026

**Objectives:**
- Implement Jetpack Compose
- Implement Firebase
- Implement Cloud Firestore
- Configure project 

**Work completed:**
- Implemented Jetpack Compose
- Created a simple test method to ensure its compatibility

**Issues encountered:**
- Virtual machine was dysfunctional

**Outcome:**
- Jetpack Compose implemented and compatible
- Disregarded Android Studio virtual machine for physical android phone

**GitHub commits:**
- 1cb896a955b2cb946ac9c93c1b66363dbe236cb0

## Development Session 2 – 4 November 2026

**Objectives:**
- Get accustomed to using Jetpack Compose

**Work completed:**
- Created a simple menu for logging in
- Created a simple home page
- Implemented page navigation

**Issues encountered:**
- None

**Outcome:**
- Basic design and navigation

**GitHub commits:**
- ba9948b85402ecc377e3ba158945e47e1f2301f8

## Development Session 3 – 5 November 2026

**Objectives:**
- Further develop app design

**Work completed:**
- Created registration page

**Issues encountered:**
- App kept crashing on device

**Outcome:**
- Further navigation implemented

**GitHub commits:**
- ff35d12b6500e49f22ea8bc678975a3a6576f80f

## Development Session 4 – 9 November 2026

**Objectives:**
- Re-format to MVC
- Implement Firebase Authentication

**Work completed:**
- Formatted current work to use MVC format
- Added simple search and navigation bars to home page
- Implemented simple validation to login and registration pages
- Implemented Firebase Auth for user login

**Issues encountered:**
- Access to Firebase denied: Insufficient permissions

**Outcome:**
- Implemented basic Firebase functionality
- Semi-functional login page

**GitHub commits:**
- 516d1d60a9f722ba47894f06a0a69c363ac44708

## Development Session 5 – 9 November 2026

**Objectives:**
- Fully implement login and registration
- Implement some form of error handling

**Work completed:**
- Functional login
- Functional registration
- Redirect user upon successful login/registration
- Relevant error handling for login and registration
- Registration saves data to Firebase

**Issues encountered:**
- None

**Outcome:**
- Functional login and registration
- Functional and relevant error handling

**GitHub commits:**
- 5691f5faa15f37c7909492f91ab4a8d968644b0f

## Development Session 6 – 9 November 2026

**Objectives:**
- Develop authorisation checks

**Work completed:**
- Developed a basic dropdown menu
- Contents of dropdown vary based on whether user is logged in or not

**Issues encountered:**
- Navbars not reusable across pages

**Outcome:**
- Improved menu navigation
- Authorisation checks

**GitHub commits:**
- 85907ea838a3bfc7190e3c2948c8300c151e04bc

## Development Session 7 – 13 November 2026

**Objectives:**
- Further develop login and registration

**Work completed:**
- Implemented page switching between login and registration pages

**Issues encountered:**
- NavHost functionality became unreliable

**Outcome:**
- Improved login/registration UI

**GitHub commits:**
- 3df4909cdbd0019d1ac08441d1a2c4a1ac73b0fd

## Development Session 8 – 13 November 2026

**Objectives:**
- Modfy files to fit MVVM format

**Work completed:**
- All files modified to accomodate MVVM format

**Issues encountered:**
- None

**Outcome:**
- MVVM achieved

**GitHub commits:**
- 6528d21fcc215ffd4055f02077dd176ca94e6cfe

## Development Session 9 – 13 November 2026

**Objectives:**
- Create custom Theme for application
- Improve navigation

**Work completed:**
- Created custom theme
- Removed start page for menu screen on startup
- Removed top navbar
- Moved profile button to bottom navbar
- Profile button clickable: shows dropdown when logged in, redirects to login page if not
- Sign Out button reloads page
- Added "no account" button to login page

**Issues encountered:**
- Dropdown continuously placed with a space between the navbar

**Outcome:**
- Cleaner UI
- More intuitive navigation

**GitHub commits:**
- 91e3be7c28d776676b2699d4e9ff31101c7ad1f3

## Development Session 10 – 13 November 2026

**Objectives:**
- Allow data retrieval from Products table

**Work completed:**
- ProductRepository file now retrieves data from Firestore
- HomeViewModel manages products
- HomeScreen displays retrieved data

**Issues encountered:**
- None

**Outcome:**
- Successful data retrieval from Firestore

**GitHub commits:**
- 20e3c6fd499620576b7601484c2d08eabf89620a

## Development Session 11 – 14 November 2026

**Objectives:**
- Migrate from Firestore to SQLite

**Work completed:**
- Removed storing user data to Firestore
- Reorganised file system to increase ease of navigation

**Issues encountered:**
- Build wouldn't see any `model/entity/` file as a 'regular file'

**Outcome:**
- Had to copy code of multiple files, delete old files, recreate the file blank with the same name, then paste the code into new file
- Better file storage solution
- Began migration to SQLite
- Firestore no longer saves user data to Firestore, only Firebase Auth

**GitHub commits:**
- 0ee0dbbf99062b90bf08efb10ec4417a2c8aaddd

## Development Session 12 – 14 November 2026

**Objectives:**
- Complete migration to SQLite using Room
- Implement product retrieval through MVVM architecture
- Display locally stored products on home screen from local database

**Work completed:**
- Created _InitialProducts.kt_ with pre-existing products fro Firestore data
- Restructured ProductRepository to retrieve and manage products through ProductDao
- Implemented automatic product insertion when product table is empty
- Connected product-loading to HomeViewModel

**Issues encountered:**
- Firestore deserialisation error due to ProductEntity having the no-argument constructor for Firestore
- Product insertion and retrieval not functionally verified

**Outcome:**
- Initial SQLite/Room strcture established

**GitHub commits:**
- 23bc1a47dad1c6c180d42e0070ab28a111e4ca36

## Development Session 13 – 16/11/2026

**Objectives:**
- Implement cart functionality
- Connecet cart to authenticated user'a account
Allow customers to add products and specify quantities

**Work completed:**
- Implemented logic to create a cart if the suer does not already have one
- Implemented _CartRepository.addToCart()_ to retrieve the authenticated user and associated account
- Added product insertion fucntionality
- Added product update functionality
- Integrated _add-to-basket_ functionality into product pop-up
- Identified and corrected unique index configuration in _CartItemEntity_

**Issues encountered:**
- _CartViewModel_ initially failed due to required repository parameter
- Firebase UID lookup returned *null* after restarting application

**Outcome:**
- Established intitial shopping cart functionality
- Successfully connected product selection, quantity input and cart database operations
- Improved error handling and debugging

**GitHub commits:**
- e6ea84a508e2551a4e4a1b4da0ed4b1c19bcae40

## Development Session 14 – 19/11/2026

**Objectives:**
- Implment cart item display
- Display product information and quantity

**Work completed:**
- Removed Jetpack dependency and compiler issues
- Implemented initial cart display using *LazyColumn*
- Integrated _CartItemEntity_ and _ProductEntity_ to retrieve and display product info.
- Modified colour scheme to be more visually appealing and easier on the eyes.

**Issues encountered:**
- Cart display and dependecy issues may still need further investigating

**Outcome:**
- Calculate cart subtotal
- Cart display implementation partially complete

**GitHub commits:**
- c37efdce0350e36d19952274b4d5fa1f25785d7e

## Development Session 15 – 20/11/2026

**Objectives:**
- Improve cart layout
- Fix cart screen scrolling issue
- Implement checkout screen with accurate order summary and pricing

**Work completed:**
- Improved _CartScreen_ layout so that cart list scrolls independantly while keeping subtotal and checkoug buttons fixed
- Investigated *LazyColumn* scrolling behaviour
- Updated cart functionality to preload product info (as opposed to re-fetching the data every time it needs loading)
- Modified _CheckoutScreen_ to use fixed-bottom layout
- Implemented order summary
- Added functional increment and decrement buttons for cart items
- Implemented delete cart item functionality
- Replaced *TextField* with increment and decrement buttons when adding producs to cart

**Issues encountered:**
- Cart scrolling occasionally caused entire page to scroll
- Checkout displayed incorrect order total due to product quantities not being correctly included in subtotal calculation

**Outcome:**
- Improved layout and scrolling behvaiour of cart and checkout screens
- Checkout displays structured order summary with additional fees
- Corrected subtotal calculation for product quantities

**GitHub commits:**
- 9e06cad7718e78ebb32c68736172030121314811

## Development Session 16 – 24/11/2026

**Objectives:**
- Implement order history functionality
- Display previous orders and associated products

**Work completed:**
- Implemented order retrieval functionality
- Added functionality to retrieve order items associated with individual orders
- Integrated order history using Jetpack Compose
- Created order cards displaying order ID, status, price, and individual products
- Added product images and details to order history cards

**Issues encountered:**
- Fixed a Resources$NotFoundException caused by invalid drawable resource IDs

**Outcome:**
- Successfully implemented main order history display functionality
- Previous orders now displayed with their associated product information

**GitHub commits:**
- c37ea6aebfeff9698cfde41c48f38f9a2f6bc9ae

## Development Session 17 – 27/11/2026

**Objectives:**
- Finish developing order history functionality
- Improve presentation and layout of previous orders
- Implement account screen
- Begin implementing privacy policy and terms & conditions acceptance
- Improve address validation

**Work completed:**
- Implemented retrieval of order items associated with each order using _OrderDao_ and _OrderRepository_
- Updated _OrderHistoryScreen_ to display previous orders using a *LazyColumn*
- Created order cards to display order details and products
- Styled order cards
- Fixed *LaunchedEffect* repeateadly triggering by using order ID as its key
- Updated _updateDeliveryAddress()_ to handle validation and database updates
- Added exception handling to display an error if the database update fails

**Issues encountered:**
- *LaunchedEffect* repeatedly executing due to an unsuitable key
- Address text field disappearing immediately after clicking the save button regardless of validation outcome

**Outcome:**
- Order history screen can display previous orders and their assoicated products
- Improved layout and appearance of individual order cards
- Resolved several UI and resource-loading issues, improving overall reliability of the order history screen
- Address editing now remains active when validation or database updates fail
- Editing interface only closes after a successful address update

**GitHub commits:**
- c475aed36fdedbf1ef7d58ec328ba32db8a6a16d

## Development Session 18 – 28/11/2026

**Objectives:**
- Implement UK address autocomplete
- Implement order status update and notification demo
- Add menu search and filtering
- Implement availability checking
- Bring my current PRD up to speed with project

**Work completed:**
- Integrated Geoapify API into registration, account page, and checkout page. Modified the separate dialog page to be a dropdown from the initial input box
- Added itemised confirmation screen.
- Implemented order history updates
- Implemented a 30-second demo timer where the order statuses auto-update to demonstrate the notifications feature
- Added product and description searching
- Added category filtering
- Implemented product availability checking

**Issues encountered:**
- Order history began returning an empty list due to passing Firebase UID into order-status query
- Demo timer mixed seconds and miliseconds
- Navigation content covered notification banner

**Outcome:**
- Verified order query
- Verified menu filtering
- Verified all demo timing thresholds
- Address lookup and notificatoin display are fully functional and demonstratable

**GitHub commits:**
- 14854ebaa5c1809bb6c0c2e0997ad4d71ad6c80f

## Development Session 19 – [Date]

**Objectives:**
- Obj

**Work completed:**
- Complete

**Issues encountered:**
- None

**Outcome:**
- outcome

**GitHub commits:**
- link

## Development Session 20 – [Date]

**Objectives:**
- Obj

**Work completed:**
- Complete

**Issues encountered:**
- None

**Outcome:**
- outcome

**GitHub commits:**
- link

## Development Session 21 – [Date]

**Objectives:**
- Obj

**Work completed:**
- Complete

**Issues encountered:**
- None

**Outcome:**
- outcome

**GitHub commits:**
- link

## Development Session 22 – [Date]

**Objectives:**
- Obj

**Work completed:**
- Complete

**Issues encountered:**
- None

**Outcome:**
- outcome

**GitHub commits:**
- link

## Development Session Template – [Date]

**Objectives:**
- Obj

**Work completed:**
- Complete

**Issues encountered:**
- None

**Outcome:**
- outcome

**GitHub commits:**
- link

---

# 3. Feature Implementation Log

Record the implementation of individual application features.

| Feature ID | Feature | Implementation Details | Status |
|---|---|---|---|
| SCA-01 | Customer registration | [Details] | [Status] |
| SCA-02 | Customer login | [Details] | [Status] |
| SCA-03 | Browse menu | [Details] | [Status] |
| SCA-04 | Search menu | [Details] | [Status] |
| SCA-05 | Shopping cart | [Details] | [Status] |
| SCA-06 | Place order | [Details] | [Status] |
| SCA-07 | Order history | [Details] | [Status] |
| SCA-08 | Customer feedback | [Details] | [Status] |

---

# 4. Issue and Bug Log

Record significant development errors, bugs and technical problems.

| Issue ID | Date | Description | Cause | Resolution | Status |
|---|---|---|---|---|---|
| ISS-001 | [Date] | [Description] | [Cause] | [Resolution] | [Status] |

For particularly significant issues, include additional details:

### ISS-001 – [Issue Title]

**Description:**  
[Explain what happened.]

**Error message:**  
[Include the relevant error message.]

**Investigation:**  
[Explain what you investigated and what you discovered.]

**Resolution:**  
[Explain how you resolved the issue or what workaround you used.]

**Outcome:**  
[Explain whether the issue was resolved and whether functionality was affected.]

**Evidence:**  
[Link to screenshot, GitHub issue or relevant commit.]

---

# 5. Change Request Log

Record changes to the original requirements or requests received from the client.

| Change ID | Date | Original Requirement | Requested Change | Reason | Status |
|---|---|---|---|---|---|
| CR-001 | [Date] | [Original] | [Change] | [Reason] | [Status] |

---

# 6. Testing and Debugging Log

Record important testing activities and results.

| Test ID | Feature | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| TEST-001 | Registration | Account successfully created | [Result] | [Pass/Fail] |
| TEST-002 | Login | Valid credentials authenticate user | [Result] | [Pass/Fail] |
| TEST-003 | Database | Correct data retrieved | [Result] | [Pass/Fail] |

Include links to the full test plan and supporting evidence where appropriate.

---

# 7. Client Meetings and Feedback

Record discussions with the lab tutor.

| Date | Features Demonstrated | Feedback Received | Agreed Actions | Status |
|---|---|---|---|---|
| [Date] | [Features] | [Feedback] | [Actions] | [Status] |